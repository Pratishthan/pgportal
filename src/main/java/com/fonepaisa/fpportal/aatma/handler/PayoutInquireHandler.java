package com.fonepaisa.fpportal.aatma.handler;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestHandlerInterface;
import com.fonepaisa.fpportal.dto.Merchant_inquire_payout;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;

public class PayoutInquireHandler implements AATMARequestHandlerInterface {
	Logger logger = Logger.getLogger(PayoutInquireHandler.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		Merchant_inquire_payout inquire = (Merchant_inquire_payout)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.MERCHANT_INQUIRE_PAYOUT);
		JSONObject inquirePayMsg = new JSONObject();
		inquirePayMsg.put(AATMAConstants.NAME,AATMAConstants.MERCHANT_INQUIRE_PAYOUT);
		inquirePayMsg.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		inquirePayMsg.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		inquirePayMsg.put(AATMAConstants.STAN,"000000");
		inquirePayMsg.put(AATMAConstants.RRN,"000000000000");
		inquirePayMsg.put(AATMAConstants.VER,inquire.getVer());
		inquirePayMsg.put(AATMAConstants.DEVICE_ID,inquire.getDevice_id());
		inquirePayMsg.put(AATMAConstants.DEVICE_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		
		inquirePayMsg.put(AATMAConstants.URN,inquire.getUrn());
		inquirePayMsg.put(AATMAConstants.START_NUM,inquire.getStart_num());
		
		
		String comma_seperated_merchant_list = null;
		if(inquire.getMerchant_id_list() != null && inquire.getMerchant_id_list().size() > 0){
			ArrayList<String> str = inquire.getMerchant_id_list();
			for(int i=0;i<str.size();i++){
				if(i == 0){
					comma_seperated_merchant_list = str.get(i);
				}
				else{
					comma_seperated_merchant_list += ',';
					comma_seperated_merchant_list += str.get(i);
				}
			}
			inquirePayMsg.put(AATMAConstants.INCL_MERCHANT_LIST, comma_seperated_merchant_list);
		}
		
		
		if(inquire.getSign() == null || inquire.getSign() == ""){
			inquirePayMsg.put(AATMAConstants.PAYOUT_FOR_FROM_DATE,inquire.getPayout_start_date());
			inquirePayMsg.put(AATMAConstants.PAYOUT_FOR_TO_DATE,inquire.getPayout_end_date());
			inquirePayMsg.put(AATMAConstants.FMT_USER_ID,inquire.getFmt_user_id());
			inquirePayMsg.put(AATMAConstants.USER_ID,inquire.getUser_id());
			inquirePayMsg.put(AATMAConstants.INSTN_ID,inquire.getInstn_id());
			inquirePayMsg.put(AATMAConstants.TOKEN,inquire.getToken());
			inquirePayMsg.put(AATMAConstants.MERCHANT_ID,inquire.getMerchant_id());
		}
		else{
			inquire.setPayout_start_date(inquire.getPayout_start_date()+" 00:00:00");
			inquire.setPayout_end_date(inquire.getPayout_end_date()+" 23:59:59");
			inquirePayMsg.put(AATMAConstants.PAYOUT_FOR_FROM_DATE,inquire.getPayout_start_date());
			inquirePayMsg.put(AATMAConstants.PAYOUT_FOR_TO_DATE,inquire.getPayout_end_date());
			inquirePayMsg.put(AATMAConstants.FMT_USER_ID,inquire.getFmt_user_id());
			inquirePayMsg.put(AATMAConstants.INSTN_ID,Constants.DEFAULT_OPERATIONS_ID);
			inquirePayMsg.put(AATMAConstants.MERCHANT_ID,inquire.getId());
		}
		logger.info("json being sent "+inquirePayMsg.toJSONString());
		aatmaRequest.add(inquirePayMsg);
		return aatmaRequest;
	}

	@Override
	public String prepareHashMessage(Object inputObj, JSONArray msgArray) {
		Merchant_inquire_payout inquire = (Merchant_inquire_payout)inputObj;
		String str = new String();
		str += inquire.getId();
		str += "#";
		str += inquire.getFmt_user_id();
		str += "#";
		str += inquire.getToken();
		str += "#";
		return str;
	}

	@Override
	public boolean isHashImplemented(Object msgObject) {
		Merchant_inquire_payout inquire = (Merchant_inquire_payout)msgObject;
		if(inquire.getSign() != null && inquire.getSign() != ""){
			return true;
		}
		else{
			return false;
		}
	}

	@Override
	public JSONArray setHashToMessage(String signData, JSONArray msgArray) {
		JSONObject msgObject= (JSONObject)msgArray.get(com.fonepaisa.portal.aatma.AATMAConstants.MSG_INDEX);
		msgObject.put(AATMAConstants.MSG_HASH,signData);
		return msgArray;
	}

}
