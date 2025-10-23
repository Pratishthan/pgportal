package com.fonepaisa.portal.aatma.service;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.aatma.vo.ActivateUserVO;
import com.fonepaisa.portal.aatma.vo.ResetUserPasswordVO;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.exception.PortalException;

@Service
public class ResetUserPwdImpl  implements AATMARequestInterface{
	Logger log = Logger.getLogger(ActivateUsers.class);
	@SuppressWarnings("unchecked")
	
	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj) throws PortalException {
		ResetUserPasswordVO activateUserVO = (ResetUserPasswordVO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.RESET_PWD);
		JSONObject resetUserPassword = new JSONObject();
		resetUserPassword.put(AATMAConstants.NAME,AATMAConstants.RESET_PWD);
		resetUserPassword.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		resetUserPassword.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		resetUserPassword.put(AATMAConstants.INSTN_ID,activateUserVO.getInstnId());
		resetUserPassword.put(AATMAConstants.FMT_USER_ID,activateUserVO.getFmtUserId());
		resetUserPassword.put(AATMAConstants.USER_ID,activateUserVO.getUserId());
		log.info("activate user for "+resetUserPassword.toString());
		aatmaRequest.add(resetUserPassword);
		return aatmaRequest;

	}

	@Override
	public String prepareHashMessage(PortalSession portalSession, Object inputObj, JSONArray msgArray) {
		
		return null;
	}

	@Override
	public boolean isHashImplemented(PortalSession portalSession, Object msgObject) {
		
		return false;
	}

	@Override
	public JSONArray setHashToMessage(PortalSession portalSession, String signData, JSONArray msgArray) {
		
		return null;
	}

	@Override
	public String getType() {
		
		return AATMAConstants.RESET_PWD;
	}

}
