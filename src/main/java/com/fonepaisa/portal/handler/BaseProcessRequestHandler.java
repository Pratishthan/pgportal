package com.fonepaisa.portal.handler;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.BatchRequestLogUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.EntityConstants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.AuditUtil;
import com.fonepaisa.portal.db.core.BRL;
import com.fonepaisa.portal.db.core.VFT;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchRequestLogDTO;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.ProcessRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.factory.ProcessFactory;
import com.fonepaisa.portal.impl.CommonImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;


@Component("processHandler")
@Transactional
public class BaseProcessRequestHandler extends BaseProcessHandler{

	@Autowired
	private ProcessFactory processRequestFactory;
	@Autowired
	AsyncAuditLogHandler asyncAuditLogHandler;
	@Autowired
	CommonImpl commonImpl;
	Logger log = Logger.getLogger(BaseProcessRequestHandler.class);
	private void addVerificationRecord(PortalSession portalSession,
			String msgName, String action, ProcessDTO ioMsg, Character status,
			ProcessRequestInterface processRequestInterface) {
		try {
			ObjectMapper objectMapper =  new ObjectMapper();
			ProcessMetaVO processMetaVO = processRequestInterface.getMetaInfo(portalSession); 
		
			if (processMetaVO != null && processMetaVO.isToAudit()){
				asyncAuditLogHandler.create(portalSession, msgName, true,ActionConstants.ACTION_PROCESS,status,objectMapper.writeValueAsString(ioMsg),processMetaVO, new java.sql.Date(System.currentTimeMillis()));
			}
		} catch (JsonProcessingException | ParseException e) {
			log.error(LoggerUtil.getStackTrace(e));
		} catch (PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
		
	}
	private void addAudit(PortalSession portalSession, String msgName,String action,
			ProcessDTO ioMsg,Character status,ProcessRequestInterface processRequestInterface){

		try {
			ObjectMapper objectMapper =  new ObjectMapper();
			ProcessMetaVO processMetaVO = processRequestInterface.getMetaInfo(portalSession); 
		
			if (processMetaVO != null && processMetaVO.isToAudit()){
				asyncAuditLogHandler.create(portalSession, msgName, false,ActionConstants.ACTION_PROCESS,status,objectMapper.writeValueAsString(ioMsg),processMetaVO, new java.sql.Date(System.currentTimeMillis()));
			}
		} catch (JsonProcessingException | ParseException e) {
			log.error(LoggerUtil.getStackTrace(e));
		} catch (PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
	}
	private void respond( String msgName,String action,CommonRequestDTO ioMsg, HttpServletResponse response){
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
	private void respond(PortalSession portalSession, String msgName,String action,
			String format,ProcessDTO ioMsg,ProcessRequestInterface processRequestInterface,
			HttpServletResponse response,Boolean error){
		if (format.equalsIgnoreCase("json")){
			try {
				log.info("json response");
				response.setContentType("application/json");
				if(!error){
					ByteArrayOutputStream byteOutput  =  new ByteArrayOutputStream(); 
					processRequestInterface.fetchFileDownload(portalSession, ioMsg, byteOutput, "png");
					//log.info(LoggerUtil.getEventMessage(LoggerUtil.START, "", portalSession));
					byteOutput.close();
				}
				ObjectMapper mapper = new ObjectMapper();
				response.setStatus(HttpServletResponse.SC_OK);
				response.getWriter().write(mapper.writeValueAsString(ioMsg));
				response.getWriter().flush();
				response.getWriter().close();
			} catch (JsonProcessingException e) {
				log.error(LoggerUtil.getStackTrace(e,portalSession));
			} catch (IOException e) {
				log.error(LoggerUtil.getStackTrace(e,portalSession));
			} catch (PortalException e) {
				log.error(LoggerUtil.getStackTrace(e,portalSession));
			}	
		}else if(format.equalsIgnoreCase("jpeg")
				|| format.equalsIgnoreCase("png")){
			if(error){
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				return;
			}
			try {
				response.setContentType("image/"+format);
				OutputStream out = response.getOutputStream();
				ByteArrayOutputStream byteOutput  =  new ByteArrayOutputStream(); 
				processRequestInterface.fetchFileDownload(portalSession, ioMsg, byteOutput, format);
				byteOutput.writeTo(out);
				byteOutput.close();
				response.setStatus(HttpServletResponse.SC_OK);
				out.close();
				return ;
			} catch (IOException e) {
				log.error(LoggerUtil.getStackTrace(e,portalSession));
			} catch (PortalException e) {
				log.error(LoggerUtil.getStackTrace(e,portalSession));
			}
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			return;
		}else if(format.equalsIgnoreCase("png;base64")||
				format.equalsIgnoreCase("jpeg;base64")){
			if(error){
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				return;
			}
			try {
				response.setContentType("image/"+format);
				ByteArrayOutputStream byteOutput  =  new ByteArrayOutputStream(); 
				processRequestInterface.fetchFileDownload(portalSession, ioMsg, byteOutput,
						format.split(Pattern.quote(";"))[0]);
				String byteEncode = Base64.getEncoder().encodeToString(byteOutput.toByteArray());
				response.setStatus(HttpServletResponse.SC_OK);
				response.getWriter().write(byteEncode);
				response.getWriter().flush();
				response.getWriter().close();
				byteOutput.close();
				return;
			} catch (IOException e) {
				log.error(LoggerUtil.getStackTrace(e,portalSession));
			} catch (PortalException e) {
				log.error(LoggerUtil.getStackTrace(e,portalSession));
			}
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			return;

		}else if (format.equalsIgnoreCase("pdf")){

		}else if (format.equalsIgnoreCase("csv")){
			if(error){
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				return;
			}else{
				try {
					response.setContentType("text/csv");
					String headerKey = "Content-Disposition";
					OutputStream out = response.getOutputStream();
					ByteArrayOutputStream byteOutput  =  new ByteArrayOutputStream(); 
					processRequestInterface.fetchFileDownload(portalSession, ioMsg, byteOutput, format);
					byteOutput.writeTo(out);
					String csvFileName = "";
					if(CommonUtil.isSet(ioMsg.getFile_name())){
						csvFileName = ioMsg.getFile_name();
					}else{
						csvFileName = CommonUtil.generateId(14)+".csv";
					}
						
					
				    String headerValue = String.format("attachment; filename=\"%s\"",
				                csvFileName);
				    response.setHeader(headerKey, headerValue);

					byteOutput.close();
					response.setStatus(HttpServletResponse.SC_OK);
					out.close();
					return ;
				} catch (IOException e) {
					log.error(LoggerUtil.getStackTrace(e,portalSession));
				} catch (PortalException e) {
					log.error(LoggerUtil.getStackTrace(e,portalSession));
				}	
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				return;
			}
		}
		JSONObject defaultResponse = new JSONObject(); 
		try {
			defaultResponse.put("error_code","7999");
			defaultResponse.put("error_desc","Unable to respond.");
			response.setStatus(HttpServletResponse.SC_OK);
			response.getWriter().write(defaultResponse.toString());
			response.getWriter().flush();
			response.getWriter().close();
		}catch (JSONException e) {
			log.error(LoggerUtil.getStackTrace(e,portalSession));
		} catch (IOException e) {
			log.error(LoggerUtil.getStackTrace(e,portalSession));
		}
	}
	/*	private void respond(PortalSession portalSession, String msgName,String action,String format,
			ProcessDTO ioMsg,ProcessRequestInterface processRequestInterface,
			HttpServletResponse response,Boolean error){
		String responseString=this.prepareResponse(portalSession, msgName, action, format, 
				((ProcessDTO)ioMsg), processRequestInterface,response,error);
		log.info("FORMAT--->" + format);
		if(!(boolean)portalSession.getAttributes().get(resultReturned)){
			try {

			} catch (IOException e) {
				log.error(LoggerUtil.getStackTrace(e));
			}
		}
	}*/
	public PortalSession process(String msgName,String action,String format,
			Object  ioMsg,  HttpServletRequest request, HttpServletResponse response) throws PortalException{

		if (!CommonUtil.isSet(format)){
			format="json";
		}

		PortalSession portalSession=init(request.getSession().getId(),msgName,action);
		/*Initialize Service */
		ProcessRequestInterface processRequestInterface =  getProcessRequestFactory().getService(msgName);
		try {
			((ProcessDTO) ioMsg).initialize(portalSession,request);
			portalSession.getAttributes().put(PortalSession.FORMAT,format);
			
			portalSession.setData(ioMsg);
			log.info(LoggerUtil.getEventMessage(LoggerUtil.START, "", portalSession));

			if (((ProcessDTO)ioMsg).getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)){
				String hashValue=processRequestInterface.getHash(portalSession, (ProcessDTO)ioMsg);
				((ProcessDTO)ioMsg).setHash_input(hashValue);
			}
			processRequestInterface.authorize(portalSession,(ProcessDTO)ioMsg);

			log.info(LoggerUtil.getEventMessage(LoggerUtil.INIT, "", portalSession));
			processRequestInterface.init(portalSession,(ProcessDTO)ioMsg);

			log.info(LoggerUtil.getEventMessage(LoggerUtil.VALIDATE, "", portalSession));
			processRequestInterface.validate(portalSession,(ProcessDTO)ioMsg);

			if (AuditUtil.isVerificationReqdForEvent(portalSession,msgName,action,(ProcessDTO)ioMsg,processRequestInterface)){
				log.info(LoggerUtil.getEventMessage(LoggerUtil.VERIFICATION, "", portalSession));
				if(!CommonUtil.isSet(((ProcessDTO)ioMsg).getResp_code())){
					((ProcessDTO)ioMsg).setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
				}
				if(!CommonUtil.isSet(((ProcessDTO)ioMsg).getResp_msg())){
					((ProcessDTO)ioMsg).setResp_msg(PortalException.getDescription(PortalException.REQUEST_ACCEPTED_FOR_VERIFICATION));
				}	
				respond(portalSession, msgName, action, format, ((ProcessDTO)ioMsg), 
						processRequestInterface,response,false);
				addVerificationRecord(portalSession, msgName,action,(ProcessDTO)ioMsg,ActionConstants.VERIFY_STATUS_PENDING,processRequestInterface);
				portalSession.getAttributes().put(PortalSession.VERIFY, Constants.Y);
				return portalSession;
			}
			portalSession.getAttributes().put(PortalSession.VERIFY, Constants.N);
			
			log.info(LoggerUtil.getEventMessage(LoggerUtil.PROCESS, "", portalSession));
			processRequestInterface.process(portalSession,(ProcessDTO)ioMsg);

			if(!CommonUtil.isSet(((ProcessDTO)ioMsg).getResp_code())){
				((ProcessDTO)ioMsg).setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			}
			if(!CommonUtil.isSet(((ProcessDTO)ioMsg).getResp_msg())){
				((ProcessDTO)ioMsg).setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			}

			log.info(LoggerUtil.getEventMessage(LoggerUtil.COMPLETED, "", portalSession));
			return portalSession;	

		} catch (PortalException e) {
			portalSession.setData(ioMsg);
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			processRequestInterface.setResponseMsg(portalSession,(ProcessDTO)ioMsg, e);

			respond(portalSession, msgName, action, format, ((ProcessDTO)ioMsg), 
					processRequestInterface,response,true);
			addAudit(portalSession, msgName,action,(ProcessDTO)ioMsg,ActionConstants.FAILED,processRequestInterface);
			throw e;
		}
		catch (Exception e){
			portalSession.setData(ioMsg);
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			log.error(LoggerUtil.getEventMessage(LoggerUtil.SYSTEM_ERROR,e.getMessage(), portalSession));
			processRequestInterface.setResponseMsg(portalSession,(ProcessDTO)ioMsg, new PortalException(PortalException.SYSTEM_ERROR));
			respond(portalSession, msgName, action, format, ((ProcessDTO)ioMsg), 
					processRequestInterface,response,true);
			addAudit(portalSession, msgName,action,(ProcessDTO)ioMsg,ActionConstants.FAILED,processRequestInterface);
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}


	}

	
	@SuppressWarnings("unchecked")
	public void postProcess(PortalSession portalSession, String msgName,String action,String format,
			Object  ioMsg,  HttpServletRequest request, HttpServletResponse response) throws PortalException{
		if (format == null){
			format="json";
		}

		/*Initialize Service */
		ProcessRequestInterface processRequestInterface =  getProcessRequestFactory().getService(msgName);
		log.info(LoggerUtil.getEventMessage(LoggerUtil.POST_PROCESS, "", portalSession));
		try {
			processRequestInterface.postProcess(portalSession,(ProcessDTO)ioMsg);
		} catch (PortalException e) {
			portalSession.setData(ioMsg);
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			processRequestInterface.setResponseMsg(portalSession,(ProcessDTO)ioMsg, e);

			respond(portalSession, msgName, action, format, ((ProcessDTO)ioMsg), 
					processRequestInterface,response,true);
			throw e;
		}
		catch (Exception e){
			portalSession.setData(ioMsg);
			log.error(LoggerUtil.getStackTrace(e));
			processRequestInterface.setResponseMsg(portalSession,(ProcessDTO)ioMsg, new PortalException(PortalException.SYSTEM_ERROR));
			respond(portalSession, msgName, action, format, ((ProcessDTO)ioMsg), 
					processRequestInterface,response,true);

			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		if(!CommonUtil.isSet(((ProcessDTO)ioMsg).getResp_code())){
			((ProcessDTO)ioMsg).setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
		}
		if(!CommonUtil.isSet(((ProcessDTO)ioMsg).getResp_msg())){
			((ProcessDTO)ioMsg).setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}
		portalSession.setData(ioMsg);
		log.info(LoggerUtil.getEventMessage(LoggerUtil.COMPLETED, "", portalSession));
		respond(portalSession, msgName, action, format, ((ProcessDTO)ioMsg), 
				processRequestInterface,response,false);

		addAudit(portalSession, msgName,action,(ProcessDTO)ioMsg,ActionConstants.SUCCESS,processRequestInterface);
		asyncAuditLogHandler.verify(portalSession,(CommonRequestDTO)ioMsg,new java.sql.Date(System.currentTimeMillis()));	
	}

	public ProcessFactory getProcessRequestFactory() {
		return processRequestFactory;
	}
	public void setProcessRequestFactory(ProcessFactory processRequestFactory) {
		this.processRequestFactory = processRequestFactory;
	}
	public void reject(ProcessRequestDTO ioMsg, HttpServletRequest request,
			HttpServletResponse response) throws PortalException{
		PortalSession portalSession=init(request.getSession().getId());

		try{
			ioMsg.initialize(portalSession,request);
			portalSession.setData(ioMsg);
			VFT vft=null;
			List <VFT> vfyRequests=AuditUtil.vfyList(portalSession, 'I', ioMsg.getSession_id(), "", "", ioMsg.getInstn_id(), ioMsg.getUser_id(), ActionConstants.VERIFY_STATUS_PENDING, "","", "","","");
			if (vfyRequests == null || vfyRequests.isEmpty()){
				throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			}
			vft=vfyRequests.get(0);
			commonImpl.authorize(portalSession, ioMsg);
			ProcessRequestInterface processRequestInterface =  getProcessRequestFactory().getService(vft.getEvent_id());
			AuditUtil.setVfyDataInSession(portalSession,vft,ioMsg,processRequestInterface);
			asyncAuditLogHandler.reject(portalSession, ioMsg, new java.sql.Date(System.currentTimeMillis()));
			ioMsg.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			ioMsg.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			
			respond(FrameWorkConstants.PROCESS_REQUEST, ActionConstants.VERIFY,ioMsg, response); 
		}
		catch (PortalException e) {
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			commonImpl.setResponseMsg(portalSession, ioMsg, e);
			respond(FrameWorkConstants.PROCESS_REQUEST, ActionConstants.VERIFY,ioMsg, response);
			throw e;
		}
		catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			ioMsg.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			ioMsg.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			respond(FrameWorkConstants.PROCESS_REQUEST, ActionConstants.VERIFY,ioMsg, response);
			throw new PortalException(PortalException.SYSTEM_ERROR);	
		}

		
	}
	public PortalSession verify(ProcessRequestDTO ioMsg,
			HttpServletRequest request, HttpServletResponse response) throws PortalException {
		PortalSession portalSession=init(request.getSession().getId());

		String msgName=null;
		String action=null;
		BatchProcessDTO batchIOMsg = null;
		ArrayList<?>resultSet=null;
		BatchProcessRequestInterface batchProcessRequestInterface=null;

		try{
			ioMsg.initialize(portalSession,request);
			portalSession.setData(ioMsg);
			VFT vft=null;
			List <VFT> vfyRequests=AuditUtil.vfyList(portalSession, 'I', ioMsg.getSession_id(), "", "", ioMsg.getInstn_id(), ioMsg.getUser_id(), ActionConstants.VERIFY_STATUS_PENDING, "","", "","","");
			if (vfyRequests == null || vfyRequests.isEmpty()){
				throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			}
			vft=vfyRequests.get(0);
		
			if (vft.getInstn_id().equals(ioMsg.getInstn_id())&& vft.getUser_id().equals(ioMsg.getUser_id())){
				throw new PortalException(PortalException.INVALID_USER_VERIFY);
			}
			if (vft.getVerify_flg()==ActionConstants.VERIFY_STATUS_REJECTED){
				throw new PortalException(PortalException.REQUEST_IS_REJECTED);
			}
			if (vft.getVerify_flg()==ActionConstants.VERIFY_STATUS_VERIFIED){
				throw new PortalException(PortalException.REQUEST_ALREADY_VERIFIED);
			}
			commonImpl.authorize(portalSession, ioMsg);
			
		
			msgName=vft.getEvent_id();
			
			ProcessRequestInterface processRequestInterface =  getProcessRequestFactory().getService(vft.getEvent_id());
			AuditUtil.setVfyDataInSession(portalSession,vft,ioMsg,processRequestInterface);
			action=(String) portalSession.getAttributes().get(PortalSession.ACTION);
			
			ProcessDTO makerMsg=(ProcessDTO)portalSession.getAttributes().get(PortalSession.MAKER_MSG);
			makerMsg.setResp_code("");
			makerMsg.setResp_msg("");
			//upload logic should not be applied as the context is verification
			log.info(LoggerUtil.getEventMessage(LoggerUtil.START_VERIFY, "", portalSession));
			processRequestInterface.process(portalSession,makerMsg);

			if(!CommonUtil.isSet(makerMsg.getResp_code())){
				makerMsg.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			}
			if(!CommonUtil.isSet(makerMsg.getResp_msg())){
				makerMsg.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			}
			portalSession.getAttributes().put(PortalSession.MAKER_MSG,makerMsg);
			log.info(LoggerUtil.getEventMessage(LoggerUtil.COMPLETED, "", portalSession));
			return portalSession;	
			
		}
		catch (PortalException e) {
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			commonImpl.setResponseMsg(portalSession, ioMsg, e);
			respond(FrameWorkConstants.BATCH_REQUEST, ActionConstants.VERIFY,ioMsg, response);
			throw e;
		}
		catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			ioMsg.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			ioMsg.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			respond(FrameWorkConstants.BATCH_REQUEST, ActionConstants.VERIFY,ioMsg, response);
			throw new PortalException(PortalException.SYSTEM_ERROR);	
		}

		
	}
}
