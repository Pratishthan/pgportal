package com.fonepaisa.portal.aatma.service;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.process.EditUserForMerch;
import com.fonepaisa.portal.exception.PortalException;

@Service
public class ProcessUserEdit implements AATMARequestInterface {
	Logger log = Logger.getLogger(ProcessUserEdit.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj)
			throws PortalException {
		EditUserForMerch reqObj = (EditUserForMerch)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.PROCESS_USER_PROFILE);
		JSONObject jsonReqObj = new JSONObject();
		jsonReqObj.put(AATMAConstants.NAME,AATMAConstants.PROCESS_USER_PROFILE);
		jsonReqObj.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		jsonReqObj.put(AATMAConstants.DEVICE_APP_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		jsonReqObj.put(AATMAConstants.TXN_TYPE,AATMAConstants.PROCESS_USER_PROFILE_SET_TXN_TYPE);

		/*Date date = new Date();
		String date_str = CommonUtil.getFormattedDate(date,AATMAConstants.C_DATE_FORMAT);
		String time_str = CommonUtil.getFormattedDate(date,AATMAConstants.C_TIME_FORMAT);
		jsonReqObj.put(AATMAConstants.DATE,date_str);
		jsonReqObj.put(AATMAConstants.TIME,time_str);
		Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);
		jsonReqObj.put(AATMAConstants.STAN,stan.toString());
		jsonReqObj.put(AATMAConstants.RRN,CommonUtil.getRRN(date_str,time_str,stan.toString()));*/
		jsonReqObj.put(AATMAConstants.TOKEN,reqObj.getToken());
		
		jsonReqObj.put(AATMAConstants.INSTN_ID,reqObj.getInstn_id());
		jsonReqObj.put(AATMAConstants.FMT_USER_ID,reqObj.getFmt_user_id());
		jsonReqObj.put(AATMAConstants.USER_ID,reqObj.getUser_id());
		
		jsonReqObj.put(AATMAConstants.CHANGE_INSTN_ID,reqObj.getMerchantId_TBE());
		jsonReqObj.put(AATMAConstants.CHANGE_FMT_USER_ID,reqObj.getUser_id_TBE());
		
		jsonReqObj.put(AATMAConstants.MOBILE_NO,reqObj.getMobileNo_TBE());
		//jsonReqObj.put(AATMAConstants.LOGIN_PASSWORD,reqObj.getPassword_TBE());

		jsonReqObj.put(AATMAConstants.EMAIL_ID,reqObj.getEmail_TBE());
		//jsonReqObj.put(AATMAConstants.ADD_WALLET,reqObj.getAddWallet_TBE());
		//jsonReqObj.put(AATMAConstants.ROLES,reqObj.getRole_TBE());
		jsonReqObj.put(AATMAConstants.FIRST_NAME,reqObj.getName_TBE());
		//jsonReqObj.put(AATMAConstants.USER_LOGIN_TYPE,reqObj.getUser_login_type());
		
		if(CommonUtil.isSet(reqObj.getMsg_hash())){
			jsonReqObj.put(AATMAConstants.MSG_HASH,reqObj.getMsg_hash());
		}
		if(CommonUtil.isSet(reqObj.getLast_name_TBE())){
			jsonReqObj.put(AATMAConstants.LAST_NAME,reqObj.getLast_name_TBE());
		}
		if(CommonUtil.isSet(reqObj.getNick_name_TBE())){
			jsonReqObj.put(AATMAConstants.NICK_NAME,reqObj.getNick_name_TBE());
		}
		if(CommonUtil.isSet(reqObj.getUser_category())){
			jsonReqObj.put(AATMAConstants.USER_CATEGORY,reqObj.getUser_category());
		}
		if(CommonUtil.isSet(reqObj.getPin_code_TBE())){
			jsonReqObj.put(AATMAConstants.PIN_CODE,reqObj.getPin_code_TBE());
		}
		if(CommonUtil.isSet(reqObj.getUser_category_desc())){
			jsonReqObj.put(AATMAConstants.USER_CATEGORY_DESC,reqObj.getUser_category_desc());
		}
		if(CommonUtil.isSet(reqObj.getWallet_cshout_allowed_flg())){
			jsonReqObj.put(AATMAConstants.WALLET_CSHOUT_ALLOWED_FLG,reqObj.getWallet_cshout_allowed_flg());
		}
		if(CommonUtil.isSet(reqObj.getAadhaar_no())){
			jsonReqObj.put(AATMAConstants.AADHAAR_NO,reqObj.getAadhaar_no());
		}
		if(CommonUtil.isSet(reqObj.getDistrict_name_TBE())){
			jsonReqObj.put(AATMAConstants.USER_DISTRICT,reqObj.getDistrict_name_TBE());
		}
		if(CommonUtil.isSet(reqObj.getBlock_name_TBE())){
			jsonReqObj.put(AATMAConstants.BLOCK_NAME,reqObj.getBlock_name_TBE());
		}
		if(CommonUtil.isSet(reqObj.getUser_address1_TBE())){
			jsonReqObj.put(AATMAConstants.USER_ADDRESS1,reqObj.getUser_address1_TBE());
		}
		if(CommonUtil.isSet(reqObj.getUser_address2_TBE())){
			jsonReqObj.put(AATMAConstants.USER_ADDRESS2,reqObj.getUser_address2_TBE());
		}
		if(CommonUtil.isSet(reqObj.getUser_city_TBE())){
			jsonReqObj.put(AATMAConstants.USER_CITY,reqObj.getUser_city_TBE());
		}
		if(CommonUtil.isSet(reqObj.getUser_state_TBE())){
			jsonReqObj.put(AATMAConstants.USER_STATE,reqObj.getUser_state_TBE());
		}
		if(CommonUtil.isSet(reqObj.getUser_country_TBE())){
			jsonReqObj.put(AATMAConstants.USER_COUNTRY,reqObj.getUser_country_TBE());
		}
		if(CommonUtil.isSet(reqObj.getCashout_account_no_TBE())){
			jsonReqObj.put(AATMAConstants.CASHOUT_ACCOUNT_NO,reqObj.getCashout_account_no_TBE());
		}
		if(CommonUtil.isSet(reqObj.getCashout_bank_ifsc_code_TBE())){
			jsonReqObj.put(AATMAConstants.CASHOUT_BANK_IFSC_CODE,reqObj.getCashout_bank_ifsc_code_TBE());
		}
		if(CommonUtil.isSet(reqObj.getCashout_acct_name_TBE())){
			jsonReqObj.put(AATMAConstants.CASHOUT_ACCT_NAME,reqObj.getCashout_acct_name_TBE());
		}
		if(CommonUtil.isSet(reqObj.getInitialise_wallet_bal()) && 
				reqObj.getInitialise_wallet_bal().equals(Constants.YES)){
			jsonReqObj.put(AATMAConstants.INITIALISE_WALLET_BAL,reqObj.getInitialise_wallet_bal());
			jsonReqObj.put(AATMAConstants.INIT_WALLET_AMT,reqObj.getInit_wallet_amt());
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
		return AATMAConstants.PROCESS_USER_PROFILE_EDIT;
	}

}
