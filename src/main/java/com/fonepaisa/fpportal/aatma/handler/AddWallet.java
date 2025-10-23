package com.fonepaisa.fpportal.aatma.handler;

import java.util.Date;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestHandlerInterface;
import com.fonepaisa.fpportal.dto.AddWalletDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.exception.PortalException;

public class AddWallet  implements AATMARequestHandlerInterface {
	Logger log = Logger.getLogger(AddWallet.class);
		@SuppressWarnings("unchecked")
		@Override
		public JSONArray prepareMessage(Object inputObj) throws PortalException {
			AddWalletDTO awd = (AddWalletDTO)inputObj;
			JSONArray aatmaRequest= new JSONArray();
			aatmaRequest.add(AATMAConstants.ADD_WALLET);
			JSONObject awdReqMsg = new JSONObject();
			awdReqMsg.put(AATMAConstants.NAME,AATMAConstants.ADD_WALLET);
			awdReqMsg.put(AATMAConstants.VER,AATMAConstants.MSG_INDEX);
			awdReqMsg.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
			if(awd.getDevice_type() == null || awd.getDevice_type().trim().isEmpty()){
				awdReqMsg.put(AATMAConstants.ORIGINATING_DEVICE_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
			}else{
				awdReqMsg.put(AATMAConstants.ORIGINATING_DEVICE_TYPE, awd.getDevice_type());
			}
			if(awd.getDevice_id() == null || awd.getDevice_id().trim().isEmpty()){
				awdReqMsg.put(AATMAConstants.ORIGINATING_DEVICE_ID,AATMAConstants.PORTAL_DEVICE_TYPE);
			}else{
				awdReqMsg.put(AATMAConstants.ORIGINATING_DEVICE_ID, awd.getDevice_id());
			}

			awdReqMsg.put(AATMAConstants.TOKEN,awd.getToken());
			
			awdReqMsg.put(AATMAConstants.LOGIN_INSTN_ID,awd.getInstn_id());
			awdReqMsg.put(AATMAConstants.LOGIN_FMT_USER_ID,awd.getFmt_user_id());
			awdReqMsg.put(AATMAConstants.LOGIN_USER_ID,awd.getUser_id());
			
			awdReqMsg.put(AATMAConstants.WALLET_FMT_ID,awd.getWallet_fmt_id());
			if(awd.getWallet_inst_id()==null || awd.getWallet_inst_id().trim().isEmpty()){
				awdReqMsg.put(AATMAConstants.INSTN_ID,awd.getInstn_id());
			}else{
				awdReqMsg.put(AATMAConstants.INSTN_ID,awd.getWallet_inst_id());
			}
			if(awd.getMsg_hash()!= null){
				awdReqMsg.put(AATMAConstants.MSG_HASH,awd.getMsg_hash());
			}
			log.info("json being sent "+awdReqMsg.toJSONString());
			aatmaRequest.add(awdReqMsg);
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

