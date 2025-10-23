package com.fonepaisa.portal.aatma.service;


import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.aatma.vo.GetWalletDetailVO;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.exception.PortalException;

@Service
public class GetWalletDetails implements AATMARequestInterface {
	Logger log = Logger.getLogger(GetWalletDetails.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj)
			throws PortalException {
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
		return AATMAConstants.GET_WALLET_DETAIL;
	}

}
