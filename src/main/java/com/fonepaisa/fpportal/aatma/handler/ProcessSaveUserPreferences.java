package com.fonepaisa.fpportal.aatma.handler;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.StoreIdDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.exception.PortalException;

public class ProcessSaveUserPreferences implements AATMARequestHandlerInterface {
	Logger logger = Logger.getLogger(ProcessSaveUserPreferences.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
				
		StoreIdDTO storeId = (StoreIdDTO)inputObj;
		logger.info("INSIDE___  " +storeId.toString());
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.SAVE_USER_PREFERNCES);
		JSONObject resetstoreId = new JSONObject();
		resetstoreId.put(AATMAConstants.NAME,AATMAConstants.SAVE_USER_PREFERNCES);
		resetstoreId.put(AATMAConstants.INSTN_ID,storeId.getInstn_id());
		resetstoreId.put(AATMAConstants.USER_ID,storeId.getUser_id());
		resetstoreId.put(AATMAConstants.STORE_ID,storeId.getstore_id());
		resetstoreId.put(AATMAConstants.TOKEN,storeId.getToken());
		resetstoreId.put(AATMAConstants.MSG_VER,storeId.getMsg_ver());
		resetstoreId.put(AATMAConstants.MSG_HASH,storeId.getMsg_hash());
		resetstoreId.put(AATMAConstants.DEVICE_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		//resetstoreId.put(AATMAConstants.DEVICE_ID,AATMAConstants.PORTAL_DEVICE_TYPE);
		aatmaRequest.add(resetstoreId);
		logger.info("Pass1"+aatmaRequest.toString());
		return aatmaRequest;	
		//return null;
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
