package com.fonepaisa.fpportal.aatma.handler;

import java.util.Date;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestHandlerInterface;
import com.fonepaisa.fpportal.dto.ProcessOtpDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.exception.PortalException;

public class ProcessOTP  implements AATMARequestHandlerInterface {
	Logger log = Logger.getLogger(ProcessOTP.class);
		@SuppressWarnings("unchecked")
		@Override
		public JSONArray prepareMessage(Object inputObj) throws PortalException {
			ProcessOtpDTO pOtp = (ProcessOtpDTO)inputObj;
			JSONArray aatmaRequest= new JSONArray();
			aatmaRequest.add(AATMAConstants.PROCESS_OTP);
			JSONObject pOtpReqMsg = new JSONObject();
			pOtpReqMsg.put(AATMAConstants.NAME,AATMAConstants.PROCESS_OTP);
			pOtpReqMsg.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
			pOtpReqMsg.put(AATMAConstants.VER,AATMAConstants.MSG_INDEX);
			pOtpReqMsg.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
			if(pOtp.getDevice_type() == null || pOtp.getDevice_type().trim().isEmpty()){
				pOtpReqMsg.put(AATMAConstants.DEVICE_APP_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
			}else{
				pOtpReqMsg.put(AATMAConstants.DEVICE_APP_TYPE, pOtp.getDevice_type());
			}
			if(pOtp.getDevice_id() == null || pOtp.getDevice_id().trim().isEmpty()){
				pOtpReqMsg.put(AATMAConstants.DEVICE_APP_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
			}else{
				pOtpReqMsg.put(AATMAConstants.DEVICE_APP_TYPE, pOtp.getDevice_id());
			}

			Date date = new Date();
			String date_str = CommonUtil.getFormattedDate(date,AATMAConstants.C_DATE_FORMAT);
			String time_str = CommonUtil.getFormattedDate(date,AATMAConstants.C_TIME_FORMAT);
			pOtpReqMsg.put(AATMAConstants.DATE,date_str);
			pOtpReqMsg.put(AATMAConstants.TIME,time_str);
			Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);
			if(pOtp.getStan() == null || pOtp.getStan().trim().isEmpty()){
				pOtpReqMsg.put(AATMAConstants.STAN,stan.toString());
			}else{
				pOtpReqMsg.put(AATMAConstants.STAN, pOtp.getStan());
			}
			if(pOtp.getRrn() == null || pOtp.getRrn().trim().isEmpty()){
				pOtpReqMsg.put(AATMAConstants.RRN,CommonUtil.getRRN(date_str,time_str,stan.toString()));
			}else{
				pOtpReqMsg.put(AATMAConstants.RRN, pOtp.getRrn());
			}
			pOtpReqMsg.put(AATMAConstants.TOKEN,pOtp.getToken());
			pOtpReqMsg.put(AATMAConstants.INSTN_ID,pOtp.getInstn_id());
			pOtpReqMsg.put(AATMAConstants.USER_ID,pOtp.getUser_id());
			pOtpReqMsg.put(AATMAConstants.FMT_USER_ID,pOtp.getFmt_user_id());
			pOtpReqMsg.put(AATMAConstants.TXN_TYPE,pOtp.getTxn_type());
			pOtpReqMsg.put(AATMAConstants.ENTITY_TYPE,pOtp.getEntity_type());
			pOtpReqMsg.put(AATMAConstants.FIELD_1,pOtp.getField_1());
			pOtpReqMsg.put(AATMAConstants.FIELD_2,pOtp.getField_2());
			pOtpReqMsg.put(AATMAConstants.FIELD_3,pOtp.getField_3());
			pOtpReqMsg.put(AATMAConstants.FIELD_4,pOtp.getField_4());
			pOtpReqMsg.put(AATMAConstants.FIELD_5,pOtp.getField_5());
			pOtpReqMsg.put(AATMAConstants.TEMPLATE_ID,pOtp.getTemplate_id());
			pOtpReqMsg.put(AATMAConstants.ADDNL_NOTIF_DATA,pOtp.getAddnl_notif_data());
			pOtpReqMsg.put(AATMAConstants.OTP,pOtp.getOtp());
			pOtpReqMsg.put(AATMAConstants.HOTP_KEY,pOtp.getHotp_key());
			
			if(CommonUtil.isSet(pOtp.getNotif_fmt_user_id())){
				pOtpReqMsg.put(AATMAConstants.NOTIF_FMT_USER_ID,pOtp.getNotif_fmt_user_id());
			}
			if(CommonUtil.isSet(pOtp.getNotif_instn_id())){
				pOtpReqMsg.put(AATMAConstants.NOTIF_INSTN_ID,pOtp.getNotif_instn_id());
			}
			if(CommonUtil.isSet(pOtp.getValidation_ctx())){
				pOtpReqMsg.put(AATMAConstants.VALIDATION_CTX,pOtp.getValidation_ctx());
			}
			if(pOtp.getMsg_hash()!= null){
				pOtpReqMsg.put(AATMAConstants.MSG_HASH,pOtp.getMsg_hash());
			}
			
			log.info("json being sent "+pOtpReqMsg.toJSONString());
			aatmaRequest.add(pOtpReqMsg);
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

