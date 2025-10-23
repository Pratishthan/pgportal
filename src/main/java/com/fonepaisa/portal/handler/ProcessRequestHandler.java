package com.fonepaisa.portal.handler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.BatchRequestLogDTO;
import com.fonepaisa.portal.dto.ProcessRequestDTO;
import com.fonepaisa.portal.exception.PortalException;

@Component("ProcessRequestHandler")
public class ProcessRequestHandler {
	
	@Autowired
	private BaseProcessRequestHandler baseProcessRequestHandler; 
	
	Logger log = Logger.getLogger(ProcessRequestHandler.class);
	
	public void process(String msgName,String action,String format,Object  ioMsg,  HttpServletRequest request, HttpServletResponse response)   {
		try {
			PortalSession portalSession = baseProcessRequestHandler.process(msgName, action,format, ioMsg, request, response);
			Character verify= (Character) portalSession.getAttributes().get(PortalSession.VERIFY);
			if (verify == Constants.N){
				baseProcessRequestHandler.postProcess(portalSession, msgName, action, format, ioMsg, request, response);
			}
			return;
		}catch(PortalException e){
			log.info(LoggerUtil.getStackTrace(e));
			return;
		}
	}

	public void reject(ProcessRequestDTO ioMsg, HttpServletRequest request,
			HttpServletResponse response) {
		try {
			baseProcessRequestHandler.reject(ioMsg, request, response);
			return;
		}catch(PortalException e){
			//Don't do anything as it has been set in responseMsg
			return;
		}
		
	}

	public void verify(ProcessRequestDTO ioMsg, HttpServletRequest request,
			HttpServletResponse response) {
		try {
			PortalSession portalSession = baseProcessRequestHandler.verify(ioMsg, request, response);
			if(portalSession != null){
				baseProcessRequestHandler.postProcess(portalSession,(String)portalSession.getAttributes().get(PortalSession.MESSAGE_NAME), (String)portalSession.getAttributes().get(PortalSession.ACTION),(String) portalSession.getAttributes().get(PortalSession.FORMAT),portalSession.getAttributes().get(PortalSession.MAKER_MSG), request, response);
			}
			return;
		}catch(PortalException e){
			//Don't do anything as it has been set in responseMsg
			return;
		}		
	}
}

		
