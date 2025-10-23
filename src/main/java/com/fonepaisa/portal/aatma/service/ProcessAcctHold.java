package com.fonepaisa.portal.aatma.service;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.process.CreateSingleUserForMerchDTO;
import com.fonepaisa.portal.dto.process.ProcessAcctHoldDTO;
import com.fonepaisa.portal.exception.PortalException;

@Service
public class ProcessAcctHold implements AATMARequestInterface{
	Logger log = Logger.getLogger(ProcessAcctHold.class);
	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj) throws PortalException {
		ProcessAcctHoldDTO reqObj = (ProcessAcctHoldDTO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.PROCESS_ACCT_HOLD);
		JSONObject jsonReqObj = new JSONObject();
		jsonReqObj.put(AATMAConstants.NAME,AATMAConstants.PROCESS_ACCT_HOLD);
		jsonReqObj.put(AATMAConstants.VER,AATMAConstants.MSG_INDEX);
		jsonReqObj.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		jsonReqObj.put(AATMAConstants.DEVICE_APP_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		jsonReqObj.put(AATMAConstants.ACCT_FMT_ID,reqObj.getAcct_fmt_id());
		jsonReqObj.put(AATMAConstants.INSTN_ID,reqObj.getInstn_id());
		jsonReqObj.put(AATMAConstants.HOLD_AMT,reqObj.getHold_amt());
		jsonReqObj.put(AATMAConstants.TXN_TYPE,reqObj.getTxn_type());
		jsonReqObj.put(AATMAConstants.ACCT_TYPE,reqObj.getAcct_type().toString());
		jsonReqObj.put(AATMAConstants.HOLD_REASON,reqObj.getHold_reason());
		if(reqObj.getTxn_type().equals(Constants.RELEASE_BAL)) {
		jsonReqObj.put(AATMAConstants.HOLD_ID,reqObj.getHold_id());
		}
		log.info("json being sent "+jsonReqObj.toJSONString());
		aatmaRequest.add(jsonReqObj);
		return aatmaRequest;
	}

	@Override
	public String prepareHashMessage(PortalSession portalSession, Object inputObj, JSONArray msgArray) {
		
		return null;
	}

	@Override
	public boolean isHashImplemented(PortalSession portalSession, Object msgObject) {
		
		return false;
	}

	@Override
	public JSONArray setHashToMessage(PortalSession portalSession, String signData, JSONArray msgArray) {
		
		return null;
	}

	@Override
	public String getType() {
		
		return AATMAConstants.PROCESS_ACCT_HOLD;
	}

}
