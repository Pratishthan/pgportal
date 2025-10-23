package com.fonepaisa.portal.impl.process;

import java.math.BigDecimal;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.PGUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.EPGMT;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.AcctConfirmProcessDTO;
import com.fonepaisa.portal.dto.process.AdviceDebitWalletDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class AdviceWalletDebitImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(AdviceWalletDebitImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.ADVICE_WALLET_DEBIT;
	}
	@Override
	public String getHash(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		AdviceDebitWalletDTO request =  (AdviceDebitWalletDTO) ioMsg;
		return request.getRequest_id() + Constants.HASH_DELIMITER;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		AdviceDebitWalletDTO request =  (AdviceDebitWalletDTO) ioMsg;
		CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
		CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
		//check if user is authorized
		if (PropertyImpl.isOperations(portalSession, request.getInstn_id())==false){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		if (request.getAmount().compareTo(CommonUtil.initAmount())<=0){
			throw new PortalException(PortalException.INVALID_AMOUNT);
		}
		// Remarks non mandatory
		CommonUtil.validateNonMandatoryInput(request.getRemarks(),TypeConstants.REMARKS_LENGTH,PortalException.REMARKS_LENGTH_INVALID);
		CommonUtil.validateMandatoryInput(request.getRequest_id(),TypeConstants.BATCH_ID_LENGTH,PortalException.INVALID_REFERENCE);
		CommonUtil.validateMandatoryInput(request.getPg_id(), TypeConstants.PG_ID_LENGTH,PortalException.INVALID_PG_ID);
		
		if (PaymentRequestUtil.doesRequestExist(portalSession,request.getMerchant_id(),request.getRequest_id(),AATMAConstants.DEBIT_ADVICE)){
			throw new PortalException(PortalException.DUPLICATE_REQUEST_ID);
		}
		/*Validate if PG exists in EPGM*/
		EPGMT rec=PGUtil.fetchPGInfo(portalSession,request.getPg_id());
		if(rec == null){
			throw new PortalException(PortalException.INVALID_PG_ID);
		}
		CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.MERCHANT_ID_INVALID);
		//check if wallet account exists
		wallet_account_master walletDtl=WalletUtil.fetchWallet(portalSession,request.getMerchant_id(),request.getWallet_id());
		if(walletDtl==null){
			throw new PortalException(PortalException.ACCOUNT_ID_INVALID);
		}
		return;
		
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		AdviceDebitWalletDTO request =  (AdviceDebitWalletDTO) ioMsg;
		if(PaymentRequestUtil.doesRequestExist(portalSession, request.getInstn_id(), 
				request.getRequest_id(), AATMAConstants.DEBIT_ADVICE)){
			throw new PortalException(PortalException.DUPLICATE_REQUEST_ID);
		}else{
			log.debug("request id is valid");
		}
		//Insert PRT table record
		PRT prt = PaymentRequestUtil.createDebitAdviceRequest(portalSession, request);
		//Call Dr Advice.
		try {
			String paymentReference=aatmaUtil.processDebitAdvice(portalSession,request);
			//Update PRT
			prt.setPayment_reference(paymentReference);
			prt.setStatus(Constants.SUCCESS.charAt(0));
			DBUtil.insertOrUpdateRecord(portalSession,FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.MODIFY);
		}catch(PortalException e) {
			prt.setStatus(Constants.FAILED.charAt(0));
			DBUtil.insertOrUpdateRecord(portalSession,FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.MODIFY);
			throw e;
		}
		return;
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		entityKeys.add("wallet_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(AdviceDebitWalletDTO.class);
		return processMetaVO;
	}
	
}
