package com.fonepaisa.portal.impl.process;

import java.math.BigDecimal;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.vo.GetWalletDetailVO;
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
public class HoldWalletUserBalance extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	
	@Override
	public String getType() {
		return ProcessRequestConstants.HOLD_AMOUNT;
	}
	@Override
	public String getHash(PortalSession portalSession,
			ProcessDTO inquireDto) throws PortalException {
		HoldAmountDTO request = (HoldAmountDTO)inquireDto;
		request.postConstruct();
		return request.getId()+Constants.HASH_DELIMITER+request.getMerchant_id()+Constants.HASH_DELIMITER
				+request.getE_account_id()+Constants.HASH_DELIMITER+CommonUtil.decimalString(request.getHold_amt().doubleValue())+Constants.HASH_DELIMITER;
	}
	
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		HoldAmountDTO request = (HoldAmountDTO)ioMsg;
		if(!CommonUtil.isSet(request.getInstn_id())) {
			CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.MERCHANT_ID_INVALID);
			request.setInstn_id(request.getMerchant_id());
		}
		CommonUtil.commonValidation(portalSession, request);
		if(MerchantUtil.fetchInstitution(portalSession,request.getMerchant_id())==null) {
			throw new PortalException(PortalException.MERCHANT_ID_INVALID);
		}
		if(MerchantUtil.fetchInstitution(portalSession,request.getId())==null) {
			throw new PortalException(PortalException.ID_INVALID);
		}
		CommonUtil.validateMandatoryInput(request.getE_account_id(),TypeConstants.ACCOUNT_ID_LENGTH, PortalException.INVALID_E_ACCOUNT_ID);
	   if(WalletUtil.validateEAccountId(portalSession,request.getMerchant_id(),request.getE_account_id())) {
		   throw new PortalException(PortalException.INVALID_E_ACCOUNT_ID);
	   }
		if(request.getHold_amt()==null||request.getHold_amt().doubleValue()<=0) {
			throw new PortalException(PortalException.AMOUNT_MANDATORY);
		}
		if(CommonUtil.isSet(request.getHold_reason())) {
			if(!CommonUtil.regexValidation(request.getHold_reason(),Constants.ATLEAST_ONE_ALPHA)|| request.getHold_reason().length()>TypeConstants.REMARKS_LENGTH) {
				throw new PortalException(PortalException.INVALID_HOLD_REASON);
			}
		}
		//check if avail bal is more than hold
		GetWalletDetailVO bal_detail=WalletUtil.getWalletBal(portalSession, request.getE_account_id(),null,request.getMerchant_id());
		if(bal_detail.getAvail_bal().compareTo(request.getHold_amt())==-1) {
			throw new PortalException(PortalException.INSUFFICIENT_WALLET_BALANCE);
		}
	}
	

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		HoldAmountDTO request = (HoldAmountDTO)ioMsg;
		ProcessAcctHoldDTO response=WalletUtil.holdReleaseWalletBalance(portalSession,request.getE_account_id(),request.getHold_amt()
				,request.getMerchant_id(),request.getHold_reason(),request.getHold_id(),Constants.HOLD_BAL,Constants.E_WALLET,aatmaUtil);	
				 request.setHold_id(response.getHold_id());
		if(!response.getResponse_code().equals(Constants.SUCCESS_CODE)) {
			request.setResp_code(response.getResponse_code());	
			request.setResp_msg(response.getResponse_display_message());
		}
		return;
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
