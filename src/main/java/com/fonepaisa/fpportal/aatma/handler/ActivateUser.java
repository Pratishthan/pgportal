package com.fonepaisa.fpportal.aatma.handler;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.aatma.vo.ActivateUserVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class ActivateUser implements AATMARequestHandlerInterface {

	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		ActivateUserVO activateUserVO = (ActivateUserVO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.ACTIVATE_USER);
		JSONObject activateUserMessage = new JSONObject();
		activateUserMessage.put(AATMAConstants.NAME,AATMAConstants.ACTIVATE_USER);
		activateUserMessage.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		activateUserMessage.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		activateUserMessage.put(AATMAConstants.INSTN_ID,activateUserVO.getInstnId());
		activateUserMessage.put(AATMAConstants.FMT_USER_ID,activateUserVO.getFmtUserId());
		activateUserMessage.put(AATMAConstants.STAN,activateUserVO.getStan());
		activateUserMessage.put(AATMAConstants.USER_ID,activateUserVO.getUserId());
		activateUserMessage.put(AATMAConstants.DEVICE_ID,activateUserVO.getDeviceId());
		activateUserMessage.put(AATMAConstants.DEVICE_TYPE,activateUserVO.getDeviceType());
		activateUserMessage.put(AATMAConstants.TOKEN,activateUserVO.getToken());
		activateUserMessage.put(AATMAConstants.TXN_TYPE,activateUserVO.getTxnType());
		activateUserMessage.put(AATMAConstants.HASH_INPUT,activateUserVO.getHashInput());
		activateUserMessage.put(AATMAConstants.MSG_HASH,activateUserVO.getMsgHash());
		activateUserMessage.put(AATMAConstants.ACT_INSTN_ID,activateUserVO.getActInstnId());
		activateUserMessage.put(AATMAConstants.ACT_FMT_USER_ID_STR,activateUserVO.getActFmtUserIds());
		activateUserMessage.put(AATMAConstants.MSG_ORIGINATOR,activateUserVO.getMessageOrig());
		
		aatmaRequest.add(activateUserMessage);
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
