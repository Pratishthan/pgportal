package com.fonepaisa.portal.interfaces;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;
import com.fonepaisa.portal.vo.DaemonMetaVO;

@Component
public interface DaemonRequestInterface {
	/*Request Level API*/
	String getType(); // gives the entity on which batch process is going to happen
	String getHash(PortalSession portalSession,BatchProcessDTO BatchProcessDTO) throws PortalException; //Hook for providing the fields involved in the hash string
	void authorize(PortalSession portalSession,BatchProcessDTO BatchProcessDTO) throws PortalException; //Hook for 
	void init(PortalSession portalSession, BatchProcessDTO ioMsg)throws PortalException; //Initialization Hook:
	void preProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg)throws PortalException;
	void postProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg)throws PortalException;
	ArrayList<?>fetchResultSet(HttpServletRequest request,PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException; //Validation to be done at a Batch/Upload Request level
	void setResponseMsg(PortalSession portalSession, BatchProcessDTO ioMsg,PortalException e);
	DaemonMetaVO getMetaInfo(PortalSession portalSession) throws PortalException;
	void validateRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg)throws PortalException;
	/*Record Level API*/
	void processRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg)throws PortalException;
	
}

