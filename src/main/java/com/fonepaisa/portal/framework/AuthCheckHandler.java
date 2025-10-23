package com.fonepaisa.portal.framework;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.CommonImpl;

@Component("AuthCheckHandler")
@Transactional(readOnly = true)
public class AuthCheckHandler extends BaseAuthCheckHandler{
	
	@Autowired
	CommonImpl commonImpl;
	static Logger log = Logger.getLogger(AuthCheckHandler.class);
	
	public boolean check (String msgName, HttpServletRequest request, 
			HttpServletResponse response) throws PortalException{
		try {
			CommonRequestDTO ioMsg  = new CommonRequestDTO();
			PortalSession portalSession=init(request.getSession().getId(),msgName);
			log.info(LoggerUtil.getEventMessage(LoggerUtil.START, "", portalSession));
			ioMsg.initialize(portalSession,request);
			commonImpl.authorize(portalSession, ioMsg);
			log.info(LoggerUtil.getEventMessage(LoggerUtil.COMPLETED, "", portalSession));
			return true;
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			return false;			
		}
	}
}
