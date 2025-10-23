package com.fonepaisa.portal.impl.process;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.AddUserProcessDTO;
import com.fonepaisa.portal.dto.process.CreateWalletUserDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;
@Component
public class CreateWalletUserImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	
	@Override
	public String getType() {
		return ProcessRequestConstants.CREATE_USER;
	}
	public String getHash(PortalSession portalSession,
			ProcessDTO inquireDto) throws PortalException {
		CreateWalletUserDTO request = (CreateWalletUserDTO)inquireDto;
		request.postConstruct();
		return request.getId()+Constants.HASH_DELIMITER+request.getMerchant_id()+Constants.HASH_DELIMITER+request.getConsumer_id()+Constants.HASH_DELIMITER
				+request.getE_account_id()+Constants.HASH_DELIMITER+request.getMobile_no()+Constants.HASH_DELIMITER
				+request.getEmail_id()+Constants.HASH_DELIMITER+request.getAccount_no()+Constants.HASH_DELIMITER
				+request.getBank_ifsc_code()+Constants.HASH_DELIMITER;
	}
	
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		CreateWalletUserDTO request = (CreateWalletUserDTO)ioMsg;
		if(!CommonUtil.isSet(request.getInstn_id())) {
			CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.MERCHANT_ID_INVALID);
			request.setInstn_id(request.getMerchant_id());
		}
		if(!CommonUtil.isSet(request.getRole())) {
			request.setRole(Constants.CONSUMER);
		}
		CommonUtil.validateMandatoryInput(request.getE_account_id(),TypeConstants.ACCOUNT_ID_LENGTH, PortalException.INVALID_E_ACCOUNT_ID);
		CommonUtil.commonValidation(portalSession, request);
		WalletUtil.validateAddUserWithWallet(portalSession,request);

	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		CreateWalletUserDTO request = (CreateWalletUserDTO)ioMsg;
		WalletUtil.addUserWithWallet(portalSession,request,aatmaUtil);	
		return;
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(CreateWalletUserDTO.class);
		return processMetaVO;
	}

}
