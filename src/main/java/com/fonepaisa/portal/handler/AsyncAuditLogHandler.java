package com.fonepaisa.portal.handler;

import java.sql.Date;

import org.apache.log4j.Logger;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.ProcessRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class AsyncAuditLogHandler {
	static Logger log = Logger.getLogger(AsyncAuditLogHandler.class);
	@Autowired 
	BaseAuditLogHandler baseAuditLogHandler;

	@Async("AsyncLogExecutor")
	public void create(PortalSession portalSession, String messageName,
			boolean tobeVerified, Character action,Character status,String messageString,ProcessMetaVO processMetaVO, Date date) throws PortalException, ParseException 
	{
		try {
			baseAuditLogHandler.create(portalSession,messageName,tobeVerified,action,status,messageString,processMetaVO,date);
		} catch (Exception e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
		}
		return;
	}

	public void reject(PortalSession portalSession,
			CommonRequestDTO ioMsg, Date date) {
		try {
			baseAuditLogHandler.reject(portalSession,ioMsg,date);
		} catch (Exception e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
		}
		
	}

	public void verify(PortalSession portalSession, CommonRequestDTO ioMsg, Date date) {
		try {
			baseAuditLogHandler.verify(portalSession,ioMsg,date);
		} catch (Exception e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
		}
		
	}


}
