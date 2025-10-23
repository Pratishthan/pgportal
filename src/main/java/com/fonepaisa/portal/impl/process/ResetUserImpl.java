package com.fonepaisa.portal.impl.process;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.ResetUserPasswordVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.INMT;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.ResetUserDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class ResetUserImpl  extends ProcessImpl implements ProcessRequestInterface{


	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(ResetUserImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.RESET_USER;
	}
	@Override
	public String getHash(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		return null;
	}
	@Override
	public void authorize(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		ResetUserDTO request =  (ResetUserDTO) ioMsg;
		log.info("authorize "+request.toString());
		if(CommonUtil.isSet(request.getG_captcha())){
			CommonUtil.verifyGoogleCaptcha(request.getG_captcha());
		}else{
			super.authorize(portalSession, ioMsg);
		}
		return; 
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		ResetUserDTO request =  (ResetUserDTO) ioMsg;
		CommonUtil.validateMandatoryInput(request.getRe_instn_id(),TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		
		INMT inmt = MerchantUtil.fetchInstitution(portalSession,request.getRe_instn_id());
		if(inmt==null) {
			log.info("This merchant does not exists");
			throw new PortalException(PortalException.MERCHANT_ID_INVALID);
		}
		CommonUtil.validateMandatoryInput(request.getRe_fmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.USER_ID_INVALID);
		UserUtil.getUserDetailsOnFMTID(portalSession, request.getRe_instn_id(),request.getRe_fmt_user_id());			
		return;
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		log.info("reset user process");
		ResetUserDTO request =  (ResetUserDTO) ioMsg;
		ResetUserPasswordVO act_usr  = new ResetUserPasswordVO();
		act_usr.setUserId(request.getRe_user_id());
		act_usr.setInstnId(request.getRe_instn_id());
		act_usr.setFmtUserId(request.getRe_fmt_user_id());
		log.debug("activate user info"+act_usr.toString());
		try{
			log.info("requesting to reset user for "+act_usr.toString());
			aatmaUtil.resetUserPasswd(portalSession, act_usr);
			log.info("response for resetting user for "+act_usr.toString());
			if(act_usr.getResponseCode().equals(Constants.SUCCESS_CODE)){
				return;
			}else{
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
		}catch(PortalException e){
			throw e;
		}catch(Exception e){
			LoggerUtil.getStackTrace(e, portalSession);
		}
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("re_instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("re_instn_id");
		entityKeys.add("re_fmt_user_ids");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(ResetUserDTO.class);
		return processMetaVO;
	}

}
