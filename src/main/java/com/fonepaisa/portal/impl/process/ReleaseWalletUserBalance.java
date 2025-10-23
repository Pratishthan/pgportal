package com.fonepaisa.portal.impl.process;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.HoldAmountDTO;
import com.fonepaisa.portal.dto.process.ProcessAcctHoldDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class ReleaseWalletUserBalance extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	
	@Override
	public String getType() {
		return ProcessRequestConstants.RELEASE_AMOUNT;
	}

	@Override
	public String getHash(PortalSession portalSession,
			ProcessDTO inquireDto) throws PortalException {
		HoldAmountDTO request = (HoldAmountDTO)inquireDto;
		request.postConstruct();
		return request.getId()+Constants.HASH_DELIMITER+request.getMerchant_id()+Constants.HASH_DELIMITER
				+request.getE_account_id()+Constants.HASH_DELIMITER+request.getHold_id()+Constants.HASH_DELIMITER;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		HoldAmountDTO request = (HoldAmountDTO)ioMsg;
		if(!CommonUtil.isSet(request.getInstn_id())) {
			CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.MERCHANT_ID_INVALID);
			request.setInstn_id(request.getMerchant_id());
		}
		CommonUtil.commonValidation(portalSession, request);
		CommonUtil.validateMandatoryInput(request.getE_account_id(),TypeConstants.ACCOUNT_ID_LENGTH, PortalException.INVALID_E_ACCOUNT_ID);
		if(MerchantUtil.fetchInstitution(portalSession,request.getMerchant_id())==null) {
			throw new PortalException(PortalException.MERCHANT_ID_INVALID);
		}
		if(MerchantUtil.fetchInstitution(portalSession,request.getId())==null) {
			throw new PortalException(PortalException.ID_INVALID);
		}
	   if(WalletUtil.validateEAccountId(portalSession,request.getMerchant_id(),request.getE_account_id())) {
		   throw new PortalException(PortalException.INVALID_E_ACCOUNT_ID);
	   }
	   CommonUtil.validateMandatoryInput(request.getHold_id(), TypeConstants.HOLD_ID_LENGTH, PortalException.INVALID_HOLD_ID);
	    if(CommonUtil.regexValidation(request.getHold_id(),Constants.INVALID_ALPHA_NUMERIC)) {
		   throw new PortalException(PortalException.INVALID_HOLD_ID);
	   }
	  
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		HoldAmountDTO request = (HoldAmountDTO)ioMsg;
		ProcessAcctHoldDTO response=WalletUtil.holdReleaseWalletBalance(portalSession,request.getE_account_id(),request.getHold_amt()
				,request.getMerchant_id(),null,request.getHold_id(),Constants.RELEASE_BAL,Constants.E_WALLET,aatmaUtil);	
		if(!response.getResponse_code().equals(Constants.SUCCESS_CODE)) {
			request.setResp_code(response.getResponse_code());	
			request.setResp_msg(response.getResponse_display_message());
		}
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		entityKeys.add("e_account_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(HoldAmountDTO.class);
		return processMetaVO;
	}

}
