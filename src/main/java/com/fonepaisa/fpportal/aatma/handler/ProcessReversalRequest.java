package com.fonepaisa.fpportal.aatma.handler;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.ProcessReversalRequestDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;

public class ProcessReversalRequest implements AATMARequestHandlerInterface {

	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		ProcessReversalRequestDTO request = (ProcessReversalRequestDTO)inputObj;
		//PROCESS_REVERSAL_REQUEST
		JSONArray aatmaRequest = new JSONArray();
		org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);
		request.setRRN(CommonUtil.getRRN(date,time,stan.toString()));
		request.setStan(stan);
		aatmaRequest.add(AATMAConstants.PROCESS_REVERSAL_REQUEST);
		
		JSONObject message = new JSONObject();
		message.put(AATMAConstants.MERCHANT_ID, request.getMerchant_id());
		message.put(AATMAConstants.USER_ID, request.getUser_id());
		message.put(AATMAConstants.INSTN_ID, request.getInstn_id());
		message.put(AATMAConstants.TOKEN, request.getToken());
		message.put(AATMAConstants.DEVICE_ID,AATMAConstants.PORTAL_DEVICE_TYPE);
		message.put(AATMAConstants.REV_PAY_REF,request.getRev_pay_ref());
		message.put(AATMAConstants.ACTION,request.getAction());
		message.put(AATMAConstants.MTI, AATMAConstants.MTI_VAL);
		message.put(AATMAConstants.STAN, Long.toString(request.getStan()));
		message.put(AATMAConstants.RRN,request.getRRN());
		aatmaRequest.add(message);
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
