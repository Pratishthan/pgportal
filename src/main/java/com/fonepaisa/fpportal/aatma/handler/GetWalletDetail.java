package com.fonepaisa.fpportal.aatma.handler;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.aatma.vo.GetWalletDetailVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class GetWalletDetail implements AATMARequestHandlerInterface {

	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		GetWalletDetailVO getWalletDetailVo = (GetWalletDetailVO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.GET_WALLET_DETAIL);
		JSONObject getWalletDetailMessage = new JSONObject();
		getWalletDetailMessage.put(AATMAConstants.NAME,AATMAConstants.GET_WALLET_DETAIL);
		getWalletDetailMessage.put(AATMAConstants.INSTN_ID,getWalletDetailVo.getInstn_id());
		getWalletDetailMessage.put(AATMAConstants.FMT_USER_ID,getWalletDetailVo.getFmt_user_id());
		getWalletDetailMessage.put(AATMAConstants.WALLET_FMT_ID,getWalletDetailVo.getWallet_fmt_id());
		getWalletDetailMessage.put(AATMAConstants.HOLD_ID,getWalletDetailVo.getHold_id());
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
