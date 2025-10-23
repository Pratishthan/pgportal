package com.fonepaisa.fpportal.aatma.handler;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.APIKeyDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class GenerateAPIKey implements AATMARequestHandlerInterface {
	Logger logger = Logger.getLogger(GenerateAPIKey.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
				
		APIKeyDTO apiDTO = (APIKeyDTO)inputObj;
		logger.info("INSIDE___  " +apiDTO.toString());
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.GENERATE_API_KEY);
		JSONObject apiKeyJson = new JSONObject();
		apiKeyJson.put(AATMAConstants.NAME,AATMAConstants.GENERATE_API_KEY);
		apiKeyJson.put(AATMAConstants.INSTN_ID,apiDTO.getInstn_id());
		apiKeyJson.put(AATMAConstants.USER_ID,apiDTO.getUser_id());
		apiKeyJson.put(AATMAConstants.TOKEN,apiDTO.getToken());
		apiKeyJson.put(AATMAConstants.MSG_HASH,apiDTO.getMsg_hash());
		apiKeyJson.put(AATMAConstants.DEVICE_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		aatmaRequest.add(apiKeyJson);
		logger.info("Pass1"+aatmaRequest.toString());
		return aatmaRequest;
	}

	@Override
	public String prepareHashMessage(Object inputObj, JSONArray msgArray) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean isHashImplemented(Object msgObject) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public JSONArray setHashToMessage(String signData, JSONArray msgArray) {
		// TODO Auto-generated method stub
		return null;
	}

}