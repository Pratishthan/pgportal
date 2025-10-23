package com.fonepaisa.portal.aatma.service;

import java.util.Date;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.dto.process.ProcessOtpDTO;
import com.fonepaisa.portal.exception.PortalException;

@Service
public class ProcessOTP implements AATMARequestInterface {
	Logger log = Logger.getLogger(ProcessOTP.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj)
			throws PortalException {
		ProcessOtpDTO reqObj = (ProcessOtpDTO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.PROCESS_OTP);
		JSONObject pOtpReqMsg = new JSONObject();
		pOtpReqMsg.put(AATMAConstants.NAME,AATMAConstants.PROCESS_OTP);
		pOtpReqMsg.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		pOtpReqMsg.put(AATMAConstants.VER,AATMAConstants.MSG_INDEX);
		pOtpReqMsg.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		pOtpReqMsg.put(AATMAConstants.DEVICE_APP_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		if(CommonUtil.isSet(reqObj.getDevice_id())){
			pOtpReqMsg.put(AATMAConstants.DEVICE_APP_TYPE, reqObj.getDevice_id());
		}else{
			pOtpReqMsg.put(AATMAConstants.DEVICE_APP_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		}

		Date date = new Date();
		String date_str = CommonUtil.getFormattedDate(date,AATMAConstants.C_DATE_FORMAT);
		String time_str = CommonUtil.getFormattedDate(date,AATMAConstants.C_TIME_FORMAT);
		pOtpReqMsg.put(AATMAConstants.DATE,date_str);
		pOtpReqMsg.put(AATMAConstants.TIME,time_str);
		Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);
		pOtpReqMsg.put(AATMAConstants.STAN,stan.toString());
		pOtpReqMsg.put(AATMAConstants.RRN,CommonUtil.getRRN(date_str,time_str,stan.toString()));
		pOtpReqMsg.put(AATMAConstants.TOKEN,reqObj.getToken());
		pOtpReqMsg.put(AATMAConstants.INSTN_ID,reqObj.getInstn_id());
		pOtpReqMsg.put(AATMAConstants.USER_ID,reqObj.getUser_id());
		pOtpReqMsg.put(AATMAConstants.FMT_USER_ID,reqObj.getFmt_user_id());
		pOtpReqMsg.put(AATMAConstants.TXN_TYPE,reqObj.getTxn_type());
		pOtpReqMsg.put(AATMAConstants.OTP,reqObj.getOtp());
		pOtpReqMsg.put(AATMAConstants.HOTP_KEY,reqObj.getHotp_key());

		if(reqObj.getRequest_type().equals(Constants.CASHOUT_OTP_REQ_TYPE)) {
			pOtpReqMsg.put(AATMAConstants.ENTITY_TYPE,Constants.CASHOUT_OTP_ENTITY_TYPE);
			pOtpReqMsg.put(AATMAConstants.TEMPLATE_ID,Constants.CASHOUT_OTP_TEMPLATE_ID);
			Merchant_Master_Table memt = MerchantUtil.fetchMerchant(portalSession, reqObj.getInstn_id());
			if(memt.getBusiness_contact_mobile2()!=null && !memt.getBusiness_contact_mobile2().trim().isEmpty()){
				pOtpReqMsg.put(AATMAConstants.FIELD_1,memt.getBusiness_contact_mobile2());
			}else if(memt.getBusiness_contact_mobile()!=null && !memt.getBusiness_contact_mobile().trim().isEmpty()){
				pOtpReqMsg.put(AATMAConstants.FIELD_1,memt.getBusiness_contact_mobile());
			}else {
				throw new PortalException(PortalException.NOT_SETUP);
			}
			pOtpReqMsg.put(AATMAConstants.FIELD_2,reqObj.getRequest_type());
			pOtpReqMsg.put(AATMAConstants.FIELD_3,reqObj.getUser_id());
			try{
				PRT prt = PaymentRequestUtil.getBatchPaymentRequestForInstn(portalSession, AATMAConstants.CASH_OUT,
						reqObj.getInstn_id(), reqObj.getBatch_id());
				if(prt==null) {
					throw new PortalException(PortalException.NOT_SETUP);
				}
				if(prt.getStatus().equals(Constants.INITIATED)) {
					pOtpReqMsg.put(AATMAConstants.VALIDATION_CTX,reqObj.getBatch_id());
				}else {
					throw new PortalException(PortalException.NOT_SETUP);	
				}
			}catch(PortalException e) {
				throw new PortalException(PortalException.INVALID_BATCH_ID);
			}
		}else {
			pOtpReqMsg.put(AATMAConstants.ENTITY_TYPE,reqObj.getEntity_type());
			pOtpReqMsg.put(AATMAConstants.FIELD_1,reqObj.getField_1());
			pOtpReqMsg.put(AATMAConstants.FIELD_2,reqObj.getField_2());
			pOtpReqMsg.put(AATMAConstants.FIELD_3,reqObj.getField_3());
			pOtpReqMsg.put(AATMAConstants.FIELD_4,reqObj.getField_4());
			pOtpReqMsg.put(AATMAConstants.FIELD_5,reqObj.getField_5());
			pOtpReqMsg.put(AATMAConstants.TEMPLATE_ID,reqObj.getTemplate_id());
			pOtpReqMsg.put(AATMAConstants.ADDNL_NOTIF_DATA,reqObj.getAddnl_notif_data());
			pOtpReqMsg.put(AATMAConstants.VALIDATION_CTX,"");
		}
	/*	if(CommonUtil.isSet(reqObj.getNotif_fmt_user_id())){
			pOtpReqMsg.put(AATMAConstants.NOTIF_FMT_USER_ID,reqObj.getNotif_fmt_user_id());
		}
		if(CommonUtil.isSet(reqObj.getNotif_instn_id())){
			pOtpReqMsg.put(AATMAConstants.NOTIF_INSTN_ID,reqObj.getNotif_instn_id());
		}
	*/		
		
		
		log.info("json being sent "+pOtpReqMsg.toJSONString());
		aatmaRequest.add(pOtpReqMsg);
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
		return AATMAConstants.PROCESS_OTP;
	}

}
