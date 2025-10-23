package com.fonepaisa.portal.impl.batch;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.EntityAccessUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.common.EntityMappingData;
import com.fonepaisa.portal.dto.process.BulkEntityMappingDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class BulkEntityMappingImpl extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	private static Logger log = Logger.getLogger(BulkEntityMappingImpl.class);

	@Override
	public String getType() {
		return BatchConstants.BULK_ENTITY_MAPPING;
	}
	@Override
	public String getHash(PortalSession portalSession, BatchProcessDTO BatchProcessDTO) throws PortalException {
		return null;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		BulkEntityMappingDTO request=(BulkEntityMappingDTO)ioMsg;
		if (CommonUtil.isSet(request.getRequest_id())==false){
			Calendar cal = Calendar.getInstance();
			request.setRequest_id(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
		}
		CommonUtil.commonValidation(portalSession, request);
		if(!CommonUtil.isSet(request.getModule())) {
			throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		}
	}

	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request, PortalSession portalSession,
			BatchProcessDTO ioMsg, JSONArray requestsArray) throws PortalException {
		log.debug("fetch result set");
		BulkEntityMappingDTO reqMsg = (BulkEntityMappingDTO) ioMsg;
		log.debug("fetch result set add request");
		@SuppressWarnings("unchecked")
		ArrayList<EntityMappingData> requests = (ArrayList<EntityMappingData>) CommonUtil
				.generateArrayListFromJsonArray(requestsArray, EntityMappingData.class, portalSession);
		HashMap<String, Integer> hashmap = new HashMap<>();
		for (int i = 0; i < requests.size(); i++) {
			if (hashmap.containsKey(getHashKey(requests.get(i)))) {
				requests.get(i).setResp_code(PortalException.DUPLICATE_DATA_EXISTS);
				requests.get(hashmap.get(getHashKey(requests.get(i))))
						.setResp_code(PortalException.DUPLICATE_DATA_EXISTS);
			} else {
				hashmap.put(getHashKey(requests.get(i)), i);
			}
		}
		reqMsg.setRequests(requests);
		return;
	}
	
	public static String getHashKey(EntityMappingData rec) {
		StringBuffer str = new StringBuffer();
		CommonUtil.addValueToStringBufferWithDelim(str, rec.getFrom_entity_id()		, Constants.HASH_DELIMITER);
		CommonUtil.addValueToStringBufferWithDelim(str, rec.getFrom_instn_id() 		, Constants.HASH_DELIMITER);
		CommonUtil.addValueToStringBufferWithDelim(str, rec.getFrom_entity_fmt_id()	, Constants.HASH_DELIMITER);
		CommonUtil.addValueToStringBufferWithDelim(str, rec.getTo_entity_id()		, Constants.HASH_DELIMITER);
		CommonUtil.addValueToStringBufferWithDelim(str, rec.getTo_instn_id() 		, Constants.HASH_DELIMITER);
		CommonUtil.addValueToStringBufferWithDelim(str, rec.getTo_entity_fmt_id()	, Constants.HASH_DELIMITER);
		return str.toString();
	}


	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg){
		BulkEntityMappingDTO reqMsg=(BulkEntityMappingDTO)ioMsg;
		return reqMsg.getRequests();
	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		EntityMappingData rec = (EntityMappingData) ioMsg;
		BulkEntityMappingDTO request=(BulkEntityMappingDTO) portalSession.getMesgData();
		if(CommonUtil.isSet(rec.getResp_code())){
			throw new PortalException(rec.getResp_code());
		}

		
		try {
			EntityAccessUtil.validateEntityAddReq(portalSession, request, rec, request.getModule());
		}catch(PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw e;
		}
		return;
	}

	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.debug("pre add request");
		return;
	}

	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.debug("post add request");
		return;
	}
	@Override
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		EntityMappingData rec= (EntityMappingData) ioMsg;
		BulkEntityMappingDTO request=(BulkEntityMappingDTO) portalSession.getMesgData();
		EntityAccessUtil.createEntity(portalSession, request, rec, request.getModule());
		return;
	}

	@Override
	public void validateRequestForModify(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
			BulkEntityMappingDTO request=(BulkEntityMappingDTO)ioMsg;
			if (CommonUtil.isSet(request.getRequest_id())==false){
				Calendar cal = Calendar.getInstance();
				request.setRequest_id(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
			}
			CommonUtil.commonValidation(portalSession, request);
			if(!CommonUtil.isSet(request.getModule())) {
				throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
			}
	}
	@Override
	public void validateRecordForModify(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		EntityMappingData rec = (EntityMappingData) ioMsg;
		if(CommonUtil.isSet(rec.getResp_code())){
			throw new PortalException(rec.getResp_code());
		}
		BulkEntityMappingDTO request=(BulkEntityMappingDTO) portalSession.getMesgData();
		EntityAccessUtil.validateActivateOrDisableEntityAccess(portalSession, request, rec, request.getModule());
	}
	@Override
	public void preModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {

	}
	@Override
	public void modifyRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		EntityMappingData rec = (EntityMappingData) ioMsg;
		BulkEntityMappingDTO request=(BulkEntityMappingDTO) portalSession.getMesgData();
		EntityAccessUtil.activateOrDisableEntityAccess(portalSession, request, rec, request.getModule());
	}

	@Override
	public void postModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {

	}

	@Override
	public void preProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	

	@Override
	public void validateRequestForProcess(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void validateRequestForExecute(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}




	@Override
	public void postProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
	}

	
	@Override
	public void validateRecordForProcess(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void processRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}
	@Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		BatchProcessMetaVO batchProcessMetaVo=new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(BulkEntityMappingDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		batchProcessMetaVo.setResultSetClass(EntityMappingData.class);
		return batchProcessMetaVo;
	}
	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
					throws PortalException {
		return ((BulkEntityMappingDTO)batchIOMsg).getInstn_id();
	}



}
