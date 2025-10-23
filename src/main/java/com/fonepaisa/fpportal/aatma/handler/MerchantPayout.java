package com.fonepaisa.fpportal.aatma.handler;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.APIKeyDTO;
import com.fonepaisa.fpportal.dto.GenerateHostfileDTO;
import com.fonepaisa.fpportal.dto.MerchantPayoutDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class MerchantPayout implements AATMARequestHandlerInterface {
	Logger logger = Logger.getLogger(MerchantPayout.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
				
		MerchantPayoutDTO merchPayout = (MerchantPayoutDTO)inputObj;
		logger.info("INSIDE___  " + merchPayout.toString());
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.MERCHANT_PAYOUT);
		JSONObject merchPayoutJson = new JSONObject();
		merchPayoutJson.put(AATMAConstants.NAME,AATMAConstants.MERCHANT_PAYOUT);
		merchPayoutJson.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		merchPayoutJson.put(AATMAConstants.STAN,"00000000");
		merchPayoutJson.put(AATMAConstants.RRN,"000000000000");
		merchPayoutJson.put(AATMAConstants.INSTN_ID,merchPayout.getInstn_id());
		merchPayoutJson.put(AATMAConstants.USER_ID,merchPayout.getUser_id());
		merchPayoutJson.put(AATMAConstants.TOKEN,merchPayout.getToken());
		merchPayoutJson.put(AATMAConstants.MSG_HASH,merchPayout.getMsg_hash());
		merchPayoutJson.put(AATMAConstants.DEVICE_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		merchPayoutJson.put(AATMAConstants.FROM_DATE,merchPayout.getFrom_date());
		merchPayoutJson.put(AATMAConstants.TO_DATE,merchPayout.getTo_date());
		merchPayoutJson.put(AATMAConstants.INCL_MERCHANT_LIST,merchPayout.getIncl_merchant_list());
		merchPayoutJson.put(AATMAConstants.EXCL_MERCHANT_LIST,merchPayout.getExcl_merchant_list());
		aatmaRequest.add(merchPayoutJson);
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