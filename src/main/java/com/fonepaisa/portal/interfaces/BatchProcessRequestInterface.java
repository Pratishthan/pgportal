package com.fonepaisa.portal.interfaces;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;

import org.json.simple.JSONArray;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public interface BatchProcessRequestInterface {
	
	/*Request Level API*/
	String getType(); // gives the entity on which batch process is going to happen
	String getHash(PortalSession portalSession,BatchProcessDTO BatchProcessDTO) throws PortalException; //Hook for providing the fields involved in the hash string
	void authorize(PortalSession portalSession,BatchProcessDTO BatchProcessDTO) throws PortalException; //Hook for 
	void init(PortalSession portalSession, BatchProcessDTO ioMsg)throws PortalException; //Initialization Hook:
	
	/*Request Level API*/
	void validateRequestForAdd(PortalSession portalSession, BatchProcessDTO ioMsg)throws PortalException; //Validation to be done at a Batch/Upload Request level
	void validateRequestForModify(PortalSession portalSession, BatchProcessDTO ioMsg)throws PortalException; //Validation to be done at a Batch/Upload Request level
	void validateRequestForProcess(PortalSession portalSession, BatchProcessDTO ioMsg)throws PortalException; //Validation to be done at a Batch/Upload Request level
	void validateRequestForExecute(PortalSession portalSession, BatchProcessDTO ioMsg)throws PortalException; //Validation to be done at a Batch/Upload Request level
	void preAddRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg)throws PortalException;
	void postAddRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg)throws PortalException;
	void preModifyRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg)throws PortalException;
	void postModifyRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg)throws PortalException;
	void preProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg)throws PortalException;
	void postProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg)throws PortalException;
	
	
	/*Record Level API*/
	void validateRecordForAdd(PortalSession portalSession, BatchProcessRecordDTO ioMsg)throws PortalException;   
	void addRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg)throws PortalException;
	void validateRecordForModify(PortalSession portalSession, BatchProcessRecordDTO ioMsg)throws PortalException;
	void modifyRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg)throws PortalException;
	void validateRecordForProcess(PortalSession portalSession, BatchProcessRecordDTO ioMsg)throws PortalException;
	void processRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg)throws PortalException;
	void setResponseMsg(PortalSession portalSession, BatchProcessDTO ioMsg,PortalException e);
	
	
	/* Meta Information of the message */
	ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException;
	void setResultSetFromArrayToMsg(HttpServletRequest request,PortalSession portalSession, BatchProcessDTO batchIOMsg, JSONArray requestsArray) throws PortalException;
	String fetchEntityFromMsg(HttpServletRequest request,PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException;
	BatchProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException;
	
}

