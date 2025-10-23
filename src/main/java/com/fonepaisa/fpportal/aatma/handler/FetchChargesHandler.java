package com.fonepaisa.fpportal.aatma.handler;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.ChargesAATMADTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.exception.PortalException;

public class FetchChargesHandler  implements AATMARequestHandlerInterface {
	Logger logger = Logger.getLogger(FetchChargesHandler.class);
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		ChargesAATMADTO request = (ChargesAATMADTO) inputObj;
		JSONArray aatmaRequest 		= new JSONArray();
		JSONObject charge_object	= new JSONObject();
		aatmaRequest.add(AATMAConstants.FETCH_CHARGE);
		aatmaRequest.add(charge_object);
		charge_object.put(AATMAConstants.DEVICE_ID,request.getDevice_id());
		charge_object.put(AATMAConstants.INSTN_ID,request.getInstn_id());
		charge_object.put(AATMAConstants.EVENT_ID,request.getEvent_id());
		charge_object.put(AATMAConstants.CALC_SRC,request.getCalc_src());
		charge_object.put(AATMAConstants.AMT,request.getAmt());
		charge_object.put(AATMAConstants.MSG_HASH,request.getMsg_hash());
		charge_object.put(AATMAConstants.USER_ID, request.getUser_id());
		return aatmaRequest;
	}

	@Override
	public String prepareHashMessage(Object inputObj, JSONArray msgArray) {
		ChargesAATMADTO request = (ChargesAATMADTO)inputObj;
        String msgHash="";
        msgHash = CommonUtil.appendHash(msgHash,request.getDevice_id());
        msgHash = CommonUtil.appendHash(msgHash,request.getInstn_id());
        msgHash = CommonUtil.appendHash(msgHash,request.getEvent_id());
        return msgHash;
	}

	@Override
	public boolean isHashImplemented(Object msgObject){
		return true;
	}

	@Override
	public JSONArray setHashToMessage(String signData, JSONArray msgArray) {
		JSONObject msgObject= (JSONObject)msgArray.get(com.fonepaisa.portal.aatma.AATMAConstants.MSG_INDEX);
        msgObject.put(AATMAConstants.MSG_HASH,signData);
        return msgArray;
	}
}
