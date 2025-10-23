package com.fonepaisa.portal.impl.process;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.EAccountMasterTransferReqDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class EAccountMasterTransferProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(EAccountMasterTransferProcessImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.E_ACCOUNT_MASTER_TRANSFER;
	}
	public String getHash(PortalSession portalSession,
			ProcessDTO ioMsg) throws PortalException {
		EAccountMasterTransferReqDTO request=(EAccountMasterTransferReqDTO)ioMsg;
		request.postConstruct();
		return request.getId()+Constants.HASH_DELIMITER+request.getMerchant_id()
		+Constants.HASH_DELIMITER+request.getE_account_id()+Constants.HASH_DELIMITER+CommonUtil.decimalString(request.getAmount().doubleValue())
		+Constants.HASH_DELIMITER+request.getHold_id()+Constants.HASH_DELIMITER+request.getOrig_tran_ref()+Constants.HASH_DELIMITER;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		EAccountMasterTransferReqDTO request=(EAccountMasterTransferReqDTO)ioMsg;
		if(CommonUtil.isSet(request.getMerchant_id()) && !CommonUtil.isSet(request.getInstn_id())) {
			request.setInstn_id(request.getMerchant_id());
		}
		CommonUtil.commonValidation(portalSession, request);
		if(!CommonUtil.isSet(request.getMerchant_id()) && CommonUtil.isSet(request.getInstn_id())) {
			request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request,
					request.getMerchant_id()));
		}
		CommonUtil.validateMandatoryInput(request.getE_account_id(),TypeConstants.USER_ID_LENGTH, PortalException.E_ACCOUNT_ID_MANDATORY);
		if(WalletUtil.validateEAccountId(portalSession, request.getMerchant_id(),request.getMerchant_id())) {
			throw new PortalException(PortalException.MERCHANT_ID_INVALID);
		}
		if(!CommonUtil.isSet(request.getE_account_id())
				|| WalletUtil.validateEAccountId(portalSession, request.getMerchant_id(),request.getE_account_id())) {
			throw new PortalException(PortalException.INVALID_E_ACCOUNT_ID);
		}
		if(request.getE_account_id().equals(request.getMerchant_id())) {
			throw new PortalException(PortalException.INVALID_E_ACCOUNT_ID);
		}
		if(request.getAmount()==null) {
			throw new PortalException(PortalException.AMOUNT_MANDATORY);
		}
		if(CommonUtil.isInvalidPositiveAmount(request.getAmount().doubleValue())) {
			throw new PortalException(PortalException.INVALID_AMOUNT);
		}
		CommonUtil.validateNonMandatoryInput(request.getHold_id(), TypeConstants.HOLD_ID_LENGTH, PortalException.INVALID_HOLD_ID);
		CommonUtil.validateMandatoryInput(request.getOrig_tran_ref(), TypeConstants.PAYMENT_REF_LENGTH,
				PortalException.INVALID_ORIG_TRAN_REFERENCE);
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		EAccountMasterTransferReqDTO request = (EAccountMasterTransferReqDTO)ioMsg;
		ProcessAcctTxnVo debitProc = WalletUtil.debitWallet(portalSession, request.getE_account_id(), null,
				request.getHold_id(),request.getOrig_tran_ref(),request.getAmount().doubleValue(), 
				request.getMerchant_id(), request.getRemarks(), AATMAConstants.DEBIT, aatmaUtil);
		if(debitProc.getResponse_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
			try{
				ProcessAcctTxnVo creditProc = WalletUtil.creditWallet(portalSession, request.getMerchant_id(), null,
					request.getOrig_tran_ref(),request.getAmount().doubleValue(), 
					request.getMerchant_id(), request.getRemarks(), AATMAConstants.CREDIT, aatmaUtil);
				if(creditProc.getResponse_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
					return;
				}else {
					createException(portalSession, creditProc.getResponse_display_message(), creditProc.getResponse_code(),
							request);
				}
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
				createException(portalSession, e.getMessage(), null, request);
			}
		}else {
			request.setResp_code(debitProc.getResponse_code());
			request.setResp_msg(debitProc.getResponse_display_message());
		}
		return;
	}
	
	public void createException(PortalSession portalSession,String message ,String code,EAccountMasterTransferReqDTO eAccTranReq) {
		ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.E_ACCOUNT_MASTER_TRANSFER, null,
				CommonUtil.createJsonObjFromObj(eAccTranReq), message, code,null,null,
				eAccTranReq.getOrig_tran_ref(), eAccTranReq.getAmount().doubleValue(), 
				null, Constants.MAX_SEVERITY, Constants.DEVELOPER_CATEGORY, null, portalSession);
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("instn_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(EAccountMasterTransferReqDTO.class);
		return processMetaVO;
	}
	
}
