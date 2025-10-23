package com.fonepaisa.fpportal.message;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.vo.ApiMessageVO;
import com.fonepaisa.fpportal.vo.LoginMessageVO;
import com.fonepaisa.portal.common.Constants;

public class MessageDrawer {
	LoginMessageVO messageVO;
	public LoginMessageVO getLoginJSONMessage(String instnId, String userName, String password) {
		messageVO = new LoginMessageVO();
		messageVO.setName(Constants.LOGIN);
		messageVO.setVer(Constants.VER_ONE);
		messageVO.setDevice_id(Constants.DEVICE_ID_V);
		messageVO.setMsg_ver(Constants.LOGIN_VER);
		messageVO.setMsg_originator(Constants.PORTAL_TEMP);
		messageVO.setMti(Constants.CTRL_REQUEST_TYPE);
		messageVO.setMsg_type(Constants.MSG_TYPE_REAL);
		messageVO.setTxn_type(Constants.LOGIN_TXN);
		JSONObject DateTime = getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		messageVO.setDate(date);
		messageVO.setTime(time);
		messageVO.setStan(Constants.STAN_TEMP);
		// messageVO.setRrn(getRRN(date, time, messageVO.getStan()));
		messageVO.setRrn("533819302239");
		messageVO.setInstn_Id(instnId);
		messageVO.setFmt_user_id(userName);
		messageVO.setPassword(password);
		return messageVO;
	}

	@SuppressWarnings("unchecked")
	public static JSONObject getDateTime() {
		JSONObject dateTime = new JSONObject();
		Date date = new Date();
		SimpleDateFormat tf = new SimpleDateFormat(Constants.MIN_FORMAT);
		SimpleDateFormat df = new SimpleDateFormat(Constants.DATE_FORMAT);
		String formattedDate = df.format(date);
		String formattedTime = tf.format(date);
		dateTime.put(Constants.DATE, formattedDate);
		dateTime.put(Constants.TIME, formattedTime);
		return dateTime;
	}

	public static String getRRN(String date, String time, String stan) {
		String rrn = date + time + stan;
		return rrn;
	}

	public LoginMessageVO getLogoutJSONMessage(String token, String userId,	String instnId) {
		messageVO = new LoginMessageVO();
		messageVO.setName(Constants.LOGOUT);
		messageVO.setVer(Constants.VER_ONE);
		messageVO.setDevice_id(Constants.DEVICE_ID_V);
		messageVO.setMsg_ver(Constants.LOGIN_VER);
		messageVO.setMsg_originator(Constants.PORTAL_TEMP);
		messageVO.setMti(Constants.CTRL_REQUEST_TYPE);
		messageVO.setMsg_type(Constants.MSG_TYPE_REAL);
		messageVO.setTxn_type(Constants.LOGIN_TXN);
		JSONObject DateTime = getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		messageVO.setDate(date);
		messageVO.setTime(time);
		messageVO.setToken(token);
		messageVO.setStan(Constants.STAN_TEMP);
		// messageVO.setRrn(getRRN(date, time, messageVO.getStan()));
		messageVO.setRrn("533819302239");
		messageVO.setInstn_Id(instnId);
		messageVO.setFmt_user_id(userId);
		return messageVO;
	}

	public ApiMessageVO getAPIJSONMessage(String name) {
		ApiMessageVO apiMessageVO = new ApiMessageVO();
		apiMessageVO.setInstn_id("TARNEA");
		apiMessageVO.setDevice_type("7");
		return apiMessageVO;
	}

}
