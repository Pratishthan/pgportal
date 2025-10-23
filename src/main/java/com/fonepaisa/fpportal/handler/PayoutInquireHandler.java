package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestHandlerInterface;
import com.fonepaisa.fpportal.dto.Merchant_inquire_payout;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class PayoutInquireHandler implements AATMARequestHandlerInterface {
	static Logger log = Logger.getLogger(PayoutInquireHandler.class.getName());
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		Merchant_inquire_payout inquire = (Merchant_inquire_payout)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.MERCHANT_INQUIRE_PAYOUT);
		JSONObject inquirePayMsg = new JSONObject();
		inquirePayMsg.put(AATMAConstants.NAME,AATMAConstants.MERCHANT_INQUIRE_PAYOUT);
		inquirePayMsg.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		inquirePayMsg.put(AATMAConstants.VER,inquire.getVer());
		inquirePayMsg.put(AATMAConstants.INSTN_ID,inquire.getInstn_id());
		inquirePayMsg.put(AATMAConstants.FMT_USER_ID,inquire.getFmt_user_id());
		inquirePayMsg.put(AATMAConstants.USER_ID,inquire.getUser_id());
		inquirePayMsg.put(AATMAConstants.DEVICE_ID,inquire.getDevice_id());
		inquirePayMsg.put(AATMAConstants.DEVICE_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		inquirePayMsg.put(AATMAConstants.TOKEN,inquire.getToken());
		inquirePayMsg.put(AATMAConstants.MERCHANT_ID,inquire.getMerchant_id());
		inquirePayMsg.put(AATMAConstants.PAYOUT_FOR_FROM_DATE,inquire.getPayout_start_date());
		inquirePayMsg.put(AATMAConstants.PAYOUT_FOR_TO_DATE,inquire.getPayout_end_date());
		inquirePayMsg.put(AATMAConstants.START_NUM,inquire.getStart_num());
		log.info("json being sent "+inquirePayMsg.toJSONString());
		aatmaRequest.add(inquirePayMsg);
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
