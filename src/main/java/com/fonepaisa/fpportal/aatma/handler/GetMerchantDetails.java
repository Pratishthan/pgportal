package com.fonepaisa.fpportal.aatma.handler;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.MerchantDetailsDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class GetMerchantDetails implements AATMARequestHandlerInterface {

	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		MerchantDetailsDTO merchantDTO = (MerchantDetailsDTO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.GET_MERCHANT_DETAIL);
		JSONObject merchDetMsg = new JSONObject();
		merchDetMsg.put(AATMAConstants.NAME,AATMAConstants.GET_MERCHANT_DETAIL);
		merchDetMsg.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		merchDetMsg.put(AATMAConstants.MSG_ORIGINATOR, AATMAConstants.PORTAL_MSG_ORIG);
		merchDetMsg.put(AATMAConstants.INSTN_ID,merchantDTO.getInstnId());
		merchDetMsg.put(AATMAConstants.MSG_TYPE,"R");
		merchDetMsg.put(AATMAConstants.DATE,merchantDTO.getDate());
		merchDetMsg.put(AATMAConstants.TIME,merchantDTO.getTime());
		merchDetMsg.put(AATMAConstants.STAN,merchantDTO.getStan());
		merchDetMsg.put(AATMAConstants.RRN,merchantDTO.getRrn());
		merchDetMsg.put(AATMAConstants.FMT_USER_ID,merchantDTO.getFmtUserId());
		merchDetMsg.put(AATMAConstants.USER_ID,merchantDTO.getUserId());
		merchDetMsg.put(AATMAConstants.DEVICE_ID,"");
		merchDetMsg.put(AATMAConstants.DEVICE_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		merchDetMsg.put(AATMAConstants.TOKEN,merchantDTO.getToken());
		merchDetMsg.put(AATMAConstants.TXN_TYPE,"L");
		
		aatmaRequest.add(merchDetMsg);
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
