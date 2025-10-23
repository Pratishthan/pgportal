package com.fonepaisa.portal.impl.process;


import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CashoutUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutAuthenticationProcessDTO;
import com.fonepaisa.portal.dto.process.ProcessOtpDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class CashoutAuthenticateProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;

	private static String PRT_REC = "prt_rec";
	private static String ACCOUNTS_PAYABLE_INSTN = "accts_payable_instn";
	static Logger log = Logger.getLogger(CashoutAuthenticateProcessImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.ACCOUNT_CASHOUT_PROCESS;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		CashoutAuthenticationProcessDTO request =  (CashoutAuthenticationProcessDTO) ioMsg;
		request.setDebit_done(Constants.NO);
		if(CommonUtil.isSet(request.getSign())==false){
			CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
			CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
		}else{
			CommonUtil.validateMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_PROG_ID);
			request.setUser_id("");
		}
		CommonUtil.validateMandatoryInput(request.getBatch_id(), TypeConstants.BATCH_ID_LENGTH,
				PortalException.BATCH_ID_MANDATORY);
		return;
		
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		CashoutAuthenticationProcessDTO request =  (CashoutAuthenticationProcessDTO) ioMsg;
		request.setDebit_done(Constants.NO);
		ProcessOtpDTO procDto  = new ProcessOtpDTO();
		procDto.setInstn_id(request.getInstn_id());
		procDto.setUser_id(request.getUser_id());
		procDto.setToken(request.getToken());
		procDto.setRequest_type(Constants.CASHOUT_OTP_REQ_TYPE);
		procDto.setOtp(request.getOtp());
		procDto.setTxn_type(Constants.OTP_VALIDATE_TXN_TYPE);
		procDto.setBatch_id(request.getBatch_id());
		aatmaUtil.processOTP(portalSession, procDto);
		if(procDto.getResp_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
			PRT prt =null;
			try{
				 prt = PaymentRequestUtil.getBatchPaymentRequestForInstn(portalSession, AATMAConstants.CASH_OUT, 
						request.getInstn_id(), request.getBatch_id());
				 portalSession.storeObject(PRT_REC, prt);
				 request.setProcess_started(Constants.YES);
				if(prt==null) {
					throw new PortalException(PortalException.NOT_SETUP);
				}
				if(!prt.getStatus().equals(Constants.INITIATED)) {
					throw new PortalException(PortalException.NOT_SETUP);	
				}
			}catch(PortalException e) {
				throw new PortalException(PortalException.INVALID_REQUEST_ID);
			}
			String acctPayableInstn = PropertyImpl.fetchAccountsPayableMerchant(portalSession); 
			portalSession.storeObject(ACCOUNTS_PAYABLE_INSTN, acctPayableInstn);
			ProcessAcctTxnVo procAcct = CashoutUtil.debitWallet(portalSession, prt.getTotal(),
					Constants.CASHOUT_BATCH_MSG+prt.getBatch_id(),
					request.getInstn_id(), 
					prt.getBatch_id(),acctPayableInstn, aatmaUtil);
			if(procAcct.getResponse_code().equalsIgnoreCase(AATMAConstants.RESPONSE_CODE_SUCCESS)==false){
				PaymentRequestUtil.markCashoutPaymentRequestFailed(portalSession, prt,
						procAcct.getResponse_code(), procAcct.getResponse_display_message(), request);
				throw new PortalException(PortalException.UNABLE_TO_DEBIT_WALLET);
			}else {
				request.setDebit_done(Constants.YES);
				String payer_pg_ref =  procAcct.getTran_id()+Constants.BACKSLASH+procAcct.getPart_tran_id();
				wallet_account_master walletDtl=WalletUtil.fetchWallet(portalSession,acctPayableInstn,request.getInstn_id());
				try{
					String bpi_urn =  CashoutUtil.processRequest(portalSession, prt, request,
						acctPayableInstn, walletDtl.getBank_acct_id());
					 request.setFp_utr_num(bpi_urn);
				}catch(Exception e) {
					log.error(LoggerUtil.getStackTrace(e));
					PaymentRequestUtil.markCashoutPaymentRequestFailed(portalSession, prt,
							PortalException.getCode(PortalException.PROCESS_FAILED),
							PortalException.getDescription(PortalException.PROCESS_FAILED), request);
					throw new PortalException(PortalException.PROCESS_FAILED);
				}
				PaymentRequestUtil.markCashoutPaymentRequestSuccessful(portalSession, prt, request.getFp_utr_num(),
						prt.getPayment_reference(), payer_pg_ref, request);
				return;
			}
		}else {
			request.setResp_code(procDto.getResp_code());
			request.setResp_msg(procDto.getResp_msg());
		}
	}
	
	public void postProcess(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		CashoutAuthenticationProcessDTO request =  (CashoutAuthenticationProcessDTO) ioMsg;
		if(request.getResp_code().equals(PortalException.getCode(PortalException.SUCCESSFUL))) {
			aatmaUtil.generateHost(portalSession, request.getFp_utr_num());
		}else if(request.getDebit_done().equals(Constants.YES)){
			PRT prt = (PRT) portalSession.getObject(PRT_REC);
			if(prt!=null) {
				ProcessAcctTxnVo procAcct = CashoutUtil.creditWallet(portalSession, prt.getTotal(),
						Constants.CASHOUT_REVERSAL_MSG+prt.getBatch_id(),
						request.getInstn_id(), request.getBatch_id(), 
						(String) portalSession.getObject(ACCOUNTS_PAYABLE_INSTN),aatmaUtil); 
				if(procAcct.getResponse_code().equalsIgnoreCase(AATMAConstants.RESPONSE_CODE_SUCCESS)==false){
					ExceptionHandlerTableUtil.createExceptionRequest(BatchConstants.ACCOUNTS_CASHOUT, 
							request.getInstn_id(), CommonUtil.createJsonObjFromObj(prt),
							"failed to credit back wallet"+procAcct.getResponse_display_message(),
							procAcct.getResponse_code(), null, null, null,
							prt.getTotal().doubleValue(), CommonUtil.getCurrentUser(request),
							Constants.MAX_SEVERITY, Constants.DEVELOPER_CATEGORY,
							null, portalSession);
					log.info("CASHOUT: Credit wallet failed");
				}else {
							PaymentRequestUtil.markCashoutPaymentRequestFailed(portalSession, prt,
									PortalException.getCode(PortalException.PROCESS_FAILED),
									PortalException.getDescription(PortalException.PROCESS_FAILED), request);
				}
				log.info("CASHOUT: Credit wallet success");
			}
		}
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("instn_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(CashoutAuthenticationProcessDTO.class);
		return processMetaVO;
	}
	
}
