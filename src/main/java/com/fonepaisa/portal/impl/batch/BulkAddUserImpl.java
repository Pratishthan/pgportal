package com.fonepaisa.portal.impl.batch;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.BulkAddUserDTO;
import com.fonepaisa.portal.dto.process.AddUserVO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class BulkAddUserImpl extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger log = Logger.getLogger(BulkAddUserImpl.class);

	@Override
	public String getType() {
		return BatchConstants.BULK_ADD_USER;
	}
	@Override
	public String getHash(PortalSession portalSession, BatchProcessDTO BatchProcessDTO) throws PortalException {
		return null;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		BulkAddUserDTO request=(BulkAddUserDTO)ioMsg;
		if (CommonUtil.isSet(request.getRequest_id())==false){
			Calendar cal = Calendar.getInstance();
			request.setRequest_id(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
		}
		CommonUtil.commonValidation(portalSession, request);
	}

	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg,JSONArray requestsArray)
					throws PortalException {
		log.debug("fetch result set");
		BulkAddUserDTO reqMsg=(BulkAddUserDTO)ioMsg;
		log.debug("fetch result set add request");
		@SuppressWarnings("unchecked")
		ArrayList<AddUserVO> requests = (ArrayList<AddUserVO>) CommonUtil.generateArrayListFromJsonArray(requestsArray,
				AddUserVO.class, portalSession);
		HashMap<String, Integer> hashmap = new HashMap<>();
		for(int i=0;i<requests.size();i++){
			if(hashmap.containsKey(generateKeyString(portalSession, requests.get(i)))){
				requests.get(i).setResp_code(PortalException.DUPLICATE_USER_ID);
				requests.get(hashmap.get(generateKeyString(portalSession, requests.get(i)))).setResp_code(PortalException.DUPLICATE_USER_ID);
			}else{
				hashmap.put(generateKeyString(portalSession, requests.get(i)), i);
			}	
		}
		reqMsg.setRequests(requests);
		return;
	}

	public static String generateKeyString(PortalSession portalSession, AddUserVO addUserData) {
		StringBuffer str = new StringBuffer();
		CommonUtil.addValueToStringBufferWithDelim(str, addUserData.getId(), Constants.HASH_DELIMITER);
		CommonUtil.addValueToStringBufferWithDelim(str, addUserData.getMerchant_id(), Constants.HASH_DELIMITER);
		return str.toString();
	}


	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg){
		BulkAddUserDTO reqMsg=(BulkAddUserDTO)ioMsg;
		return reqMsg.getRequests();
	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		AddUserVO rec = (AddUserVO) ioMsg;
		if (CommonUtil.isSet(rec.getResp_code())) {
			throw new PortalException(rec.getResp_code());
		}
		BulkAddUserDTO request = (BulkAddUserDTO) portalSession.getMesgData();
		UserUtil.validateAddUserData(portalSession, rec, request);
		return;
	}

	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.debug("pre process request");
	}

	
	
	@Override
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		AddUserVO rec = (AddUserVO) ioMsg;
		BulkAddUserDTO request = (BulkAddUserDTO) portalSession.getMesgData();
		UserUtil.addUser(portalSession, rec, request, aatmaUtil);
	}
	
	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.debug("post process request");
	}


	@Override
	public void validateRequestForProcess(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}
	@Override
	public void validateRecordForProcess(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void postProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}
	@Override
	public void preProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}
	@Override
	public void validateRecordForModify(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void validateRequestForModify(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	

	@Override
	public void validateRequestForExecute(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}



	@Override
	public void preModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {

	}

	@Override
	public void postModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {

	}

	
	@Override
	public void modifyRecord(PortalSession portalSession,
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
		batchProcessMetaVo.setMessageClass(BulkAddUserDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		batchProcessMetaVo.setResultSetClass(AddUserVO.class);
		return batchProcessMetaVo;
	}
	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
					throws PortalException {
		return ((BulkAddUserDTO)batchIOMsg).getInstn_id();
	}



}
