package com.fonepaisa.portal.handler;


import java.io.OutputStream;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.BatchRequestLogUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PdtUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ReportConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.common.UserInboxConstants;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.BRLBlobDataFetchDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.factory.BatchProcessRequestFactory;
import com.fonepaisa.portal.factory.InquiryRequestFactory;
import com.fonepaisa.portal.impl.CommonImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;


@Component("inquiryHandler")
@Transactional(readOnly = true)
public class InquiryHandler extends BaseProcessHandler{
	@Autowired
	private BatchProcessRequestFactory batchProcessRequestFactory;
	@Autowired
	private InquiryRequestFactory inquiryRequestFactory;
	@Autowired
	private AsyncInquiryHandler asyncInquiryHandler;
	@Autowired
	CommonImpl commonImpl;

	public static final String LIST="list";
	public static final String INQUIRE="inquire";
	public static final String EXECUTE = "excute";

	public static Logger log = Logger.getLogger(InquiryHandler.class);

	public void process(String msgName,String action,String format,Object  ioMsg,  HttpServletRequest request, HttpServletResponse response)   {

		try {
			if (format == null){
				format="json";
			}
			PortalSession portalSession=init(request.getSession().getId(),msgName,action);

			/*Initialize Service */
			((InquiryRequestDTO) ioMsg).initialize(portalSession,request);
			portalSession.setData(ioMsg);
			log.info(LoggerUtil.getEventMessage(LoggerUtil.START, "", portalSession));
			InquiryRequestInterface inquiryRequestInterface=getInquiryRequestFactory().getService(msgName);
			try {
				if (((InquiryRequestDTO)ioMsg).getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)){
					String hashValue=inquiryRequestInterface.getHash(portalSession, (InquiryRequestDTO)ioMsg);
					((InquiryRequestDTO)ioMsg).setHash_input(hashValue);
				}
				inquiryRequestInterface.authorize(portalSession,(InquiryRequestDTO)ioMsg);

			} catch (PortalException e) {
				portalSession.setData(ioMsg);
				log.info(LoggerUtil.getErrorMessage(e, portalSession));
				inquiryRequestInterface.setResponseMsg(portalSession,(InquiryRequestDTO)ioMsg, e);
				InquiryCommonUtil.respond(portalSession, msgName, action, format, ((InquiryRequestDTO)ioMsg), inquiryRequestInterface,response);
				return;
			}
			catch (Exception e){
				portalSession.setData(ioMsg);
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				InquiryCommonUtil.respond(portalSession, msgName, action, format, ((InquiryRequestDTO)ioMsg), inquiryRequestInterface,response);
				return;

			}
			portalSession.setData(ioMsg);
			log.info(LoggerUtil.getEventMessage(LoggerUtil.INIT, "", portalSession));
			try {
				inquiryRequestInterface.init(portalSession,(InquiryRequestDTO)ioMsg);
			} catch (PortalException e) {
				portalSession.setData(ioMsg);
				log.info(LoggerUtil.getErrorMessage(e, portalSession));
				inquiryRequestInterface.setResponseMsg(portalSession,(InquiryRequestDTO)ioMsg, e);
				InquiryCommonUtil.respond(portalSession, msgName, action, format, ((InquiryRequestDTO)ioMsg), inquiryRequestInterface,response);
				return;

			}
			catch (Exception e){
				portalSession.setData(ioMsg);
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				InquiryCommonUtil.respond(portalSession, msgName, action, format, ((InquiryRequestDTO)ioMsg), inquiryRequestInterface,response);
				return;

			}
			portalSession.setData(ioMsg);
			log.info(LoggerUtil.getEventMessage(LoggerUtil.VALIDATE, "", portalSession));
			try {
				inquiryRequestInterface.validate(portalSession,(InquiryRequestDTO)ioMsg);
			} catch (PortalException e) {
				portalSession.setData(ioMsg);
				log.info(LoggerUtil.getErrorMessage(e, portalSession));
				inquiryRequestInterface.setResponseMsg(portalSession,(InquiryRequestDTO)ioMsg, e);
				InquiryCommonUtil.respond(portalSession, msgName, action, format, ((InquiryRequestDTO)ioMsg), inquiryRequestInterface,response);
				return;

			}
			catch (Exception e){
				portalSession.setData(ioMsg);
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				InquiryCommonUtil.respond(portalSession, msgName, action, format, ((InquiryRequestDTO)ioMsg), inquiryRequestInterface,response);
				return;

			}
			portalSession.setData(ioMsg);
			if(CommonUtil.isSet(((InquiryRequestDTO)ioMsg).getDownload_flg()) && ((InquiryRequestDTO)ioMsg).getDownload_flg().equals(Constants.YES)) {
				((InquiryRequestDTO)ioMsg).setDownload_ref(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,
						ReportConstants.RPT_SEQUENCE).toString());
				((InquiryRequestDTO)ioMsg).setInbox_ref(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,
						UserInboxConstants.UIT_SEQUENCE).toString());
				((InquiryRequestDTO)ioMsg).setResp_code(PortalException.getCode(PortalException.REQUEST_TO_FILE_CREATION));
				((InquiryRequestDTO)ioMsg).setResp_msg(PortalException.getDescription(PortalException.REQUEST_TO_FILE_CREATION));
				InquiryCommonUtil.respond(portalSession, msgName, action, format, ((InquiryRequestDTO)ioMsg), inquiryRequestInterface,response);

				if(!CommonUtil.isSet(((InquiryRequestDTO)ioMsg).getDownload_format())){
					((InquiryRequestDTO)ioMsg).setDownload_format("csv");
				}
				asyncInquiryHandler.processInquireinAsync(portalSession, inquiryRequestInterface, ioMsg, msgName, action, format, response);
			}else {
				InquiryCommonUtil.processInquire(portalSession, inquiryRequestInterface, ioMsg, msgName, action, format, response);
			}
		}
		catch (Exception e){
			log.error(LoggerUtil.getStackTrace(e));
		}
		return;
	}
	public InquiryRequestFactory getInquiryRequestFactory() {
		return inquiryRequestFactory;
	}
	public void setInquiryRequestFactory(InquiryRequestFactory inquiryRequestFactory) {
		this.inquiryRequestFactory = inquiryRequestFactory;
	}

	

	public void fetchBatchDetails(String msgName,String action,
			String format, BRLBlobDataFetchDTO ioMsg,
			HttpServletRequest request, HttpServletResponse response) {
		if (format == null){
			format="json";
		}
		PortalSession portalSession=init(request.getSession().getId(),msgName,action);


		try {

			/*Initialize Service */
			((InquiryRequestDTO) ioMsg).initialize(portalSession,request);
			portalSession.setData(ioMsg);
			log.info(LoggerUtil.getEventMessage(LoggerUtil.START, "", portalSession));
			if (ioMsg.getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)){
				ioMsg.setHash_input(ioMsg.getId()+Constants.HASH_DELIMITER+ioMsg.getInstn_id()+Constants.HASH_DELIMITER+ioMsg.getTime()+Constants.HASH_DELIMITER);
			}
			commonImpl.authorize(portalSession, ioMsg);
			log.info(LoggerUtil.getEventMessage(LoggerUtil.INIT, "", portalSession));

			log.info(LoggerUtil.getEventMessage(LoggerUtil.VALIDATE, "", portalSession));

			if(!CommonUtil.isSet(ioMsg.getEvent_id())){
				throw new PortalException(PortalException.EVENT_ID_MANDATORY);
			}
			if(!CommonUtil.isSet(ioMsg.getSession_id())){
				throw new PortalException(PortalException.SESSION_ID_MANDATORY);
			}
			if(!CommonUtil.isSet(ioMsg.getBatch_id())){
				throw new PortalException(PortalException.BATCH_ID_MANDATORY);
			}
			BatchProcessRequestInterface batchRequestInterface=getBatchProcessRequestFactory().getService(ioMsg.getEvent_id());

			log.info(LoggerUtil.getEventMessage(LoggerUtil.PROCESS, "", portalSession));
			String responseString = BatchRequestLogUtil.prepareBlobResponse(portalSession,format,ioMsg,batchRequestInterface);
			boolean responseSent=false;
			if (format.equalsIgnoreCase("csv")){
				boolean compress=false;
				
				String compressStr = (String)portalSession.getAttributes().get(UploadConstants.COMPRESS);
				if(compressStr != null && compressStr.equalsIgnoreCase(Constants.YES)){
					compress=true;
				}
				else {
					log.info("TOBEREMOVED: DONT COMPRESS -->");
				}
				if(compress==false){
					String csvFileName = CommonUtil.generateId(14)+".csv";
					response.setContentType("text/csv");
					String headerKey = "Content-Disposition";
					String headerValue = String.format("attachment; filename=\"%s\"",
							csvFileName);
					response.setHeader(headerKey, headerValue);
				}
				else {
					String csvFileName = CommonUtil.generateId(14)+".csv.gz";
					response.setContentType("application/octet-stream");
					String headerKey = "Content-Disposition";
					String headerValue = String.format("attachment; filename=\"%s\"",
							csvFileName);
					response.setHeader(headerKey, headerValue);
					response.setStatus(HttpServletResponse.SC_OK);
					byte[] byteArray = CommonUtil.compressByteArray(responseString);
					OutputStream os = response.getOutputStream();
					try {
					   os.write(byteArray , 0, byteArray.length);
					} catch (Exception excp) {
					   //handle error
					} finally {
					    os.close();
					}
					responseSent=true;
				}
				
				
			}
			if(responseSent ==false){
				response.setStatus(HttpServletResponse.SC_OK);
				response.getWriter().write(responseString);
				response.getWriter().flush();
				response.getWriter().close();
			}
		} catch (PortalException e) {
			portalSession.setData(ioMsg);
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			InquiryCommonUtil.respond(portalSession, msgName, action, ((InquiryRequestDTO)ioMsg),response);
			return;
		}
		catch (Exception e){
			portalSession.setData(ioMsg);
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			InquiryCommonUtil.respond(portalSession, msgName, action, ((InquiryRequestDTO)ioMsg),response);
			return;

		}
		return;
	}

	public BatchProcessRequestFactory getBatchProcessRequestFactory() {
		return batchProcessRequestFactory;
	}

	public void setBatchProcessRequestFactory(BatchProcessRequestFactory batchProcessRequestFactory) {
		this.batchProcessRequestFactory = batchProcessRequestFactory;
	}

}
