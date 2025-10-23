package com.fonepaisa.portal.aatma.service;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service
public class AuthUploadClientMessageService implements AATMARequestInterface {
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj)
			throws PortalException {
		AuthorizeMessageVO authenticateMsg = (AuthorizeMessageVO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.AUTH_MSG);
		JSONObject authenticateMessage = new JSONObject();
		authenticateMessage.put(AATMAConstants.NAME,AATMAConstants.AUTH_MSG);
		authenticateMessage.put(AATMAConstants.INSTN_ID,authenticateMsg.getInstnId());
		authenticateMessage.put(AATMAConstants.INSTN_PROG_ID,UploadConstants.UPLOAD_CLIENT);
		authenticateMessage.put(AATMAConstants.FMT_USER_ID,authenticateMsg.getFmtUserId());
		authenticateMessage.put(AATMAConstants.USER_ID,authenticateMsg.getUserId());
		authenticateMessage.put(AATMAConstants.DEVICE_TYPE,authenticateMsg.getDeviceType());
		authenticateMessage.put(AATMAConstants.DEVICE_ID,authenticateMsg.getDeviceId());
		authenticateMessage.put(AATMAConstants.TOKEN,authenticateMsg.getToken());
		authenticateMessage.put(AATMAConstants.MSG_HASH,authenticateMsg.getMsgHash());
		authenticateMessage.put(AATMAConstants.HASH_INPUT,authenticateMsg.getHashInput());
		
		aatmaRequest.add(authenticateMessage);
		
		return aatmaRequest;
	}

	@Override
	public String prepareHashMessage(PortalSession portalSession,
			Object inputObj, JSONArray msgArray) {
		return null;
	}

	@Override
	public boolean isHashImplemented(PortalSession portalSession,
			Object msgObject) {
		return false;
	}

	@Override
	public JSONArray setHashToMessage(PortalSession portalSession,
			String signData, JSONArray msgArray) {
		return null;
	}

	@Override
	public String getType() {
		return AATMAConstants.AUTH_UPLCNT_MSG;
	}

}
