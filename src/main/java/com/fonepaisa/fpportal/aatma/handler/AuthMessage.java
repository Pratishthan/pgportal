package com.fonepaisa.fpportal.aatma.handler;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.exception.PortalException;

public class AuthMessage implements AATMARequestHandlerInterface {

	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		AuthorizeMessageVO authenticateMsg = (AuthorizeMessageVO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.AUTH_MSG);
		JSONObject authenticateMessage = new JSONObject();
		authenticateMessage.put(AATMAConstants.NAME,AATMAConstants.AUTH_MSG);
		authenticateMessage.put(AATMAConstants.INSTN_ID,authenticateMsg.getInstnId());
		authenticateMessage.put(AATMAConstants.INSTN_PROG_ID,authenticateMsg.getInstnId());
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
	public String prepareHashMessage(Object inputObj, JSONArray msgArray) {
		return null;
	}

	@Override
	public boolean isHashImplemented(Object msgObject) {
		return false;
	}

	@Override
	public JSONArray setHashToMessage(String signData, JSONArray msgArray) {
		return null;
	}

}
