package com.fonepaisa.portal.aatma.service;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.aatma.vo.ActivateUserVO;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.exception.PortalException;

@Service
public class ActivateUsers implements AATMARequestInterface {
	Logger log = Logger.getLogger(ActivateUsers.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj)
			throws PortalException {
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
		log.info("activate user for "+activateUserMessage.toString());
		aatmaRequest.add(activateUserMessage);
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
		return AATMAConstants.ACTIVATE_USER;
	}

}
