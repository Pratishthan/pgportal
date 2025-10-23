package com.fonepaisa.fpportal.aatma.handler;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.aatma.vo.GetTranInqVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class GetTranInq implements AATMARequestHandlerInterface {

	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		GetTranInqVO getTranInqVo = (GetTranInqVO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.GET_TRAN_INQ);
		JSONObject getWalletDetailMessage = new JSONObject();
		getWalletDetailMessage.put(AATMAConstants.NAME,AATMAConstants.GET_TRAN_INQ);
		getWalletDetailMessage.put(AATMAConstants.INSTN_ID,getTranInqVo.getInstn_id());
		getWalletDetailMessage.put(AATMAConstants.FMT_USER_ID,getTranInqVo.getFmt_user_id());
		getWalletDetailMessage.put(AATMAConstants.ACCT_FMT_ID,getTranInqVo.getAcct_fmt_id());
		getWalletDetailMessage.put(AATMAConstants.ACCT_TYPE,getTranInqVo.getAcct_type());
		getWalletDetailMessage.put(AATMAConstants.START_NUM,getTranInqVo.getStart_num());
		getWalletDetailMessage.put(AATMAConstants.END_NUM,getTranInqVo.getEnd_num());
		getWalletDetailMessage.put(AATMAConstants.FROM_DATE,getTranInqVo.getStart_date());
		getWalletDetailMessage.put(AATMAConstants.TO_DATE,getTranInqVo.getEnd_date());
		getWalletDetailMessage.put(AATMAConstants.TRAN_DATE,getTranInqVo.getTran_date());
		getWalletDetailMessage.put(AATMAConstants.TRAN_ID,getTranInqVo.getTran_id());
		getWalletDetailMessage.put(AATMAConstants.PART_TRAN_ID,getTranInqVo.getPart_tran_id());
		aatmaRequest.add(getWalletDetailMessage);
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
