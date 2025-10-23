package com.fonepaisa.portal.impl.process;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.common.AccountInquireUtil;
import com.fonepaisa.portal.common.CashoutUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PayoutUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutGroupedRecordDTO;
import com.fonepaisa.portal.dto.process.CashoutProcessRecordDTO;
import com.fonepaisa.portal.dto.process.CashoutRetryDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class CashoutNEFTRetryImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(CashoutNEFTRetryImpl.class.getName());
	
	@Override
	public String getType() {
		return ProcessRequestConstants.CASHOUT_NEFT_RETRY;
	}
	@Override
	public void authorize(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		//TODO
		CashoutRetryDTO request =  (CashoutRetryDTO) ioMsg;
		log.debug("authorization required");
		if(!CashoutUtil.verifyDataForRetry(portalSession, request.getUrn(), request.getSign())) {
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		return; 
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		CashoutRetryDTO request =  (CashoutRetryDTO) ioMsg;
		if(!CommonUtil.isSet(request.getUrn())) {
			throw new PortalException(PortalException.URN_MANDATORY);
		}
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		CashoutRetryDTO request =  (CashoutRetryDTO) ioMsg;
		BPI bpi_rec = PayoutUtil.fetchBPIRec(request.getUrn(), portalSession); 
		if(bpi_rec == null){
			bpi_rec = PayoutUtil.fetchBPIRecOnBankUrn(request.getUrn(), portalSession);
		}
		if(bpi_rec == null){
			throw new PortalException(PortalException.INVALID_REQUEST_ID);
		}
		request.setMerchant_id(bpi_rec.getInstn_id());
		ArrayList<PRT> prtList = PaymentRequestUtil.getPaymentRequestForBankPayout(portalSession,request.getUrn());
		log.debug("retry the transaction");
		portalSession.storeObject(CashoutUtil.WEBHOOK_RETRY_FLAG,true);
		try{
			CashoutUtil.fetchCashoutPreProcessData(portalSession,request,request.getMerchant_id());
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			createException(portalSession, bpi_rec, request, "failed fetching basic data ");
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		log.debug("basic data fetched and trtying to group requests");
		HashMap<String ,CashoutGroupedRecordDTO> finalProcessHashMap = new HashMap<String ,CashoutGroupedRecordDTO>();
		for(PRT prtRec : prtList) {
			CashoutProcessRecordDTO rec = new CashoutProcessRecordDTO();
			rec.setAcct_name(bpi_rec.getBeneficiary_name());
			rec.setAcct_number(bpi_rec.getBen_bank_account_num());
			rec.setIfsc_code(bpi_rec.getIfsc_code());
			rec.setAmount(prtRec.getTransfer_amount());
			rec.setRequest_id(prtRec.getReference());
			rec.setSrl_num(prtRec.getSerial_num());
			rec.setTransfer_type(Constants.NEFT);
			rec.setMobile_no(prtRec.getMobile_no());
			rec.setEmail(prtRec.getPayee_email());
			rec.setRemarks(prtRec.getNote());
			rec.setAddnl_info(PaymentRequestUtil.fetchAddnlDataFromExt(portalSession,prtRec));
			CashoutUtil.updateGroupedHasMap(finalProcessHashMap,rec,portalSession);
		}
		log.debug("formed a new group request to process ");
		if(finalProcessHashMap.values().size()==1) {
			request.setGrouped_req(finalProcessHashMap.values().iterator().next());
			log.debug("processing req "+CommonUtil.createJsonStrFromObj(request.getGrouped_req()));
			request.setOrig_request_id(prtList.get(0).getBatch_id());
			request.setNew_request_id(CommonUtil.generateNextIdWithAppendingSeq(request.getOrig_request_id()));
			log.debug("new req id generated "+request.getNew_request_id());
			BigDecimal totalDebitAmt=CommonUtil.initAmount();
			BigDecimal groupTotalAmtList=CommonUtil.initAmount();
			BigDecimal groupTotalFeeList=CommonUtil.initAmount();
			try{
				for(CashoutProcessRecordDTO rec : request.getGrouped_req().getRequests()) {
					CashoutUtil.calculateFeeAndProcessReq(portalSession,rec,
							request.getGrouped_req(),request,request.getNew_request_id(),request.getMerchant_id());
					groupTotalAmtList   = groupTotalAmtList.add(rec.getAmount());
					groupTotalFeeList   = groupTotalFeeList.add(rec.getFee_amount());
					totalDebitAmt		= totalDebitAmt.add(rec.getTotal_amount());
				}
				request.getGrouped_req().setTotal_amount(groupTotalAmtList);
				request.getGrouped_req().setTotal_fee(groupTotalFeeList);
				request.getGrouped_req().setTotal_debit_amt(totalDebitAmt);
			}catch(Exception e) {
				createException(portalSession, bpi_rec, request, "failed to compute charges to retry ");
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
			log.debug("caluclated fees and computed sum "+CommonUtil.createJsonStrFromObj(request.getGrouped_req()));
			log.debug("debitting wallet");
			ProcessAcctTxnVo procAcct;
			try{
				procAcct = CashoutUtil.debitWallet(portalSession, totalDebitAmt, Constants.CASHOUT_BATCH_MSG+request.getNew_request_id(),
					request.getMerchant_id(), request.getNew_request_id(),(String) portalSession.getObject(CashoutUtil.ACCOUNTS_PAYABLE_INSTN), aatmaUtil);
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
				createException(portalSession, bpi_rec, request, "failed to debit the wallet to retry ");
				CashoutUtil.markGroupRequestsAsFailure(portalSession, request.getGrouped_req(), PortalException.FAILED_TO_DEBIT_WALLET,
						request, request.getNew_request_id(), request.getMerchant_id());
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
			if(procAcct.getResponse_code().equalsIgnoreCase(AATMAConstants.RESPONSE_CODE_SUCCESS)==false){
				log.error("failed to debit wallet "+CommonUtil.createJsonStrFromObj(procAcct));
				createException(portalSession, bpi_rec, request, "failed to debit the wallet to retry ");
				CashoutUtil.markGroupRequestsAsFailure(portalSession, request.getGrouped_req(), PortalException.FAILED_TO_DEBIT_WALLET,
						request, request.getNew_request_id(), request.getMerchant_id());
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}else {
				log.debug("debitted wallet");
				try{
					CashoutUtil.processGroupRequest(portalSession, request, request.getGrouped_req(),request.getMerchant_id());
					request.setNew_urn(request.getGrouped_req().getUtr_num());
					for(CashoutProcessRecordDTO rec : request.getGrouped_req().getRequests()){
						try{
							PaymentRequestUtil.fetchAndMarkCashoutPaymentRequestSuccessful(portalSession, rec, request,
									procAcct.getTran_id()+Constants.BACKSLASH+procAcct.getPart_tran_id(),
									request.getNew_request_id(),request.getMerchant_id());
						}catch(Exception e) {
							log.error(LoggerUtil.getStackTrace(e));
							log.error("failed to update one record "+CommonUtil.createJsonStrFromObj(rec));
						}
					}
				}catch(Exception e) {
					log.error(LoggerUtil.getStackTrace(e));
					createException(portalSession, bpi_rec, request, "failed to create BPI EPIF records so revresing money and not retrying");
					ProcessAcctTxnVo procAcctRev = CashoutUtil.creditWallet(portalSession, request.getGrouped_req().getTotal_debit_amt(),
							Constants.CASHOUT_REVERSAL_MSG+CashoutUtil.getReqIdList(request.getGrouped_req()),
							request.getMerchant_id(), request.getNew_request_id(),
							(String) portalSession.getObject(CashoutUtil.ACCOUNTS_PAYABLE_INSTN),aatmaUtil); 
					if(procAcctRev.getResponse_code().equalsIgnoreCase(AATMAConstants.RESPONSE_CODE_SUCCESS)==false){
						createException(portalSession, bpi_rec, request, "failed to create BPI EPIF records and failed to refund");
						log.info("CASHOUT: Credit wallet failed");
					}else {
						log.info("CASHOUT: Credit wallet success");
					}
					throw new PortalException(PortalException.SYSTEM_ERROR);
				}
			}
		}else {
			createException(portalSession, bpi_rec, request, "new hashmap created is more than one element and cannot retry "); 
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}
	@Override
	public void postProcess(PortalSession portalSession, ProcessDTO inquiryDto) throws PortalException {
		CashoutRetryDTO request =  (CashoutRetryDTO) inquiryDto;
		if(request.getResp_code().equals(PortalException.getCode(PortalException.SUCCESSFUL))) {
			if(CommonUtil.isSet(request.getNew_request_id())) {
				aatmaUtil.generateHost(portalSession, request.getNew_urn());
				
				for(CashoutProcessRecordDTO rec : request.getGrouped_req().getRequests()){
					try{
						rec.setResp_code(PortalException.getCode(PortalException.PROCESS_FAILED));
						rec.setResp_msg(PortalException.getDescription(PortalException.PROCESS_FAILED));
						PaymentRequestUtil.markRequestRetried(portalSession,request.getUrn(),request.getNew_request_id(),
								request, request.getOrig_request_id());
					}catch(Exception e1) {
						log.error("failed to update this record "+CommonUtil.createJsonStrFromObj(rec));
					}
				}
			}
		}
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("urn");
		processMetaVO.setMessageClass(CashoutRetryDTO.class);
		return processMetaVO;
	}
	public void createException(PortalSession portalSession, BPI bpi_rec,CommonRequestDTO request,String excp_msg) {
		ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.CASHOUT_NEFT_RETRY,
				null,CommonUtil.createJsonObjFromObj(bpi_rec),excp_msg, null,
				null, bpi_rec.getUrn(), bpi_rec.getBank_reference(), 
				bpi_rec.getTran_amt(), CommonUtil.getCurrentUser(request), Constants.MAX_SEVERITY, 
				Constants.DEVELOPER_CATEGORY, null, portalSession);
	}
	
}
