package com.fonepaisa.fpportal.aatma.handler;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.CalcTdrDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;
/*[ "calc_tdr",{"name": "calc_tdr",
        "ver": 1,
        "msg_ver": "",
        "MTI": "",
        "stan": "",
        "RRN": "",
        "msg_originator": "",
        "instn_id": "",
        "user_id": "",
        "fmt_user_id": "",
        "token": "",
        "device_id": "",
        "hash_input": "",
        "msg_hash": "",
        "from_payment_date": "",
        "to_payment_date": "",
        "from_payout_date": "",
       "to_payout_date": "",
        "incl_already_calc": "",
        "incl_merchant_list": "",
    }
]*/
public class CalcTdrSrcHandler implements AATMARequestHandlerInterface{

	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		CalcTdrDTO request = (CalcTdrDTO)inputObj;
		Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);
		request.setStan(stan.toString());
		org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		request.setRrn(CommonUtil.getRRN(date,time,stan.toString()));
		request.setMti(AATMAConstants.MTI_VAL);
		JSONArray aatmaRequest = new JSONArray();
		aatmaRequest.add(AATMAConstants.CAL_TDR_SRC_REQUEST);
		JSONObject authenticateMessage = new JSONObject();
		authenticateMessage.put(AATMAConstants.NAME,AATMAConstants.CAL_TDR_SRC_REQUEST);
		authenticateMessage.put(AATMAConstants.MTI,request.getMti());
		authenticateMessage.put(AATMAConstants.RRN,request.getRrn());
		authenticateMessage.put(AATMAConstants.STAN,request.getStan());
		authenticateMessage.put(AATMAConstants.INSTN_ID,request.getInstn_id());
		authenticateMessage.put(AATMAConstants.USER_ID,request.getUser_id());
		authenticateMessage.put(AATMAConstants.FMT_USER_ID,request.getFmt_user_id());
		authenticateMessage.put(AATMAConstants.TOKEN,request.getToken());
		authenticateMessage.put(AATMAConstants.DEVICE_ID,AATMAConstants.PORTAL_DEVICE_TYPE);
		authenticateMessage.put(AATMAConstants.INCL_ALREADY_CALC,request.getIncl_already_calc());
		authenticateMessage.put(AATMAConstants.FROM_PAYMENT_DATE,request.getPayout_date()+" 00:00:00");
		authenticateMessage.put(AATMAConstants.TO_PAYMENT_DATE,request.getPayout_date()+" 23:59:59");
		authenticateMessage.put(AATMAConstants.MSG_HASH,request.getMsg_hash());
		authenticateMessage.put(AATMAConstants.HASH_INPUT,request.getHash_input());//incl_merchant_list
		authenticateMessage.put(AATMAConstants.INCL_MERCHANT_LIST,request.getMerchant_list());
		aatmaRequest.add(authenticateMessage);
		return aatmaRequest;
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
	//CalcTdrDTO request = (CalcTdrDTO)ioMessage;

}
