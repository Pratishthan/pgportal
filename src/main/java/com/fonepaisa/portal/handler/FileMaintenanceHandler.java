package com.fonepaisa.portal.handler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.ProcessRequestDTO;
import com.fonepaisa.portal.exception.PortalException;

@Component("FileMaintenanceHandler")
public class FileMaintenanceHandler {
	
	@Autowired
	private BaseFileMaintenanceHandler baseFileMaintenanceHandler;
	
	Logger log = Logger.getLogger(FileMaintenanceHandler.class);
	
	public Object process(String msgName,String action,Object  ioMsg, HttpServletRequest request)  {

		try {
			PortalSession portalSession = baseFileMaintenanceHandler.process(msgName,action,ioMsg,request);
			Character verify= (Character) portalSession.getAttributes().get(PortalSession.VERIFY);
			if (verify == Constants.N){
				baseFileMaintenanceHandler.postProcess(portalSession, msgName, action, ioMsg, request);
			}
			return portalSession.getAttributes().get(PortalSession.MAKER_MSG);
		}
		catch(PortalException e){
			//Don't do anything as it has been set in responseMsg
		}
		catch (Exception e) {
			log.error("process, Exception occurred");
			log.error(LoggerUtil.getStackTrace(e));
			((FileMaintenanceDTO)ioMsg).setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			((FileMaintenanceDTO)ioMsg).setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
		}
		return ioMsg;
	}
	public CommonRequestDTO reject(ProcessRequestDTO ioMsg, HttpServletRequest request,
			HttpServletResponse response) {
		try {
			 return baseFileMaintenanceHandler.reject(ioMsg, request, response);
			 
		}catch(PortalException e){
			return ioMsg;
		}
		
	}

	public CommonRequestDTO verify(ProcessRequestDTO ioMsg, HttpServletRequest request,
			HttpServletResponse response) {
		try {
			PortalSession portalSession =  baseFileMaintenanceHandler.verify(ioMsg, request, response);
			if(portalSession != null){
				baseFileMaintenanceHandler.postProcess(portalSession,(String)portalSession.getAttributes().get(PortalSession.MESSAGE_NAME), (String)portalSession.getAttributes().get(PortalSession.ACTION),portalSession.getAttributes().get(PortalSession.MAKER_MSG), request);
			}
			return (CommonRequestDTO) portalSession.getAttributes().get(PortalSession.MAKER_MSG);
			
		}catch(PortalException e){
			//Don't do anything as it has been set in responseMsg
			return ioMsg;
		}		
	}
}

		
