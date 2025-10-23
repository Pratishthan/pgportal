package com.fonepaisa.portal.aatma.service;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.aatma.vo.BatchProcessPaymentsVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.exception.PortalException;
@Service
public class BatchProcessPayments implements AATMARequestInterface{
	Logger log = Logger.getLogger( BatchProcessPayments.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj)
			throws PortalException {
		BatchProcessPaymentsVO batchProcessPaymentsVO=(BatchProcessPaymentsVO) inputObj;
		ObjectMapper mapper = new ObjectMapper();
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		JSONArray aatmaRequest = new JSONArray();
		aatmaRequest.add(AATMAConstants.BATCH_PROCESS_PAYMENTS);
		String msgStr;
		try {
			msgStr = mapper.writeValueAsString(batchProcessPaymentsVO);
			JSONObject msg= (JSONObject) new JSONParser().parse(msgStr);
			aatmaRequest.add(msg);
			return aatmaRequest;	
		} catch (JsonProcessingException e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.UNABLE_TO_REQUEST_AATMA_SERVER);
		} catch (ParseException e) {
			throw new PortalException(PortalException.UNABLE_TO_REQUEST_AATMA_SERVER);
		}
	}

	@Override
	public String prepareHashMessage(PortalSession portalSession,
			Object inputObj, JSONArray msgArray) {
		BatchProcessPaymentsVO batchProcessPaymentsVO=(BatchProcessPaymentsVO) inputObj;
		return batchProcessPaymentsVO.getInstn_id()+Constants.HASHDELIMITER+batchProcessPaymentsVO.getBatch_id();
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
		return AATMAConstants.BATCH_PROCESS_PAYMENTS;
	}

}
