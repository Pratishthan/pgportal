package com.fonepaisa.portal.impl.batch;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BETUtil;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CashoutUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.ComputationUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.CashoutBatchProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutGroupedRecordDTO;
import com.fonepaisa.portal.dto.process.CashoutProcessRecordDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.handler.BaseBatchProcessHandler;
import com.fonepaisa.portal.handler.BatchCommonUtil;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;
import com.fonepaisa.portal.vo.ComputationSetupVO;
import com.fonepaisa.portal.vo.ComputationVO;
@Service
public class CashoutBatchProcessImpl extends BaseBatchProcessImpl   implements BatchProcessRequestInterface{

	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(CashoutBatchProcessImpl.class.getName());
	
	@Override
	public String getType() {
		return BatchConstants.ACCOUNTS_CASHOUT;
	}

	@Override
	public String getHash(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		log.info("CASHOUT: Has Duplicate");
		CashoutBatchProcessDTO request = (CashoutBatchProcessDTO) BatchProcessDTO;
		return request.getId()+Constants.HASH_DELIMITER + request.getMerchant_id()+Constants.HASH_DELIMITER+request.getRequest_id()+Constants.HASH_DELIMITER;
	}

	public void validateRequestForExecute(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		log.info("CASHOUT: Validate Request For Execute");	
		CashoutBatchProcessDTO request = (CashoutBatchProcessDTO)ioMsg;
		request.setGroupedRequests(new ArrayList<CashoutGroupedRecordDTO>());
		if(CommonUtil.isSet(request.getSign())==false){
			CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
			CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
			CommonUtil.validateNonMandatoryInput(request.getRequest_id(), TypeConstants.BATCH_ID_LENGTH,PortalException.REQEST_ID_INVALID);

			if(CommonUtil.isSet(request.getMerchant_id())==false){
				request.setMerchant_id(request.getInstn_id());
			}
			
		}else{
			CommonUtil.validateMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_PROG_ID);
			if(!(boolean)portalSession.getObject(ActionConstants.UPLOAD)) {
				CommonUtil.validateMandatoryInput(request.getRequest_id(), TypeConstants.BATCH_ID_LENGTH,PortalException.REQEST_ID_INVALID);
			}

			if(CommonUtil.isSet(request.getMerchant_id())){
				if( ! CommonUtil.validateInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH )){
					throw new PortalException(PortalException.INVALID_MERCHANT_ID);
				}
				if(!request.getId().equals(request.getMerchant_id())){
					if (AuthUtil.doesInstnPermissionExist(portalSession,request.getId(),request.getMerchant_id())){
						throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
					}
				}

			}
			
			
		}
		if(CommonUtil.isSet(request.getMerchant_id())==false){
			request.setMerchant_id(request.getInstn_id());
		}
		if(request.getMerchant_id() == null || ! CommonUtil.validateInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH )){
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		if(!(boolean) portalSession.getAttributes().get(ActionConstants.UPLOAD)) {
			if (request.getRequests() == null || request.getRequests().size()==0){
				throw new PortalException(PortalException.NO_RECORDS_PROCESSED);
			}
			if (request.getRequests().size()>Constants.MAX_PAYMENT_REQUESTS){
				throw new PortalException(PortalException.MAX_PAYMENT_REQUEST_EXCEEDED);
			}
		}
		String acctPayableInstn = PropertyImpl.fetchAccountsPayableMerchant(portalSession);
		if (CommonUtil.isSet(acctPayableInstn) == false){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		
		Merchant_Master_Table memt=MerchantUtil.fetchMerchant(portalSession, request.getMerchant_id());
		if(memt == null){
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		
		portalSession.storeObject(CashoutUtil.ACCOUNTS_PAYABLE_INSTN,acctPayableInstn);
		wallet_account_master walletDtl=WalletUtil.fetchWallet(portalSession,acctPayableInstn,request.getMerchant_id());
		if(walletDtl==null){
			throw new PortalException(PortalException.FEATURE_NOT_ENABLED_FOR_MERCHANT);
		}
		portalSession.storeObject(CashoutUtil.WALLET_DTL,walletDtl);
		
		portalSession.storeObject(CashoutUtil.MERCHANT_DTL, memt);
		log.info("CASHOUT: Validate Request For Execute completed");
		if (CommonUtil.isSet(request.getRequest_id())==false){
				Calendar cal = Calendar.getInstance();
				request.setRequest_id(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
		}else {
			if (PaymentRequestUtil.doesBatchExistOnEventId(portalSession,request.getMerchant_id(),
					request.getRequest_id(),AATMAConstants.CASH_OUT)){
					throw new PortalException(PortalException.DUPLICATE_REQUEST_ID);
			}
		}
		return;
	}

	
	public void setResultSetFromArrayToMsg(HttpServletRequest request,PortalSession portalSession,
			BatchProcessDTO ioMsg,JSONArray requestsArray) throws PortalException {
		CashoutBatchProcessDTO req=(CashoutBatchProcessDTO)ioMsg;
		@SuppressWarnings("unchecked")
		ArrayList<CashoutProcessRecordDTO> requests = (ArrayList<CashoutProcessRecordDTO>) 
				CommonUtil.generateArrayListFromJsonArray(requestsArray, CashoutProcessRecordDTO.class, portalSession);
		req.setRequests(requests);
	}
	@Override
	public void setResponseMsg(PortalSession portalSession, BatchProcessDTO ioMsg,PortalException e){
		if(e == null) {
			ioMsg.setResp_code(AATMAConstants.RESPONSE_CODE_SUCCESS);
			ioMsg.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}
		else {
			super.setResponseMsg(portalSession, ioMsg, e);
		}
		
	}
	@Override
	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
			throws PortalException {
		CashoutBatchProcessDTO req = (CashoutBatchProcessDTO)batchIOMsg ;
		HashMap<String ,CashoutGroupedRecordDTO> finalProcessHashMap = new HashMap<String ,CashoutGroupedRecordDTO>();
		if(portalSession.hasObject(PortalSession.POST_VERIFICATION_STEP) && (boolean)portalSession.getObject(PortalSession.POST_VERIFICATION_STEP)) {
			for(CashoutGroupedRecordDTO groupedReqs : req.getGroupedRequests()){
				finalProcessHashMap.put(CashoutUtil.createGroupStr(groupedReqs, portalSession),groupedReqs);
			}
			for(CashoutProcessRecordDTO rec : req.getRequests()){
				CashoutUtil.updateGroupedHasMap(finalProcessHashMap,rec,portalSession);
			}
		}else {
			HashMap<String ,Integer> duplicateCheckHashMap = new HashMap<String ,Integer>();
			
			for (int i=0;i<req.getRequests().size();i++) {
				CashoutProcessRecordDTO rec = req.getRequests().get(i);
				rec.setIfsc_code(rec.getIfsc_code().toUpperCase());
				log.debug("processing req "+CommonUtil.createJsonStrFromObj(rec));
				if(!CommonUtil.isSet(rec.getRequest_id())) {
					BatchCommonUtil.setErrorDetailsForBatchRecords(rec, PortalException.REQ_ID_MANDATORY);
					rec.set_status_flg(AATMAConstants.FAILED);
				}else {
					if(CommonUtil.isSet(rec.getBene_id())){
						CashoutUtil.fetchBankDetailsFromBene(rec,req.getMerchant_id(),portalSession);
					}
					if(CashoutUtil.checkIfRecordInSuccessState(rec)) {
						if(duplicateCheckHashMap.containsKey(rec.getRequest_id())) {
							log.debug("duplicate req ");
							BatchCommonUtil.setErrorDetailsForBatchRecords(rec, PortalException.DUPLICATE_REQUEST_ID);
							BatchCommonUtil.setErrorDetailsForBatchRecords(req.getRequests().get(duplicateCheckHashMap.get(rec.getRequest_id())),
									PortalException.DUPLICATE_REQUEST_ID);
							rec.set_status_flg(AATMAConstants.FAILED);
							req.getRequests().get(duplicateCheckHashMap.get(rec.getRequest_id())).set_status_flg(AATMAConstants.FAILED);
						}else {
							duplicateCheckHashMap.put(rec.getRequest_id(),i);	
						}
					}
				}
				rec.setSrl_num(CommonUtil.getPaymentRequestSrlNum(i));
				CashoutUtil.updateGroupedHasMap(finalProcessHashMap,rec,portalSession);
			}		
		}
		ArrayList<CashoutGroupedRecordDTO> formedReqSet = new ArrayList<CashoutGroupedRecordDTO>(finalProcessHashMap.values());
		if(formedReqSet==null || formedReqSet.isEmpty()) {
			log.debug("no records to process");
			throw new PortalException(PortalException.NO_RECORDS_PROCESSED);
		}
		req.setGroupedRequests(formedReqSet);
		log.debug("formed data set"+CommonUtil.createJsonStrFromObj(formedReqSet));
		return req.getGroupedRequests();
	}
	
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		log.info("CASHOUT: Validate record for add");
		CashoutGroupedRecordDTO groupList=(CashoutGroupedRecordDTO) ioMsg;
		CashoutBatchProcessDTO request=(CashoutBatchProcessDTO)portalSession.getMesgData();
		try{
			if(CommonUtil.isSet(groupList.getIfsc_code())) {
				groupList.setIfsc_code(groupList.getIfsc_code().toUpperCase());
				CommonUtil.validateMandatoryBankIfsc(portalSession, groupList.getIfsc_code(), PortalException.IFSC_CODE_INVALID);
			}else {
				throw new PortalException(PortalException.IFSC_CODE_INVALID);
			}
			if(CommonUtil.isSet(groupList.getTransfer_type())){
				if(!groupList.getTransfer_type().matches(Constants.NEFT+Constants.PIPE_DELIM+Constants.IMPS+Constants.PIPE_DELIM+Constants.RTGS+Constants.PIPE_DELIM)){
					throw new PortalException(PortalException.INVALID_TRANSFER_TYPE);
				}
			}else{
				groupList.setTransfer_type(AATMAConstants.TRANSFER_TYPE_IMPS.toString());
			}
			if(!CommonUtil.isSet(groupList.getAcct_number()) || !groupList.getAcct_number().matches(Constants.ACCT_NUMBER_FORMAT)){
				throw new PortalException(PortalException.INVALID_ACCOUNT_NUMBER);
			}
			if(!CommonUtil.isSet(groupList.getAcct_name())|| CommonUtil.regexValidation(groupList.getAcct_name(),Constants.INVALID_ACC_NAME) ||groupList.getAcct_name().length()>TypeConstants.ACCOUNT_NAME_LENGTH){
				throw new PortalException(PortalException.INVALID_ACCOUNT_NAME);
			}
			if(CommonUtil.isSet(groupList.getMobile_no())) {
				if(!CommonUtil.validateMobile(groupList.getMobile_no())) {
					throw new PortalException(PortalException.INVALID_MOBILE_NUMBER);
				}
			}
			if(CommonUtil.isSet(groupList.getEmail())) {
				if(!CommonUtil.validateMultipleEmail(groupList.getEmail(), TypeConstants.PRT_PAYEE_EMAIL_LENGTH)) {
					throw new PortalException(PortalException.INVALID_EMAIL_ID);
				}
			}
		}catch(PortalException e){
			log.error(LoggerUtil.getStackTrace(e,portalSession));
			CashoutUtil.populateErroMsgToSet(groupList,e.getMessage());
			log.debug("error msg set in all records "+CommonUtil.createJsonStrFromObj(groupList));
			throw e;
		}catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e,portalSession));
			CashoutUtil.populateErroMsgToSet(groupList,PortalException.SYSTEM_ERROR);
			log.debug("error msg set in all records "+CommonUtil.createJsonStrFromObj(groupList));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	
		Boolean one_success = false;
		for(int i=0;i<groupList.getRequests().size();i++){
			CashoutProcessRecordDTO rec=(CashoutProcessRecordDTO) groupList.getRequests().get(i);
			try{
				if(CashoutUtil.checkIfRecordInSuccessState(rec)) {
					if(rec.getAmount()==null){
						throw new PortalException(PortalException.INVALID_AMOUNT);
					}
					if(rec.getAmount().floatValue() < 0.0f){
						throw new PortalException(PortalException.NEGATIVE_AMMOUNT);
					}
					if(CommonUtil.getNumberOfDecimalPlaces(rec.getAmount()) > 2){
						throw new PortalException(PortalException.ALLOWED_TWO_DECIMAL);
					}
					if(rec.getAmount().longValue() > 9999999999999999l){
						throw new PortalException(PortalException.MAX_AMT);
					}
					if(CommonUtil.isSet(groupList.getMobile_no())) {
						rec.setMobile_no(groupList.getMobile_no());
					}
					if(CommonUtil.isSet(groupList.getEmail())) {
						rec.setEmail(groupList.getEmail());
					}
					CommonUtil.validateMandatoryInput(rec.getRequest_id(), TypeConstants.REQ_ID_LENGTH, PortalException.REQEST_ID_INVALID);
					CommonUtil.validateNonMandatoryInput(rec.getRemarks(), TypeConstants.NOTE_LENGTH, PortalException.REMARKS_INVALID);
					/*if (CommonUtil.isSet(rec.getRequest_id())==false){
						rec.setRequest_id((new Long(System.currentTimeMillis())).toString()+new Integer(new Double(Math.random()*1000000).intValue()));	
						log.info("CASHOUT: created request id"+rec.getRequest_id());
					}
					else{*/
						if (CashoutUtil.checkIfCashoutRequestIdDuplicate(portalSession,request.getMerchant_id(),rec.getRequest_id())){
							throw new PortalException(PortalException.DUPLICATE_REQUEST_ID);
						}
					//}
					rec.setResp_code(AATMAConstants.RESPONSE_CODE_SUCCESS);
					rec.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
					rec.setStatus(AATMAConstants.INITIATED);
					one_success =true;
				}
			}catch(PortalException e){
				rec.setStatus(AATMAConstants.FAILED);
				log.error(LoggerUtil.getStackTrace(e,portalSession));
				BatchCommonUtil.setErrorDetailsForBatchRecords(rec, e.getMessage());
				rec.set_status_flg(AATMAConstants.FAILED);
			}catch(Exception e){
				rec.setStatus(AATMAConstants.FAILED);
				log.error(LoggerUtil.getStackTrace(e,portalSession));
				BatchCommonUtil.setErrorDetailsForBatchRecords(rec, PortalException.SYSTEM_ERROR);
				rec.set_status_flg(AATMAConstants.FAILED);
			}
			log.info("CASHOUT: Validate Record for add completed");
		}
		if(!one_success) {
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		return;
	}


	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		log.info("CASHOUT: Pre Add Request");
		CashoutBatchProcessDTO request = (CashoutBatchProcessDTO)ioMsg;
		CashoutUtil.fetchCashoutPreProcessData(portalSession,request,request.getMerchant_id());
		log.info("CASHOUT: Pre Add Record");
	}
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		log.info("CASHOUT: Add Record");
		CashoutGroupedRecordDTO groupList=(CashoutGroupedRecordDTO) ioMsg;
		CashoutBatchProcessDTO request=(CashoutBatchProcessDTO)portalSession.getMesgData();
		Boolean one_success = false;
		for(CashoutProcessRecordDTO rec : groupList.getRequests()){
			if(CashoutUtil.checkIfRecordInSuccessState(rec)) {
				if (CashoutUtil.checkIfCashoutRequestIdDuplicate(portalSession,request.getMerchant_id(),rec.getRequest_id())){
					BatchCommonUtil.setErrorDetailsForBatchRecords(rec, PortalException.DUPLICATE_REQUEST_ID);
					rec.set_status_flg(AATMAConstants.FAILED);
					rec.setStatus(Constants.FAILED_TO_PROCESS);
					continue;
				}
				CashoutUtil.calculateFeeAndProcessReq(portalSession,rec,
						groupList,request,request.getRequest_id(),request.getMerchant_id());
				BatchCommonUtil.setErrorDetailsForBatchRecords(rec,PortalException.SUCCESSFUL);
				one_success = true;
				log.info("CASHOUT: Added Record");
			}
		}
		if(!one_success) {
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}
	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) {
		log.info("CASHOUT: Post Add Request ");
		
		return;
	}
	
	@Override
	public void preProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.info("CASHOUT: Pre Process Request");
		CashoutBatchProcessDTO request = (CashoutBatchProcessDTO) batchIOMsg;
		BigDecimal totalDebitAmt=CommonUtil.initAmount();

		for(CashoutGroupedRecordDTO groupedReq : request.getGroupedRequests()) {
			if(groupedReq.getResp_code().equalsIgnoreCase(PortalException.getCode(PortalException.SUCCESSFUL))) {
				log.debug("parsing group "+CommonUtil.createJsonStrFromObj(groupedReq));
				BigDecimal groupTotalAmtList=CommonUtil.initAmount();
				BigDecimal groupTotalFeeList=CommonUtil.initAmount();
				for(CashoutProcessRecordDTO rec : groupedReq.getRequests()){
					if (CashoutUtil.checkIfRecordInSuccessState(rec)){
						groupTotalAmtList   = groupTotalAmtList.add(rec.getAmount());
						groupTotalFeeList   = groupTotalFeeList.add(rec.getFee_amount());
						totalDebitAmt		= totalDebitAmt.add(rec.getTotal_amount());
					}else {
						log.debug("ignoring rec "+CommonUtil.createJsonStrFromObj(rec));
					}
				}
				groupedReq.setTotal_amount(groupTotalAmtList);
				groupedReq.setTotal_fee(groupTotalFeeList);
				groupedReq.setTotal_debit_amt(totalDebitAmt);
			}else {
				log.debug("ignoring group "+CommonUtil.createJsonStrFromObj(groupedReq));	
			}
		}
		log.info("Debit wallet by "+totalDebitAmt.doubleValue());
		if(!totalDebitAmt.equals(CommonUtil.initAmount())) {
			/*Debit wallet*/
			ProcessAcctTxnVo procAcct = CashoutUtil.debitWallet(portalSession, totalDebitAmt, Constants.CASHOUT_BATCH_MSG+request.getRequest_id(),
					request.getMerchant_id(), request.getRequest_id(),(String) portalSession.getObject(CashoutUtil.ACCOUNTS_PAYABLE_INSTN), aatmaUtil); 
			if(procAcct.getResponse_code().equalsIgnoreCase(AATMAConstants.RESPONSE_CODE_SUCCESS)==false){
				for(CashoutGroupedRecordDTO groupedReq : request.getGroupedRequests()) {
					if(groupedReq.getResp_code().equalsIgnoreCase(PortalException.getCode(PortalException.SUCCESSFUL))) {
						log.debug("parsing group "+CommonUtil.createJsonStrFromObj(groupedReq));
						for(CashoutProcessRecordDTO rec : groupedReq.getRequests()){
							if (CashoutUtil.checkIfRecordInSuccessState(rec)){
								rec.setResp_code(procAcct.getResponse_code());
								rec.setResp_msg(procAcct.getResponse_display_message());
								rec.setStatus(AATMAConstants.FAILED);
								PaymentRequestUtil.fetchAndMarkCashoutPaymentRequestFailed(portalSession, request, rec,
										request.getRequest_id(),request.getMerchant_id());
							}else {
								log.debug("ignoring rec "+CommonUtil.createJsonStrFromObj(rec));
							}
						}
						groupedReq.setResp_code(procAcct.getResponse_code());
						groupedReq.setResp_msg(procAcct.getResponse_display_message());
					}else {
						log.debug("ignoring group "+CommonUtil.createJsonStrFromObj(groupedReq));	
					}
				}
				throw new PortalException(PortalException.UNABLE_TO_DEBIT_WALLET);
			}else {
				portalSession.storeObject(AATMAConstants.PAYER_PG_REFERENCE, procAcct.getTran_id()+Constants.BACKSLASH+procAcct.getPart_tran_id());
			}
		}
		log.info("CASHOUT: Pre Process Record");
		return;
	}


	public void processRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		log.info("CASHOUT: Process Record");
		CashoutGroupedRecordDTO groupList=(CashoutGroupedRecordDTO) ioMsg;
		CashoutBatchProcessDTO request=(CashoutBatchProcessDTO)portalSession.getMesgData();
		CashoutUtil.processGroupRequest(portalSession,request,groupList,request.getMerchant_id());
		for(CashoutProcessRecordDTO rec : groupList.getRequests()){
			if(CashoutUtil.checkIfRecordInSuccessState(rec)) {
				try{
					PaymentRequestUtil.fetchAndMarkCashoutPaymentRequestSuccessful(portalSession, rec, 
							request,(String) portalSession.getObject(AATMAConstants.PAYER_PG_REFERENCE),
							request.getRequest_id(),request.getMerchant_id());
				}catch(Exception e) {
					log.error(LoggerUtil.getStackTrace(e));
					log.error("failed to update one record "+CommonUtil.createJsonStrFromObj(rec));
				}
			}
		}
		return;
	}
	

	
	@Override
	public void postProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.info("CASHOUT: Post Process Request");
		CashoutBatchProcessDTO request = (CashoutBatchProcessDTO) batchIOMsg;
		StringBuffer urnList  = new StringBuffer(); 
		/*for(CashoutGroupedRecordDTO groupedReq : request.getGroupedRequests()) {
			log.info("ANALYSE"+CommonUtil.createJsonStrFromObj(groupedReq));
			if (groupedReq.getResp_code().equalsIgnoreCase(PortalException.getCode(PortalException.SUCCESSFUL))){
				if( urnList.length()+groupedReq.getUtr_num().length()+1>Constants.MAX_URN_INCLUSION_LIST_LENGTH){
					aatmaUtil.debitBankAccount(portalSession, urnList.toString());
					urnList = new StringBuffer();
				}
				CommonUtil.addValueToStringBufferWithDelim(urnList, groupedReq.getUtr_num(), Constants.COMMA_DELIMITER);
			}
		}
		if(urnList.length()>0){
			aatmaUtil.debitBankAccount(portalSession, urnList.toString());
		}*/
		for(CashoutGroupedRecordDTO groupedReq : request.getGroupedRequests()) {
			if (groupedReq.get_status_flg()==BaseBatchProcessHandler.PROCESS_FAILED){
				/*Debit wallet*/
				log.debug("group failed so reversing "+CommonUtil.createJsonStrFromObj(groupedReq));
				ProcessAcctTxnVo procAcct = CashoutUtil.creditWallet(portalSession, groupedReq.getTotal_debit_amt(),
						Constants.CASHOUT_REVERSAL_MSG+CashoutUtil.getReqIdList(groupedReq),
						request.getMerchant_id(), request.getRequest_id(),
						(String) portalSession.getObject(CashoutUtil.ACCOUNTS_PAYABLE_INSTN),aatmaUtil); 
				if(procAcct.getResponse_code().equalsIgnoreCase(AATMAConstants.RESPONSE_CODE_SUCCESS)==false){
					ExceptionHandlerTableUtil.createExceptionRequest(BatchConstants.ACCOUNTS_CASHOUT, 
							request.getRequest_id(), CommonUtil.createJsonObjFromObj(groupedReq),
							"failed to credit back wallet"+procAcct.getResponse_display_message(),
							procAcct.getResponse_code(), null, null, null,
							groupedReq.getTotal_debit_amt().doubleValue(), CommonUtil.getCurrentUser(request),
							Constants.MAX_SEVERITY, Constants.DEVELOPER_CATEGORY,
							null, portalSession);
					log.info("CASHOUT: Credit wallet failed");
				}else {
					for(CashoutProcessRecordDTO rec : groupedReq.getRequests()){
						try{
							if(CashoutUtil.checkIfRecordInSuccessState(rec)) {
								rec.setResp_code(PortalException.getCode(PortalException.PROCESS_FAILED));
								rec.setResp_msg(PortalException.getDescription(PortalException.PROCESS_FAILED));
								PaymentRequestUtil.fetchAndMarkCashoutPaymentRequestFailed(portalSession, request, rec,
										request.getRequest_id(),request.getMerchant_id());
							}else {
								log.debug("already in failed state so not updating");
							}
						}catch(Exception e ) {
							log.error("failed to update this record "+CommonUtil.createJsonStrFromObj(rec));
						}
					}
					log.info("CASHOUT: Credit wallet success");
				}
			}
		}
		log.debug("CASHOUT: inserting bet");
		String batch_id =  CommonUtil.getBetBatchID(portalSession);
		String session_id = (String) portalSession.getAttributes().get(PortalSession.LOG_SESSION);
		BETUtil.createBETRec(portalSession, request, batch_id, Constants.FDM_BATCH_PROG, Constants.BATCH_GEN_HOST_EVT, AATMAConstants.CASH_OUT, 
				request.getInstn_id(), request.getRequest_id(), null, null, 
				null, null, null, null, null, null, null, null, null, null, null, session_id, null);
		log.debug("CASHOUT: inserted bet");
		log.info("CASHOUT: Post Process Request ");

	}
	
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	public void validateRequestForModify(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	public void validateRequestForProcess(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	public void validateRecordForModify(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	public void modifyRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	public void validateRecordForProcess(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}



	@Override
	public void preModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void postModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		
		BatchProcessMetaVO batchProcessMetaVo=new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(CashoutBatchProcessDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setResultSetClass(CashoutProcessRecordDTO.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_PROCESS);
		return batchProcessMetaVo;
	}

	
	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
			throws PortalException {
		return ((CashoutBatchProcessDTO)batchIOMsg).getMerchant_id();
	}
	
	

}
