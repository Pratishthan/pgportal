package com.fonepaisa.fpportal.aatma.handler;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.ForgotPasswordDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.exception.PortalException;

public class ProcessForgotPassword implements AATMARequestHandlerInterface{
	Logger logger = Logger.getLogger(ProcessForgotPassword.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
				
		ForgotPasswordDTO forgotPassword = (ForgotPasswordDTO)inputObj;
		logger.info("INSIDE___  " +forgotPassword.toString());
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.RESET_PASSWORD);
		JSONObject resetForgotPassword = new JSONObject();
		resetForgotPassword.put(AATMAConstants.NAME,AATMAConstants.RESET_PASSWORD);
		resetForgotPassword.put(AATMAConstants.INSTN_ID,forgotPassword.getInstitutionID());
		resetForgotPassword.put(AATMAConstants.FMT_USER_ID,forgotPassword.getUserID());
		resetForgotPassword.put(AATMAConstants.PASSWORD, forgotPassword.getPassword());
		resetForgotPassword.put(AATMAConstants.SUPER_USER_ID,forgotPassword.getIntSupervisorID());
		resetForgotPassword.put(AATMAConstants.SUPER_FMT_USER_ID,forgotPassword.getSupervisorID());
		resetForgotPassword.put(AATMAConstants.SUPER_USER_PASSWORD, forgotPassword.getSupervisorPassword());

        @SuppressWarnings("static-access")
		org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		resetForgotPassword.put(AATMAConstants.DATE,date);
		resetForgotPassword.put(AATMAConstants.TIME,time);
		resetForgotPassword.put(AATMAConstants.MSG_VER, AATMAConstants.BASE_VER);
		resetForgotPassword.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);
		resetForgotPassword.put(AATMAConstants.STAN,stan);
		resetForgotPassword.put(AATMAConstants.RRN,CommonUtil.getRRN(date,time,stan.toString()));
		resetForgotPassword.put(AATMAConstants.TXN_TYPE,"X");
		resetForgotPassword.put(AATMAConstants.TOKEN,null);
		resetForgotPassword.put(AATMAConstants.MSG_ORIGINATOR,"D");
		resetForgotPassword.put(AATMAConstants.TRAN_SUBTYPE,"L");
		aatmaRequest.add(resetForgotPassword);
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