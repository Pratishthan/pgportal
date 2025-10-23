package com.fonepaisa.portal.impl.process;

import java.io.IOException;
import java.math.BigDecimal;
import java.security.GeneralSecurityException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CashoutUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.TokenUtil;
import com.fonepaisa.portal.db.core.APSM;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.ConfirmDebitDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.security.MessageSignatory;
import com.fonepaisa.portal.vo.ProcessMetaVO;
@Service
public class AccountDebitConfirmProcessImpl  extends ProcessImpl implements ProcessRequestInterface{
	static Logger log = Logger.getLogger(AccountDebitConfirmProcessImpl.class.getName());
	private static final String BPI_REC = "BPI_REC";

	@Autowired
	AATMAUtil aatmaUtil;
	@Override
	public String getType() {
		return ProcessRequestConstants.BANK_ACCOUNT_DEBIT_CONFIRM;
	}
	@Override
	public String getHash(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		ConfirmDebitDTO request =  (ConfirmDebitDTO) ioMsg;
		return Constants.HASH_DELIMITER + request.getReq_id() + Constants.HASH_DELIMITER;
	}
	@SuppressWarnings("static-access")
	@Override
	public void authorize(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		MessageSignatory messageSignature = new MessageSignatory();
		ConfirmDebitDTO request =  (ConfirmDebitDTO) ioMsg;
		String authTest = (new PropertyUtil()).getAuthTest();
		if (authTest.equalsIgnoreCase("N")==true){
			log.debug("Enable auth test property for auth");
			return;
		}
		String message = request.getReq_id() + Constants.PIPE_DELIM + request.getStatus() + Constants.PIPE_DELIM;
		try {
			if(messageSignature.verify(portalSession, request.getSign(), message)){
				log.debug("Request has been authorised successfully");
			}else{
				throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
			}
		} catch (GeneralSecurityException | IOException e) {
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		ConfirmDebitDTO request =  (ConfirmDebitDTO) ioMsg;
		if(!CommonUtil.isSet(request.getEvent_id())) {
			throw new PortalException(PortalException.EVENT_ID_MANDATORY);
		}
	}
	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		Boolean nameUpdated = true;
		ConfirmDebitDTO request =  (ConfirmDebitDTO) ioMsg;
		log.debug("ConfirmDebitDTO : process started"+request);
		/*nameUpdated = TokenUtil.storeBankAcctName(portalSession,request.getName_in_ben_bank_acc(),
				request.getBene_acc_no(), request.getBene_ifsc(),request.getEvent_id()+Constants.AP_WEBHOOK);*/
		BPI bank_payout_information  = CashoutUtil.fetchBPIRecordAndUpdateTheResponseData(portalSession,request);
		if(CashoutUtil.cashoutDebitProcessingRequired(bank_payout_information.getStatus_flg())) {
			ArrayList<PRT> prtList = PaymentRequestUtil.getPaymentRequestForBankPayout(portalSession, bank_payout_information.getUrn());
			boolean continueProcess = CashoutUtil.processAccountDebitConfirmation(portalSession,request,bank_payout_information);
			if(!continueProcess) {
				log.debug("no notification");
				return;
			}
			if(request.getEvent_id().equalsIgnoreCase(Constants.ACCOUNT_NAME_CONFIRMATION)){
				if(!nameUpdated) {
					PaymentRequestUtil.updatePaymentRequstTable(portalSession,bank_payout_information.getUrn(),Constants.FAILED.charAt(0),PortalException.DID_NOT_RECIEVED_BENE_NAME);
				}else {
					PaymentRequestUtil.updatePaymentRequstTable(portalSession,bank_payout_information.getUrn(),Constants.SUCCESS_STATE,PortalException.SUCCESSFUL);
				}
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, bank_payout_information, Constants.MODIFY);
				CashoutUtil.prepareNotifDataForAcctConfirm(portalSession,request,prtList,nameUpdated);
			}else if(request.getEvent_id().equalsIgnoreCase(Constants.CASHOUT)){
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, bank_payout_information,
						Constants.MODIFY);
				CashoutUtil.prepareNotifMessageForCashout(portalSession,prtList, bank_payout_information,request);
			}else{
				log.debug("Not handled for this event just updating the status of event"+request.getEvent_id());
				return;
			}
			CashoutUtil.notifyAccDebit(portalSession,prtList, bank_payout_information.getInstn_id(),
					request.getEvent_id()+Constants.AP_WEBHOOK);
			log.debug("ConfirmDebitDTO : process completed"+ CommonUtil.createJsonStrFromObj(request));
		}else {
			log.debug("request in success state and sent again so not processing "+CommonUtil.createJsonStrFromObj(request));
		}
	}
	public void postProcess(PortalSession portalSession,ProcessDTO ioMsg) throws PortalException {
		ConfirmDebitDTO request =  (ConfirmDebitDTO) ioMsg;
		BPI bpi_rec 			= (BPI) portalSession.getObject(BPI_REC);
		if(portalSession.hasObject(CashoutUtil.RETRY_DEBIT)
				&& (boolean)portalSession.getObject(CashoutUtil.RETRY_DEBIT)) {
			aatmaUtil.generateHost(portalSession, bpi_rec.getUrn());
			return;
		}
		if(CashoutUtil.checkIfFailureProcessingRequired(portalSession, request, bpi_rec)){
			String bpiRecTobeInserted = CommonUtil.createJsonStrFromObj(bpi_rec);
			log.debug("failure record so adding reversal record to BPIH");
			try{
				CommonUtil.insertBPIHeaderRevRecord(portalSession, request, new BigDecimal(bpi_rec.getPayment_amt()), 1,
						bpiRecTobeInserted, bpi_rec.getBank_acct_id(), null, bpi_rec.getEvent_id());
				portalSession.getCoreSession().flush();
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.BANK_ACCOUNT_DEBIT_CONFIRM,
						null,CommonUtil.createJsonObjFromObj(bpi_rec),"Failed to create bpih record", null,
						null, bpi_rec.getUrn(), bpi_rec.getBank_reference(), 
						bpi_rec.getTran_amt(), CommonUtil.getCurrentUser(request), Constants.MAX_SEVERITY, 
						Constants.OPERATIONS_CATEGORY, null, portalSession);
			}
			if(request.getEvent_id().equalsIgnoreCase(Constants.CASHOUT)){
				APSM apsmData = (APSM) portalSession.getObject(CashoutUtil.APSM_DATA);
				CashoutUtil.processFailedTransaction(portalSession, request, bpi_rec, apsmData,aatmaUtil);
			}else {
				log.debug("failure processing only applicable for Cashout");
			}
			bpi_rec.setFailure_processing_done(Constants.Y);
			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, bpi_rec, Constants.MODIFY);
		}else {
			log.debug("not a failure status or already failure processing done so not seeing ahead");
		}
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		//This is a callback url and should not be used for audit purpose.Hence do not set the process Meta. 
		//The framework will not try to do audit or verification for such apis
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		return processMetaVO;
	}

}
