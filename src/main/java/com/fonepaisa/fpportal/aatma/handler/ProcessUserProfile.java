package com.fonepaisa.fpportal.aatma.handler;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.ProcUserProfileDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class ProcessUserProfile implements AATMARequestHandlerInterface {

	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		ProcUserProfileDTO procUsrDTO = (ProcUserProfileDTO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.PROCESS_USER_PROFILE);
		JSONObject procUsrMessage = new JSONObject();
		procUsrMessage.put(AATMAConstants.NAME,AATMAConstants.PROCESS_USER_PROFILE);
		procUsrMessage.put(AATMAConstants.TXN_TYPE,procUsrDTO.getTxn_type());
		procUsrMessage.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		procUsrMessage.put(AATMAConstants.INSTN_ID,procUsrDTO.getInstn_id());
		procUsrMessage.put(AATMAConstants.USER_ID,procUsrDTO.getUser_id());
		procUsrMessage.put(AATMAConstants.TOKEN,procUsrDTO.getToken());
		procUsrMessage.put(AATMAConstants.FMT_USER_ID,procUsrDTO.getFmt_user_id());
		procUsrMessage.put(AATMAConstants.DEVICE_ID,AATMAConstants.PORTAL_DEVICE_TYPE);
		procUsrMessage.put(AATMAConstants.DEVICE_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		procUsrMessage.put(AATMAConstants.PREFERENCES,procUsrDTO.getPreferences());
		aatmaRequest.add(procUsrMessage);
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
