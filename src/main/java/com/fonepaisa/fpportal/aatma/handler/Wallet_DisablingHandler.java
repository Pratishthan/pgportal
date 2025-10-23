package com.fonepaisa.fpportal.aatma.handler;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestHandlerInterface;
import com.fonepaisa.fpportal.dto.Wallet_disablingDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class Wallet_DisablingHandler  implements AATMARequestHandlerInterface {
	Logger logger = Logger.getLogger(Wallet_DisablingHandler.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		Wallet_disablingDTO WTR = (Wallet_disablingDTO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.WALLET_DISABLING);
		JSONObject WTRReqMsg = new JSONObject();
		WTRReqMsg.put(AATMAConstants.NAME,AATMAConstants.WALLET_DISABLING);
		WTRReqMsg.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		WTRReqMsg.put(AATMAConstants.VER,AATMAConstants.MSG_INDEX);
		WTRReqMsg.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		WTRReqMsg.put(AATMAConstants.DEVICE_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		WTRReqMsg.put(AATMAConstants.DEVICE_ID,"");
		WTRReqMsg.put(AATMAConstants.TXN_TYPE,"D");
 		WTRReqMsg.put(AATMAConstants.INSTN_ID,WTR.getInstn_id());
		WTRReqMsg.put(AATMAConstants.FMT_USER_ID,WTR.getFmt_user_id());
		WTRReqMsg.put(AATMAConstants.WALLET_FMT_ID,WTR.getFmt_user_id());
		WTRReqMsg.put(AATMAConstants.USER_ID,"");
		WTRReqMsg.put(AATMAConstants.TOKEN,"");
		logger.info("json being sent "+WTRReqMsg.toJSONString());
		aatmaRequest.add(WTRReqMsg);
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

