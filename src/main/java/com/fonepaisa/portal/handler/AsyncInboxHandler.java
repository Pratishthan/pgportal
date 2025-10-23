package com.fonepaisa.portal.handler;


import java.util.concurrent.Future;

import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ReportHanderUtil;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.interfaces.ReportInterface;

@Configuration
@EnableAsync
@Component
@Transactional
public class AsyncInboxHandler {
	Logger log = Logger.getLogger(AsyncInboxHandler.class);
		
	@Async("AsyncInqureExecutor")
	public Future<Boolean> createReportEntryAndIbxEntry(PortalSession portalSession, InquiryRequestInterface inquiryRequestInterface, 
			Object ioMsg,String msgName,String action,String format, HttpServletResponse response) {
		Boolean status ;
		try{
			status = ReportHanderUtil.createIbxAndRepData(portalSession, (InquiryRequestDTO) ioMsg, msgName,inquiryRequestInterface);
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			status =false;
		}
		return new AsyncResult<Boolean>(status);
	}
	
	@Async("AsyncInqureExecutor")
	public Future<Boolean> createReportEntryAndIbxEntry(PortalSession portalSession, ReportInterface reportInterface, 
			InquiryRequestDTO ioMsg,String msgName,String format) {
		Boolean status ;
		try{
			status = ReportHanderUtil.createIbxAndRepData(portalSession,  ioMsg, msgName,reportInterface);
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			status =false;
		}
		return new AsyncResult<Boolean>(status);
	}
	@Async("AsyncInqureExecutor")
	public Future<Boolean> updateReportEntryAndIbxEntry(PortalSession portalSession, ReportInterface reportInterface, 
			InquiryRequestDTO ioMsg,String msgName,String format,Character status,String respCode,String respMsg) {
		Boolean retStatus ;
		try{
			retStatus = ReportHanderUtil.updateIbxAndRepData(portalSession,  ioMsg, msgName,status,respCode,respMsg,reportInterface);
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			retStatus =false;
		}
		return new AsyncResult<Boolean>(retStatus);
	}
}
