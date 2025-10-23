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
import com.fonepaisa.portal.exception.PortalException;

@Service
public class AsyncBatchLogHandler {
	static Logger log = Logger.getLogger(AsyncBatchLogHandler.class);
	@Autowired 
	BaseBatchLogHandler baseBatchLogHandler;

	@Async("AsyncLogExecutor")
	public void create (PortalSession portalSession, Character status,boolean tobeVerified, String businessEntity,String messageString, Date date ){
		try {
			baseBatchLogHandler.create(portalSession,status,tobeVerified,businessEntity,messageString,date);
		} catch (Exception e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
		}
		return;
	}

	@Async("AsyncLogExecutor")
	public void updateStatus (PortalSession portalSession, Character status, String messageString,Date date){
		try {
			baseBatchLogHandler.update(portalSession,status,messageString,date);
		} 
		catch (Exception e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
		}

		return;
	}
	@Async("AsyncLogExecutor")
	public void verify (PortalSession portalSession,String sessionId, CommonRequestDTO ioMsg,Date date){
		try {
			baseBatchLogHandler.verify(portalSession,sessionId, ioMsg, date);
		} 
		catch (Exception e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
		}

		return;
	}
	@Async("AsyncLogExecutor")
	public void reject (PortalSession portalSession,String sessionId, CommonRequestDTO ioMsg,Date date){
		try {
			baseBatchLogHandler.reject(portalSession,sessionId, ioMsg, date);
		} 
		catch (Exception e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
		}

		return;
	}
	@Async("AsyncLogExecutor")
	public void updateMaker(PortalSession portalSession,String sessionId, CommonRequestDTO ioMsg,Date date){
		try {
			baseBatchLogHandler.updateMaker(portalSession, sessionId, ioMsg,date);
		} 
		catch (Exception e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
		}

		return;
	}

}
