package com.fonepaisa.portal.aatma.service;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dto.GenerateHostfileDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.exception.PortalException;

@Service
public class DebitBankAcct implements AATMARequestInterface {
	Logger log = Logger.getLogger(DebitBankAcct.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj)
			throws PortalException {
		GenerateHostfileDTO genHost = (GenerateHostfileDTO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.GENERATE_HOST);
		JSONObject genHostJson = new JSONObject();
		genHostJson.put(AATMAConstants.NAME,AATMAConstants.GENERATE_HOST);
		genHostJson.put(AATMAConstants.INSTN_ID,genHost.getInstn_id());
		genHostJson.put(AATMAConstants.USER_ID,genHost.getUser_id());
		genHostJson.put(AATMAConstants.TOKEN,genHost.getToken());
		genHostJson.put(AATMAConstants.MSG_HASH,genHost.getMsg_hash());
		genHostJson.put(AATMAConstants.DEVICE_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		genHostJson.put(AATMAConstants.FROM_DATE,genHost.getFrom_date());
		genHostJson.put(AATMAConstants.TO_DATE,genHost.getTo_date());
		genHostJson.put(AATMAConstants.INCL_URN_LIST,genHost.getIncl_urn_list());
		genHostJson.put(AATMAConstants.EXCL_URN_LIST,genHost.getExcl_urn_list());
		genHostJson.put(AATMAConstants.EVENT_ID,genHost.getEvent_id());
		genHostJson.put(AATMAConstants.BANK_ACCT_ID,genHost.getBank_acct_id());
		aatmaRequest.add(genHostJson);
		return aatmaRequest;
	}

	@Override
	public String prepareHashMessage(PortalSession portalSession,
			Object inputObj, JSONArray msgArray) {
		return Constants.DEFAULT_OPERATIONS_ID+Constants.HASH_DELIMITER;
	}

	@Override
	public boolean isHashImplemented(PortalSession portalSession,
			Object msgObject) {
		return true;
	}

	@SuppressWarnings("unchecked")
	@Override
	public JSONArray setHashToMessage(PortalSession portalSession,
			String signData, JSONArray msgArray) {
		
		JSONArray aatmaRequest= msgArray;
		JSONObject jsonObject = (JSONObject) aatmaRequest.get(AATMAConstants.MSG_INDEX);
		if (jsonObject != null){
			jsonObject.put(AATMAConstants.MSG_HASH, signData);
		}
		return msgArray;
	}

	@Override
	public String getType() {
		return AATMAConstants.GENERATE_HOST;
	}

}
