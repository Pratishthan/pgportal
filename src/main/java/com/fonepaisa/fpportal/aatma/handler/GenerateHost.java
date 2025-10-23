package com.fonepaisa.fpportal.aatma.handler;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.APIKeyDTO;
import com.fonepaisa.fpportal.dto.GenerateHostfileDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class GenerateHost implements AATMARequestHandlerInterface {
	Logger logger = Logger.getLogger(GenerateHost.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
				
		GenerateHostfileDTO genHost = (GenerateHostfileDTO)inputObj;
		logger.info("INSIDE___  " + genHost.toString());
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.GENERATE_HOST);
		JSONObject genHostJson = new JSONObject();
		genHostJson.put(AATMAConstants.NAME,AATMAConstants.GENERATE_HOST);
		genHostJson.put(AATMAConstants.INSTN_ID,genHost.getInstn_id());
		genHostJson.put(AATMAConstants.USER_ID,genHost.getUser_id());
		genHostJson.put(AATMAConstants.TOKEN,genHost.getToken());
		genHostJson.put(AATMAConstants.MSG_HASH,genHost.getMsg_hash());
		genHostJson.put(AATMAConstants.DEVICE_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		genHostJson.put(AATMAConstants.FROM_DATE,genHost.getFrom_date());
		genHostJson.put(AATMAConstants.TO_DATE,genHost.getTo_date());
		genHostJson.put(AATMAConstants.INCL_URN_LIST,genHost.getIncl_urn_list());
		genHostJson.put(AATMAConstants.EXCL_URN_LIST,genHost.getExcl_urn_list());
		genHostJson.put(AATMAConstants.EVENT_ID,genHost.getEvent_id());
		genHostJson.put(AATMAConstants.BANK_ACCT_ID,genHost.getBank_acct_id());
		aatmaRequest.add(genHostJson);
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