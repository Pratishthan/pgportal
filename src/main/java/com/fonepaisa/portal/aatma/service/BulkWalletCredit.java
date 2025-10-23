package com.fonepaisa.portal.aatma.service;

import java.util.Date;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.aatma.vo.BulkWalletCreditVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.exception.PortalException;

@Service
public class BulkWalletCredit implements AATMARequestInterface {
	Logger log = Logger.getLogger(BulkWalletCredit.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj)
			throws PortalException {
		BulkWalletCreditVO reqObj = (BulkWalletCreditVO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.BULK_WALLET_CREDIT);
		JSONObject jsonReqObj = new JSONObject();
		jsonReqObj.put(AATMAConstants.NAME,AATMAConstants.BULK_WALLET_CREDIT);
		if(CommonUtil.isSet(reqObj.getVer())){
			jsonReqObj.put(AATMAConstants.VER,reqObj.getVer());
		}else{
			jsonReqObj.put(AATMAConstants.VER,AATMAConstants.MSG_INDEX);
		}
		jsonReqObj.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		Date date = new Date();
		String date_str = CommonUtil.getFormattedDate(date,AATMAConstants.C_DATE_FORMAT);
		String time_str = CommonUtil.getFormattedDate(date,AATMAConstants.C_TIME_FORMAT);
		Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);
		jsonReqObj.put(AATMAConstants.STAN,stan.toString());
		jsonReqObj.put(AATMAConstants.RRN,CommonUtil.getRRN(date_str,time_str,stan.toString()));

		if(CommonUtil.isSet(reqObj.getInstn_id())){
			jsonReqObj.put(AATMAConstants.INSTN_ID,reqObj.getInstn_id());
		}
		if(CommonUtil.isSet(reqObj.getFmt_user_id())){
			jsonReqObj.put(AATMAConstants.FMT_USER_ID,reqObj.getFmt_user_id());
		}
		if(CommonUtil.isSet(reqObj.getUser_id())){
			jsonReqObj.put(AATMAConstants.USER_ID,reqObj.getUser_id());
		}
		if(CommonUtil.isSet(reqObj.getToken())){
			jsonReqObj.put(AATMAConstants.TOKEN,reqObj.getToken());
		}
		
		jsonReqObj.put(AATMAConstants.SESSION_ID,CommonUtil.getBatchSession(portalSession));
		jsonReqObj.put(AATMAConstants.BATCH_ID,reqObj.getBatch_id());
		jsonReqObj.put(AATMAConstants.EVENT_ID,reqObj.getEvent_id());

		log.info("json being sent "+jsonReqObj.toJSONString());
		aatmaRequest.add(jsonReqObj);
		return aatmaRequest;
	}

	@Override
	public String prepareHashMessage(PortalSession portalSession,
			Object inputObj, JSONArray msgArray) {
		return null;
	}

	@Override
	public boolean isHashImplemented(PortalSession portalSession,
			Object msgObject) {
		return false;
	}

	@Override
	public JSONArray setHashToMessage(PortalSession portalSession,
			String signData, JSONArray msgArray) {
		return null;
	}

	@Override
	public String getType() {
		return AATMAConstants.BULK_WALLET_CREDIT;
	}

}
