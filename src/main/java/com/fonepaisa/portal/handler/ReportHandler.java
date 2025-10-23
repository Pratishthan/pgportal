package com.fonepaisa.portal.handler;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PdtUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ReportConstants;
import com.fonepaisa.portal.common.ReportHanderUtil;
import com.fonepaisa.portal.common.ReportUtil;
import com.fonepaisa.portal.common.UserInboxConstants;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.QryDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.factory.QryFactory;
import com.fonepaisa.portal.factory.ReportFactory;
import com.fonepaisa.portal.interfaces.QryInterface;
import com.fonepaisa.portal.interfaces.ReportInterface;

@Component("reportHandler")
@Transactional(readOnly = true)
public class ReportHandler extends BaseProcessHandler{
	public static final String RPT = "rpt";
	
	@Autowired
	private ReportFactory reportFactory;
	
	@Autowired 
	private AsyncInquiryHandler asyncInquiryHandler;
	public static Logger log = Logger.getLogger(ReportHandler.class);
	private void respond( String msgName,InquiryRequestDTO ioMsg, HttpServletResponse response){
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
	
	public void fetch(String msgName,String format,Object  ioMsg,  HttpServletRequest request, HttpServletResponse response)   {
		try {
			if (format == null){
				format="csv";
			}
			PortalSession portalSession=init(request.getSession().getId(),msgName,RPT);
			
			/*Initialize Service */
			InquiryRequestDTO inquiryMsg=(InquiryRequestDTO) ioMsg;
			inquiryMsg.initialize(portalSession,request);
			portalSession.setData(ioMsg);
			log.info(LoggerUtil.getEventMessage(LoggerUtil.START, "", portalSession));
			ReportInterface reportInterface=getReportFactory().getService(msgName);
			portalSession.setMetaData(PdtUtil.getReportProgramMetaData(portalSession, reportInterface.getEntityId(portalSession,inquiryMsg), msgName));
			/**/
			ReportHanderUtil.setReportProperties(portalSession, inquiryMsg, format);
			ReportHanderUtil.writeHeader(portalSession);
			try {
				if (inquiryMsg.getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)){
					String hashValue=reportInterface.getHash(portalSession,inquiryMsg);
					inquiryMsg.setHash_input(hashValue);
				}
				
				reportInterface.authorize(portalSession,inquiryMsg);
				log.info(LoggerUtil.getEventMessage(LoggerUtil.INIT, "", portalSession));
				reportInterface.init(portalSession,inquiryMsg);
				log.info(LoggerUtil.getEventMessage(LoggerUtil.VALIDATE, "", portalSession));
				reportInterface.validate(portalSession,inquiryMsg);
				log.info(LoggerUtil.getEventMessage(LoggerUtil.FETCH,"", portalSession));
				inquiryMsg.setDownload_ref(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,
						ReportConstants.RPT_SEQUENCE).toString());
				inquiryMsg.setInbox_ref(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,
						UserInboxConstants.UIT_SEQUENCE).toString());
				asyncInquiryHandler.generateReport(portalSession,msgName,format,inquiryMsg,reportInterface);
				inquiryMsg.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
				inquiryMsg.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
				respond( msgName,  inquiryMsg, response);
			
			} catch (PortalException e) {
				portalSession.setData(ioMsg);
				log.info(LoggerUtil.getErrorMessage(e, portalSession));
				reportInterface.setResponseMsg(portalSession,inquiryMsg, e);
				respond( msgName,  inquiryMsg, response);
				return;
			}
			catch (Exception e){
				portalSession.setData(ioMsg);
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				respond( msgName,  inquiryMsg, response);
				return;

			}
		}
		catch (Exception e){
			log.error(LoggerUtil.getStackTrace(e));
		}

		return;
	}
	public ReportFactory getReportFactory() {
		return reportFactory;
	}
	public void setReportFactory(ReportFactory reportFactory) {
		this.reportFactory = reportFactory;
	}

}
