package com.fonepaisa.fpportal.aatma.handler;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.ChangePasswordDTO;
import com.fonepaisa.fpportal.dto.ForgotPasswordDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;


public class ChangePassword implements AATMARequestHandlerInterface{
	Logger logger = Logger.getLogger(ChangePassword.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
				
		ChangePasswordDTO changePassword = (ChangePasswordDTO)inputObj;
		logger.info("INSIDE___  " +changePassword.toString());
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.CHANGE_PWD);
		JSONObject changePwdJSON = new JSONObject();
		changePwdJSON.put(AATMAConstants.VER,1);
		changePwdJSON.put(AATMAConstants.NAME,AATMAConstants.CHANGE_PWD);
		changePwdJSON.put(AATMAConstants.INSTN_ID,changePassword.getInstnId());
		changePwdJSON.put(AATMAConstants.USER_ID,changePassword.getUserId());
		changePwdJSON.put(AATMAConstants.FMT_USER_ID,changePassword.getFmtUserId());
		changePwdJSON.put(AATMAConstants.OLD_PASSWORD, changePassword.getCurrPassword());
		changePwdJSON.put(AATMAConstants.NEW_LOGIN_PASSWORD,changePassword.getNewPassword());

        @SuppressWarnings("static-access")
		org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		changePwdJSON.put(AATMAConstants.DATE,date);
		changePwdJSON.put(AATMAConstants.TIME,time);
		changePwdJSON.put(AATMAConstants.MSG_VER, AATMAConstants.BASE_VER);
		changePwdJSON.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);
		changePwdJSON.put(AATMAConstants.STAN,stan.toString());
		changePwdJSON.put(AATMAConstants.RRN,CommonUtil.getRRN(date,time,stan.toString()));
		changePwdJSON.put(AATMAConstants.TXN_TYPE,"H");
		changePwdJSON.put(AATMAConstants.TOKEN,changePassword.getToken());
		changePwdJSON.put(AATMAConstants.TRAN_SUBTYPE,"L");
		changePwdJSON.put(AATMAConstants.MSG_ORIGINATOR,"W");
		changePwdJSON.put(AATMAConstants.DEVICE_ID,"7");
		changePwdJSON.put(AATMAConstants.DEVICE_TYPE,"7");
		changePwdJSON.put(AATMAConstants.MSG_TYPE,"R");
		aatmaRequest.add(changePwdJSON);
		logger.info("Pass1"+aatmaRequest.toString());
		return aatmaRequest;	
		//return null;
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