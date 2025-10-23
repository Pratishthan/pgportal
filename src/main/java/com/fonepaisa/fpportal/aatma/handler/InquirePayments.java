package com.fonepaisa.fpportal.aatma.handler;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.MerchantInquirePayments;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class InquirePayments implements AATMARequestHandlerInterface {

	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		MerchantInquirePayments inquire = (MerchantInquirePayments)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.MERCHANT_INQUIRE_PAYMENTS);
		JSONObject inquirePayMsg = new JSONObject();
		inquirePayMsg.put(AATMAConstants.NAME,AATMAConstants.MERCHANT_INQUIRE_PAYMENTS);
		inquirePayMsg.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		inquirePayMsg.put(AATMAConstants.VER,inquire.getVer());
		inquirePayMsg.put(AATMAConstants.MTI,"S");
		inquirePayMsg.put(AATMAConstants.INSTN_ID,inquire.getInstn_id());
		inquirePayMsg.put(AATMAConstants.FMT_USER_ID,inquire.getFmt_user_id());
		inquirePayMsg.put(AATMAConstants.USER_ID,inquire.getUser_id());
		inquirePayMsg.put(AATMAConstants.DEVICE_ID,"");
		inquirePayMsg.put(AATMAConstants.MERCHANT_ID,inquire.getMerchant_id());
		inquirePayMsg.put(AATMAConstants.DEVICE_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		inquirePayMsg.put(AATMAConstants.TOKEN,inquire.getToken());
		inquirePayMsg.put(AATMAConstants.STATUS,String.valueOf(inquire.getStatus()));
		inquirePayMsg.put(AATMAConstants.SUB_STATUS,inquire.getSub_status());
		inquirePayMsg.put(AATMAConstants.OPERATOR_ID,inquire.getOperator_id());		
		inquirePayMsg.put(AATMAConstants.SEARCH,inquire.getSearch());
		inquirePayMsg.put(AATMAConstants.STORE_ID,inquire.getStore_id());
        inquirePayMsg.put(AATMAConstants.CONSUMER_INSTN_ID,inquire.getConsumer_instn_id());
		if (inquire.getConsumer_id()!="" ){
			inquirePayMsg.put(AATMAConstants.CONSUMER_ID,inquire.getConsumer_id());
		}
		inquirePayMsg.put(AATMAConstants.FROM_DATE,inquire.getFrom_date());
		inquirePayMsg.put(AATMAConstants.TO_DATE,inquire.getTo_date());
		inquirePayMsg.put(AATMAConstants.FROM_AMT,inquire.getFrom_amt());
		inquirePayMsg.put(AATMAConstants.TO_AMT,inquire.getTo_amt());
		inquirePayMsg.put(AATMAConstants.START_NUM,inquire.getStart_num());
		inquirePayMsg.put(AATMAConstants.END_NUM,inquire.getEnd_num());
		inquirePayMsg.put(AATMAConstants.IGN_STATUS,inquire.getIgn_status());
		inquirePayMsg.put(AATMAConstants.PAYMENT_REFERENCE,inquire.getPayment_reference());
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
