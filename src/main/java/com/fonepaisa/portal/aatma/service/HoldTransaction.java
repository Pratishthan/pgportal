package com.fonepaisa.portal.aatma.service;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.process.HoldTransactionDTO;
import com.fonepaisa.portal.dto.process.TranRequestData;
import com.fonepaisa.portal.exception.PortalException;

@Service
public class HoldTransaction implements AATMARequestInterface{
	Logger log = Logger.getLogger(HoldTransaction.class);

	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj) throws PortalException {
		HoldTransactionDTO reqObj= (HoldTransactionDTO)inputObj;
		
		JSONArray aatmaRequest= new JSONArray();
		
         
		aatmaRequest.add(AATMAConstants.HOLD_TRANSACTION);
		JSONObject jsonReqObj = new JSONObject();
		
		jsonReqObj.put(AATMAConstants.NAME,AATMAConstants.HOLD_TRANSACTION);
		jsonReqObj.put(AATMAConstants.VER,AATMAConstants.MSG_INDEX);
		jsonReqObj.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		jsonReqObj.put(AATMAConstants.INSTN_ID,reqObj.getInstn_id());
		jsonReqObj.put(AATMAConstants.USER_ID,reqObj.getUser_id());
		jsonReqObj.put(AATMAConstants.TXN_TYPE,reqObj.getTxn_type());
		JSONArray payment_list=new JSONArray();
		for(TranRequestData pay_obj : reqObj.getPayment_list())
		{
			JSONObject temp_obj = new JSONObject();
			temp_obj.put(AATMAConstants.PAYMENT_REFERENCE,pay_obj.getPayment_reference());
			temp_obj.put(AATMAConstants.REMARKS,pay_obj.getRemarks());
			payment_list.add(temp_obj);
		}
		jsonReqObj.put(AATMAConstants.PAYMENT_LIST,payment_list);

		log.info("json being sent hold "+jsonReqObj.toJSONString());
		aatmaRequest.add(jsonReqObj);
		log.info("json array being sent"+aatmaRequest.toString());
		return aatmaRequest;
	}

	@Override
	public String prepareHashMessage(PortalSession portalSession, Object inputObj, JSONArray msgArray) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean isHashImplemented(PortalSession portalSession, Object msgObject) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public JSONArray setHashToMessage(PortalSession portalSession, String signData, JSONArray msgArray) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getType() {
		log.debug("get aatma service");
		return AATMAConstants.HOLD_TRANSACTION;
	}

}
