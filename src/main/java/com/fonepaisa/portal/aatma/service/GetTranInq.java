package com.fonepaisa.portal.aatma.service;


import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.aatma.vo.GetTranInqVO;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.exception.PortalException;

@Service
public class GetTranInq implements AATMARequestInterface {
	Logger log = Logger.getLogger(GetTranInq.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj)
			throws PortalException {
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
		return AATMAConstants.GET_TRAN_INQ;
	}

}
