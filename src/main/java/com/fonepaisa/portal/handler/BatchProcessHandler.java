package com.fonepaisa.portal.handler;


import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.BatchCallBackDTO;
import com.fonepaisa.portal.dto.BatchRequestLogDTO;
import com.fonepaisa.portal.exception.PortalException;

@Component("batchProcessHandler")

public class BatchProcessHandler {
	@Autowired
	private BaseBatchProcessHandler baseBatchProcessHandler;
	
	public void process (String msgName, String action,  Object ioMsg,HttpServletRequest request, HttpServletResponse response){
		try {
			baseBatchProcessHandler.process(msgName, action, ioMsg, request, response);
		}
		catch(PortalException e){
			//Don't do anything as appropriate error message is set in message
		}
		return;
	}

	public void verify(BatchRequestLogDTO ioMsg, HttpServletRequest request,
			HttpServletResponse response) {
		try {
			baseBatchProcessHandler.verify(ioMsg, request, response);
		}
		catch(PortalException e){
			//Don't do anything as appropriate error message is set in message
		}
		return;
		
	}

	public void reject(BatchRequestLogDTO ioMsg, HttpServletRequest request,
			HttpServletResponse response) {
		try {
			baseBatchProcessHandler.reject(ioMsg, request, response);
		}
		catch(PortalException e){
			//Don't do anything as appropriate error message is set in message
		}
		return;
		
	}

	public void continueBatchProcess(HttpServletRequest request, HttpServletResponse response) {
		try {
			baseBatchProcessHandler.continueProcess(request, response);
		}
		catch(PortalException e){
			//Don't do anything as appropriate error message is set in message
		}
		return;
		
	}

	public BatchRequestLogDTO updateChecker(BatchRequestLogDTO ioMsg, HttpServletRequest request,
			HttpServletResponse response) {
		return baseBatchProcessHandler.updateChecker(ioMsg,request, response);
		
	}
	
	

}
