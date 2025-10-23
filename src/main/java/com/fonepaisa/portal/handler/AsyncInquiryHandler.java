package com.fonepaisa.portal.handler;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.hibernate.StatelessSession;
import org.hibernate.jdbc.Work;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.BatchUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ReportConstants;
import com.fonepaisa.portal.common.ReportHanderUtil;
import com.fonepaisa.portal.common.UserInboxConstants;
import com.fonepaisa.portal.common.UserInboxUtil;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.InquireResultRecDTO;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.inquiry.InquirePaymentRequestsImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.interfaces.ReportInterface;

@Configuration
@EnableAsync
@Component
@Transactional
public class AsyncInquiryHandler {
	Logger log = Logger.getLogger(AsyncInquiryHandler.class);
	@Autowired
	AsyncInboxHandler asyncInquiryHandlerInsertion; 
	@Autowired
	AsyncProcessRecordHandler asyncProcessRecordHandler;
	@Async("AsyncInqureExecutor")
	public void processInquireinAsync(PortalSession portalSession, InquiryRequestInterface inquiryRequestInterface, 
			Object ioMsg,String msgName,String action,String format, HttpServletResponse response) {
		InquiryRequestDTO req = (InquiryRequestDTO)ioMsg;
		req.setResp_code("");
		req.setResp_msg("");
		inquiryRequestInterface.setDownloadParams(portalSession, req);
		Future<Boolean> futureResult = asyncInquiryHandlerInsertion.createReportEntryAndIbxEntry(portalSession, inquiryRequestInterface, ioMsg, msgName, action, format, response);
		try {
			Boolean status = futureResult.get();
			log.debug("found result so continuing "+status);
			if(status) {
				InquiryCommonUtil.processInquire(portalSession, inquiryRequestInterface, ioMsg, msgName, action, format, response);
			}
			InquiryCommonUtil.processAndCreateRecords(portalSession, inquiryRequestInterface, ioMsg, msgName, action, status,format, response);
		} catch (InterruptedException | ExecutionException e) {
			UserInboxUtil.createInboxReq(portalSession, req, ReportConstants.INQUIRE_FALIED_MESSAGE,
					req.getDownload_ref(), UserInboxConstants.INDIVIDUAL_USER_TYPE, req.getUser_id(),
					UserInboxConstants.INFO_REQ_TYPE, req.getInbox_ref());
		}
	}
	private Future<Boolean> prepareRecord(PortalSession portalSession, ResultSet rs,InquiryRequestDTO inquiryRequestDTO, ReportInterface fReportInterface){
		
		InquireResultRecDTO rec=fReportInterface.setResultSet(portalSession,rs);
		return asyncProcessRecordHandler.prepareRecord(portalSession,rec,inquiryRequestDTO,fReportInterface);
	}
	
	@Async("AsyncInqureExecutor")
	public void generateReport(PortalSession portalSession,String msgName ,String format,
			InquiryRequestDTO inquiryMsg, ReportInterface reportInterface) {
		final InquiryRequestDTO fInqMsg=inquiryMsg;
		final ReportInterface fReportInterface=reportInterface;
		final PortalSession fPortalSession=portalSession;
		asyncInquiryHandlerInsertion.createReportEntryAndIbxEntry(portalSession, reportInterface, inquiryMsg, msgName,  format);
		
		 (reportInterface.getDBSession(portalSession)).doWork(new Work(){
			@Override
			public void execute(Connection connection) throws SQLException {
				PreparedStatement prepStmt;
				try {
					log.debug("TOBERREMOVED: PREPARE STATEMENT");
					prepStmt = fReportInterface.fetchPreparedStatment(connection,fInqMsg);
					log.debug("TOBERREMOVED: EXECUTE QUERY");
					ResultSet rs=prepStmt.executeQuery();
					int i=0;
					ArrayList <Future<Boolean>>validResult= new ArrayList<Future<Boolean>>(); 
				
					while(rs.next()){
						i=i+1;
						log.debug("TOBERREMOVED: rs-->"+i);
						Future<Boolean>ret=prepareRecord(fPortalSession,rs,fInqMsg,fReportInterface);
						validResult.add(ret);

					}
					if(i==0){
						log.info("TOBERReMOVEDED NO records fetched");
					}
					BatchUtil.waitForParallelExecution(validResult);
				} catch (PortalException e) {
					log.info(LoggerUtil.getStackTrace(e, fPortalSession));
					asyncInquiryHandlerInsertion.updateReportEntryAndIbxEntry(portalSession, reportInterface, inquiryMsg, msgName,  format,ReportConstants.FAILED_STATUS,PortalException.getCode(e.getMessage()),PortalException.getDescription(e.getMessage()));
				}

			}

		});
		asyncInquiryHandlerInsertion.updateReportEntryAndIbxEntry(portalSession, reportInterface, inquiryMsg, msgName,  format,ReportConstants.SUCCESS_STATUS,PortalException.getCode(PortalException.SUCCESSFUL),PortalException.getDescription(PortalException.SUCCESSFUL));
		
	}

	/*	@Async("AsyncInqureExecutor")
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
	}*/
}
