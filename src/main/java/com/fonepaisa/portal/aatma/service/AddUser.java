package com.fonepaisa.portal.aatma.service;

import java.util.Date;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.process.CreateSingleUserForMerchDTO;
import com.fonepaisa.portal.exception.PortalException;

@Service
public class AddUser implements AATMARequestInterface {
	Logger log = Logger.getLogger(AddUser.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj)
			throws PortalException {
		CreateSingleUserForMerchDTO reqObj = (CreateSingleUserForMerchDTO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.ADD_USER);
		JSONObject jsonReqObj = new JSONObject();
		jsonReqObj.put(AATMAConstants.NAME,AATMAConstants.ADD_USER);
		jsonReqObj.put(AATMAConstants.VER,AATMAConstants.MSG_INDEX);
		jsonReqObj.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		jsonReqObj.put(AATMAConstants.DEVICE_APP_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		Date date = new Date();
		String date_str = CommonUtil.getFormattedDate(date,AATMAConstants.C_DATE_FORMAT);
		String time_str = CommonUtil.getFormattedDate(date,AATMAConstants.C_TIME_FORMAT);
		jsonReqObj.put(AATMAConstants.DATE,date_str);
		jsonReqObj.put(AATMAConstants.TIME,time_str);
		Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);
		jsonReqObj.put(AATMAConstants.STAN,stan.toString());
		jsonReqObj.put(AATMAConstants.RRN,CommonUtil.getRRN(date_str,time_str,stan.toString()));
		jsonReqObj.put(AATMAConstants.TOKEN,reqObj.getToken());
		
		jsonReqObj.put(AATMAConstants.LOGIN_INSTN_ID,reqObj.getInstn_id());
		jsonReqObj.put(AATMAConstants.LOGIN_FMT_USER_ID,reqObj.getFmt_user_id());
		jsonReqObj.put(AATMAConstants.LOGIN_USER_ID,reqObj.getUser_id());
		jsonReqObj.put(AATMAConstants.INSTN_ID,reqObj.getMerchantId_TBC());
		jsonReqObj.put(AATMAConstants.FMT_USER_ID,reqObj.getUser_id_TBC());
		jsonReqObj.put(AATMAConstants.MOBILE_NO,reqObj.getMobileNo_TBC());
		jsonReqObj.put(AATMAConstants.LOGIN_PASSWORD,reqObj.getPassword_TBC());
		jsonReqObj.put(AATMAConstants.EMAIL_ID,reqObj.getEmail_TBC());
		jsonReqObj.put(AATMAConstants.ROLES,reqObj.getRole_TBC());
		if(CommonUtil.isSet(reqObj.getUdf_role_TBC())){
			jsonReqObj.put(AATMAConstants.UDF_ROLE,reqObj.getUdf_role_TBC());
		}else {
			jsonReqObj.put(AATMAConstants.UDF_ROLE,reqObj.getRole_TBC());
		}
		jsonReqObj.put(AATMAConstants.FIRST_NAME,reqObj.getName_TBC());
		jsonReqObj.put(AATMAConstants.USER_LOGIN_TYPE,reqObj.getUser_login_type());
		if(CommonUtil.isSet(reqObj.getAddWallet_TBC())){
			jsonReqObj.put(AATMAConstants.ADD_WALLET,reqObj.getAddWallet_TBC());
			if(CommonUtil.isSet(reqObj.getWallet_fmt_id_TBC())) {
			jsonReqObj.put(AATMAConstants.WALLET_FMT_ID, reqObj.getWallet_fmt_id_TBC());
			}
			jsonReqObj.put(AATMAConstants.INIT_WALLET_AMT,reqObj.getInit_wallet_amt());
		}
		if(reqObj.getMsg_hash()!= null && !reqObj.getMsg_hash().trim().isEmpty()){
			jsonReqObj.put(AATMAConstants.MSG_HASH,reqObj.getMsg_hash());
		}
		if(reqObj.getUser_category()!= null && !reqObj.getUser_category().trim().isEmpty()){
			jsonReqObj.put(AATMAConstants.USER_CATEGORY,reqObj.getUser_category());
		}
		if(reqObj.getUser_category_desc()!= null && !reqObj.getUser_category_desc().trim().isEmpty()){
			jsonReqObj.put(AATMAConstants.USER_CATEGORY_DESC,reqObj.getUser_category_desc());
		}
		if(reqObj.getWallet_cshout_allowed_flg()!= null && !reqObj.getWallet_cshout_allowed_flg().trim().isEmpty()){
			jsonReqObj.put(AATMAConstants.WALLET_CSHOUT_ALLOWED_FLG,reqObj.getWallet_cshout_allowed_flg());
		}
		if(reqObj.getAadhaar_no()!= null && !reqObj.getAadhaar_no().trim().isEmpty()){
			jsonReqObj.put(AATMAConstants.AADHAAR_NO,reqObj.getAadhaar_no());
		}
		if(CommonUtil.isSet(reqObj.getDistrict_name_TBC())){
			jsonReqObj.put(AATMAConstants.USER_DISTRICT,reqObj.getDistrict_name_TBC());
		}
		if(CommonUtil.isSet(reqObj.getBlock_name_TBC())){
			jsonReqObj.put(AATMAConstants.BLOCK_NAME,reqObj.getBlock_name_TBC());
		}
		if(CommonUtil.isSet(reqObj.getUser_address1_TBC())){
			jsonReqObj.put(AATMAConstants.USER_ADDRESS1,reqObj.getUser_address1_TBC());
		}
		if(CommonUtil.isSet(reqObj.getUser_address2_TBC())){
			jsonReqObj.put(AATMAConstants.USER_ADDRESS2,reqObj.getUser_address2_TBC());
		}
		if(CommonUtil.isSet(reqObj.getUser_city_TBC())){
			jsonReqObj.put(AATMAConstants.USER_CITY,reqObj.getUser_city_TBC());
		}
		if(CommonUtil.isSet(reqObj.getUser_state_TBC())){
			jsonReqObj.put(AATMAConstants.USER_STATE,reqObj.getUser_state_TBC());
		}
		if(CommonUtil.isSet(reqObj.getUser_country_TBC())){
			jsonReqObj.put(AATMAConstants.USER_COUNTRY,reqObj.getUser_country_TBC());
		}
		if(CommonUtil.isSet(reqObj.getCashout_account_no_TBC())){
			jsonReqObj.put(AATMAConstants.CASHOUT_ACCOUNT_NO,reqObj.getCashout_account_no_TBC());
		}
		if(CommonUtil.isSet(reqObj.getCashout_bank_ifsc_code_TBC())){
			jsonReqObj.put(AATMAConstants.CASHOUT_BANK_IFSC_CODE,reqObj.getCashout_bank_ifsc_code_TBC());
		}
		if(CommonUtil.isSet(reqObj.getCashout_acct_name_TBC())){
			jsonReqObj.put(AATMAConstants.CASHOUT_ACCT_NAME,reqObj.getCashout_acct_name_TBC());
		}
		if(CommonUtil.isSet(reqObj.getBatch_id())){
			jsonReqObj.put(AATMAConstants.BATCH_ID,reqObj.getBatch_id());
		}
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
		return AATMAConstants.ADD_USER;
	}

}
