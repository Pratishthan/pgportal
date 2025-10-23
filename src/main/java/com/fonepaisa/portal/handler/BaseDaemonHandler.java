package com.fonepaisa.portal.handler;

import java.io.IOException;
import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.factory.DaemonRequestFactory;
import com.fonepaisa.portal.impl.CommonImpl;
import com.fonepaisa.portal.interfaces.DaemonRequestInterface;


@Component("baseDaemonHandler")
@Transactional
public class BaseDaemonHandler extends BaseProcessHandler{
	@Autowired
	private DaemonRequestFactory daemonRequestFactory;
	@Autowired
	AsyncProcessRecordHandler asyncProcessRecordHandler;
	@Autowired
	CommonImpl commonImpl;
	@Autowired
	AsyncBatchProcessHandler asyncBatchProcessHandler;
	
	static Logger log = Logger.getLogger(BaseDaemonHandler.class);
	
	private void respond( String msgName,BatchProcessDTO ioMsg, HttpServletResponse response){
		String responseString=null;
		try {
			ObjectMapper mapper = new ObjectMapper();
			try {
				responseString=mapper.writeValueAsString(ioMsg);
			} catch (JsonProcessingException e) {
				log.error(LoggerUtil.getStackTrace(e));
			}
			response.setStatus(HttpServletResponse.SC_OK);
			response.setContentType(MediaType.APPLICATION_JSON_UTF8_VALUE);
			response.getWriter().write(responseString);
			response.getWriter().flush();
			response.getWriter().close();
		} catch (IOException e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
	}
	public static BatchProcessDTO constructMessage(PortalSession portalSession,String messageString,Class<?> messageClass) throws PortalException{
		ObjectMapper objectMapper= new ObjectMapper();
		objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		BatchProcessDTO reqMsg=null;
		try {
			reqMsg = (BatchProcessDTO) objectMapper.readValue(messageString, messageClass);
		} catch (IOException e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		return reqMsg;
	}
	
	public void process (String msgName,  Object ioMsg,HttpServletRequest request, HttpServletResponse response) throws PortalException{

		DaemonRequestInterface daemonRequestInterface= this.getDaemonRequestFactory().getService(msgName);
		log.debug("TOBEREMOVED: In Base Daemon process");
		BatchProcessDTO batchIOMsg = (BatchProcessDTO)ioMsg;
		ArrayList<?>resultSet=null;
		if (daemonRequestInterface == null){
			batchIOMsg.setResp_code(PortalException.SYSTEM_ERROR);
			batchIOMsg.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			respond( msgName, batchIOMsg, response);
			return;
		}

		PortalSession portalSession=init(request.getSession().getId(),msgName,ActionConstants.PROCESS);

		try {
			batchIOMsg.initialize(portalSession,request);
			portalSession.setData(ioMsg);
			
			log.info(LoggerUtil.getLeanEventMessage(LoggerUtil.START, "", portalSession));

			if (batchIOMsg.getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)){
				String hashValue=daemonRequestInterface.getHash(portalSession, batchIOMsg);
				((BatchProcessDTO)ioMsg).setHash_input(hashValue);
			}
			daemonRequestInterface.authorize(portalSession,batchIOMsg);

			log.info(LoggerUtil.getLeanEventMessage(LoggerUtil.INIT, "", portalSession));
			daemonRequestInterface.init(portalSession,batchIOMsg);
			log.info(LoggerUtil.getLeanEventMessage(LoggerUtil.VALIDATE, "", portalSession));	
			daemonRequestInterface.validateRequest(portalSession, batchIOMsg);
			resultSet=daemonRequestInterface.fetchResultSet(request,portalSession, batchIOMsg);
			if (resultSet == null || resultSet.isEmpty()){
				throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			}
			log.info(LoggerUtil.getLeanEventMessage(LoggerUtil.PROCESS, "", portalSession));	
			asyncBatchProcessHandler.doDaemonProcess(portalSession,resultSet,batchIOMsg,daemonRequestInterface,asyncProcessRecordHandler);
			respond( msgName,  batchIOMsg, response);
			
		}catch (PortalException e) {
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			daemonRequestInterface.setResponseMsg(portalSession,batchIOMsg, e);
			respond( msgName, batchIOMsg, response);
			throw e;
		}catch (Exception e) {
			portalSession.setData(batchIOMsg);
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			batchIOMsg.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			batchIOMsg.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			respond( msgName, batchIOMsg, response);
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		return;

	}
	
	public DaemonRequestFactory getDaemonRequestFactory() {
		return daemonRequestFactory;
	}
	public void setDaemonRequestFactory(DaemonRequestFactory daemonRequestFactory) {
		this.daemonRequestFactory = daemonRequestFactory;
	}

}
