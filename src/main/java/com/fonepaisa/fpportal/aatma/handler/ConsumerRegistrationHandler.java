package com.fonepaisa.fpportal.aatma.handler;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestHandlerInterface;
import com.fonepaisa.fpportal.dto.ConsumerRegDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.exception.PortalException;
public class ConsumerRegistrationHandler  implements AATMARequestHandlerInterface {
	Logger log = Logger.getLogger(ConsumerRegistrationHandler.class);
		@SuppressWarnings("unchecked")
		@Override
		public JSONArray prepareMessage(Object inputObj) throws PortalException {
			ConsumerRegDTO CGR = (ConsumerRegDTO)inputObj;
			JSONArray aatmaRequest= new JSONArray();
			aatmaRequest.add(AATMAConstants.CONSUMER_REG);
			JSONObject CGRReqMsg = new JSONObject();
			CGRReqMsg.put(AATMAConstants.NAME,AATMAConstants.CONSUMER_REG);
			CGRReqMsg.put(AATMAConstants.MSG_VER,CGR.getVer());
			CGRReqMsg.put(AATMAConstants.VER,AATMAConstants.MSG_INDEX);
			CGRReqMsg.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
			CGRReqMsg.put(AATMAConstants.DEVICE_APP_TYPE,"b");

	        /*@SuppressWarnings("static-access")
			org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
			String date = (String) DateTime.get((String) Constant.DATE);
			String time = (String) DateTime.get((String) Constant.TIME);*/
			CGRReqMsg.put(AATMAConstants.DATE,CGR.getDate());
			CGRReqMsg.put(AATMAConstants.TIME,CGR.getTime());
			Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);
			CGRReqMsg.put(AATMAConstants.STAN,stan.toString());
			CGRReqMsg.put(AATMAConstants.RRN,CommonUtil.getRRN(CGR.getDate(),CGR.getTime(),stan.toString()));
			
			CGRReqMsg.put(AATMAConstants.INSTN_ID,CGR.getInstn_id());
			CGRReqMsg.put(AATMAConstants.FMT_USER_ID,CGR.getFmt_user_id_TBC());
			CGRReqMsg.put(AATMAConstants.WALLET_FMT_ID,CGR.getWallet_fmt_id_TBC());
			CGRReqMsg.put(AATMAConstants.SEC_ANSWER,"Where were you born?");
			CGRReqMsg.put(AATMAConstants.SEC_QUEST,"PORTAL");
			CGRReqMsg.put(AATMAConstants.MOBILE_NO,CGR.getMobile_no_TBC());
			CGRReqMsg.put(AATMAConstants.LOGIN_PASSWORD,CGR.getPassword_TBC());
			CGRReqMsg.put(AATMAConstants.EMAIL,CGR.getEmail_TBC());
			log.info("json being sent "+CGRReqMsg.toJSONString());
			aatmaRequest.add(CGRReqMsg);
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

