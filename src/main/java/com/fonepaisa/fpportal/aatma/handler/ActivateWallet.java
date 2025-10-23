package com.fonepaisa.fpportal.aatma.handler;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.WalletActivateDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class ActivateWallet implements AATMARequestHandlerInterface {

	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		WalletActivateDTO walletActDTO = (WalletActivateDTO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.PROCESS_MERCHANT_WALLET);
		JSONObject activateWalletMessage = new JSONObject();
		activateWalletMessage.put(AATMAConstants.NAME,AATMAConstants.PROCESS_MERCHANT_WALLET);
		activateWalletMessage.put(AATMAConstants.EVENT,AATMAConstants.ACTIVATE);
		activateWalletMessage.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		activateWalletMessage.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		activateWalletMessage.put(AATMAConstants.INSTN_ID,walletActDTO.getInstnId());
		activateWalletMessage.put(AATMAConstants.USER_ID,walletActDTO.getUserId());
		activateWalletMessage.put(AATMAConstants.TOKEN,walletActDTO.getToken());
		activateWalletMessage.put(AATMAConstants.MERCHANT_ID,walletActDTO.getMerchId());
		activateWalletMessage.put(AATMAConstants.FMT_USER_ID,walletActDTO.getFmtUserId());
		activateWalletMessage.put(AATMAConstants.DEVICE_ID,AATMAConstants.PORTAL_DEVICE_TYPE);
		aatmaRequest.add(activateWalletMessage);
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
