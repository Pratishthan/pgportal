package com.fonepaisa.portal.handler;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.BatchRequestLogUtil;
import com.fonepaisa.portal.common.BatchUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PdtUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.UploadUtil;
import com.fonepaisa.portal.db.core.BRL;
import com.fonepaisa.portal.dto.BatchCallBackDTO;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.BatchRequestLogDTO;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.factory.BatchProcessRequestFactory;
import com.fonepaisa.portal.impl.CommonImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;


@Component("baseBatchProcessHandler")
@Transactional
public class BaseBatchProcessHandler extends BaseProcessHandler{

	@Autowired
	private BatchProcessRequestFactory batchProcessRequestFactory;
	@Autowired
	AsyncProcessRecordHandler asyncProcessRecordHandler;
	@Autowired
	AsyncBatchLogHandler asyncBatchLogHandler;
	@Autowired
	CommonImpl commonImpl;
	@Autowired
	AsyncBatchProcessHandler asyncBatchProcessHandler;
	@Autowired
	AATMAUtil aatmaUtil;
	
	static Logger log = Logger.getLogger(BaseBatchProcessHandler.class);
	public static final Character TO_BE_VALIDATED='1';
	public static final Character VALIDATED_SUCCESSFULLY='2';
	public static final Character VALIDATION_FAILED='3';
	public static final Character EDITED_SUCCESSFULLY='4';
	public static final Character EDITED_FAILED='5';
	public static final Character PROCESS_SUCCESSFULLY='5';
	public static final Character PROCESS_FAILED='6';
	public static final String FILE_NAME = "file_name";
	public static final String UPLOAD_TIME = "time_of_upload";
	public static final int MAX_RECORDS_FOR_ONLINE_VALIDATION = 5000;
	private  void doBatchValidate(PortalSession portalSession,ArrayList<?>resultSet, String action, 
			BatchProcessDTO batchIOMsg,BatchProcessRequestInterface batchProcessRequestInterface) {
		int total=resultSet.size();
		int succ=0;
		int fail=0;
		
		ArrayList <Future<Boolean>>validResult= new ArrayList<Future<Boolean>>(); 
		Iterator <?> itr = resultSet.iterator();
		int i =0;
		while (itr.hasNext()){
			BatchProcessRecordDTO batchProcessRec=(BatchProcessRecordDTO)itr.next();
			batchProcessRec.set_status_flg(BaseBatchProcessHandler.TO_BE_VALIDATED);
			Future<Boolean>ret=asyncProcessRecordHandler.validate(portalSession,action,batchProcessRec,batchProcessRequestInterface);
			validResult.add(ret);
		}
		BatchUtil.waitForParallelExecution(validResult);
		log.info(CommonUtil.createJsonStrFromObj(validResult));
		Iterator<Future<Boolean>>retItr=validResult.iterator();
		i =0;
		while(retItr.hasNext()){
			i++;
			Future<Boolean>ret=retItr.next();

			try {
				if (ret.get()==true){

					succ++;
				}
				else {
					fail++;
				}
			} catch (InterruptedException | ExecutionException e) {
				fail++;
			}
		}

		batchIOMsg.setRecord_count(total);
		batchIOMsg.setSuccess_count(succ);
		batchIOMsg.setError_count(fail);
		if (succ == total){
			batchIOMsg.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			batchIOMsg.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			batchProcessRequestInterface.setResponseMsg(portalSession,batchIOMsg, null);
		}
		else if (fail == total ){
			batchIOMsg.setResp_code(PortalException.getCode(PortalException.NO_RECORDS_PROCESSED));
			batchIOMsg.setResp_msg(PortalException.getDescription(PortalException.NO_RECORDS_PROCESSED));
		}
		else {
			batchIOMsg.setResp_code(PortalException.getCode(PortalException.PARTIAL_SUCCESSFUL));
			batchIOMsg.setResp_msg(PortalException.getDescription(PortalException.PARTIAL_SUCCESSFUL));
		}
		log.info("VALIDATION COMPLETED ");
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
	private void respond( String msgName,String action,BatchProcessDTO ioMsg, HttpServletResponse response){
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
	public static BatchProcessDTO constructMessage(PortalSession portalSession,String messageString,Class<?> messageClass) throws PortalException{
		ObjectMapper objectMapper= new ObjectMapper();
		objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		BatchProcessDTO reqMsg=null;
		try {
			reqMsg = (BatchProcessDTO) objectMapper.readValue(messageString, messageClass);
		} catch (IOException e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		return reqMsg;
	}

	@SuppressWarnings("unchecked")
	public void process (String msgName, String action,  Object ioMsg,HttpServletRequest request, HttpServletResponse response) throws PortalException{

		BatchProcessRequestInterface batchProcessRequestInterface= this.getBatchProcessRequestFactory().getService(msgName);
		BatchProcessDTO batchIOMsg = (BatchProcessDTO)ioMsg;
		ArrayList<?>resultSet=null;
		if (batchProcessRequestInterface == null){
			batchIOMsg.setResp_code(PortalException.SYSTEM_ERROR);
			batchIOMsg.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			respond( msgName, action, batchIOMsg, response);
			return;
		}

		PortalSession portalSession=init(request.getSession().getId(),msgName,action);

		try {
			batchIOMsg.initialize(portalSession,request);
			portalSession.setData(ioMsg);

			if (request.getContentType() != null && 
					request.getContentType().toLowerCase().indexOf("multipart/form-data") > -1 ) {
				//TODO This is being used in Cashout Batch to restrict number of requests in API call
				portalSession.getAttributes().put(ActionConstants.UPLOAD,true);
			}
			else {
				portalSession.getAttributes().put(ActionConstants.UPLOAD,false);
			}
			log.info(LoggerUtil.getLeanEventMessage(LoggerUtil.START, "", portalSession));

			if (batchIOMsg.getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)){
				if ((boolean)portalSession.getAttributes().get(ActionConstants.UPLOAD)==true){
					String hashValue=batchIOMsg.getId()+"#"+batchIOMsg.getTime()+"#";
					((BatchProcessDTO)ioMsg).setHash_input(hashValue);
					aatmaUtil.authorizeUploadClientMessage(portalSession, (CommonRequestDTO) ioMsg);
					batchIOMsg.setUser_id(Constants.SYSTEM_USER);
				}
				else {
					String hashValue=batchProcessRequestInterface.getHash(portalSession, batchIOMsg);
					((BatchProcessDTO)ioMsg).setHash_input(hashValue);
					batchProcessRequestInterface.authorize(portalSession,batchIOMsg);
				}
			}
			else {
				batchProcessRequestInterface.authorize(portalSession,batchIOMsg);
			}
			log.info(LoggerUtil.getLeanEventMessage(LoggerUtil.INIT, "", portalSession));
			batchProcessRequestInterface.init(portalSession,batchIOMsg);
			log.info(LoggerUtil.getLeanEventMessage(LoggerUtil.VALIDATE, "", portalSession));	


			if (action.equals(ActionConstants.ADD)){
				batchProcessRequestInterface.validateRequestForAdd(portalSession, batchIOMsg);	
			}
			else if (action.equals(ActionConstants.MODIFY)){
				batchProcessRequestInterface.validateRequestForModify(portalSession, batchIOMsg);
			}
			else if (action.equals(ActionConstants.PROCESS)){
				batchProcessRequestInterface.validateRequestForProcess(portalSession, batchIOMsg);
			}
			else if (action.equals(ActionConstants.EXECUTE)){
				batchProcessRequestInterface.validateRequestForExecute(portalSession, batchIOMsg);
			}
			String entityId=batchProcessRequestInterface.fetchEntityFromMsg(request, portalSession, batchIOMsg);

			portalSession.setMetaData(PdtUtil.getBatchProgramMetaData(portalSession, entityId, msgName));
			boolean isUpload=(boolean) portalSession.getAttributes().get(ActionConstants.UPLOAD);
			if(isUpload){
				resultSet=fetchUploadResultSetFromFile(request,portalSession,batchIOMsg,msgName,
						entityId,action,batchProcessRequestInterface);
			}
			else {
				log.debug("TOBEREMOVED: Not an upload");
				resultSet=batchProcessRequestInterface.fetchResultSetFromMsg(request,portalSession,batchIOMsg);	
			}
			if (resultSet == null || resultSet.isEmpty()){
				throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			}
			if((batchIOMsg.getUser_id().equalsIgnoreCase(Constants.SYSTEM_USER))) { 
				BatchCommonUtil.setMakerRequired(portalSession);
			}
			ObjectMapper objectMapper =  new ObjectMapper();
			asyncBatchLogHandler.create(portalSession,BatchConstants.STATUS_POST_FETCH,BatchCommonUtil.isVerificationRequired(portalSession),batchProcessRequestInterface.fetchEntityFromMsg(request, portalSession, batchIOMsg),objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
			
			
			if(resultSet.size()>MAX_RECORDS_FOR_ONLINE_VALIDATION) {
				batchIOMsg.setResp_code(AATMAConstants.RESPONSE_CODE_SUCCESS);
				batchIOMsg.setResp_msg("More than "+MAX_RECORDS_FOR_ONLINE_VALIDATION+" requests, processing in the background.");
				log.debug("TIMER:---async batch validate - invoke");
				asyncBatchProcessHandler.asyncDoWork(portalSession, resultSet, msgName, action, batchIOMsg, batchProcessRequestInterface, asyncBatchLogHandler, asyncBatchProcessHandler, asyncProcessRecordHandler);
				log.debug("TIMER:---async batch validate - invoked");
				log.debug("TIMER:---respond");
				respond( msgName, action, batchIOMsg, response);
				log.debug("TIMER:---responded");
			}else {
				log.debug("TIMER: do batch validate ---start");
				doBatchValidate(portalSession,resultSet,action,batchIOMsg,batchProcessRequestInterface);
				boolean allerrors=false;
				if (batchIOMsg.getError_count()==batchIOMsg.getRecord_count()){
					allerrors=true;
				}
				boolean tobeVerified=false;
				try {
					log.debug("TOBEREMOVED: IS VERIFICATION REQUIRED");
					if (allerrors==false && BatchCommonUtil.isVerificationRequired(portalSession)){
						tobeVerified=true;
					}
					asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_VALIDATE,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
				} catch (JSONException | JsonProcessingException e) {
					log.info(LoggerUtil.getStackTrace(e, portalSession));
				}
				log.debug("TIMER: do batch validate ---end");
				log.debug("TIMER:---respond");
				respond( msgName, action, batchIOMsg, response);
				log.info("TIMER:---responded");
				
				if (allerrors==false && tobeVerified ==false){
					log.debug("TIMER: do batch process ---start");	
					asyncBatchProcessHandler.doBatchProcess(portalSession,resultSet,action,"",batchIOMsg,batchProcessRequestInterface,asyncBatchLogHandler,asyncProcessRecordHandler);
					log.debug("TIMER: do batch process ---end");
				}
				else{
					log.debug("TIMER: do batch process allerrors:"+allerrors+" tobeVerified:"+tobeVerified);	
				}
				
			}
			
		}catch (PortalException e) {
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			batchProcessRequestInterface.setResponseMsg(portalSession,batchIOMsg, e);
			respond( msgName, action, batchIOMsg, response);
			throw e;
		}catch (Exception e) {
			portalSession.setData(batchIOMsg);
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			batchIOMsg.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			batchIOMsg.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			respond( msgName, action, batchIOMsg, response);
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		return;

	}

	private static ArrayList<?> fetchUploadResultSetFromFile(
			HttpServletRequest request, PortalSession portalSession,
			BatchProcessDTO batchIOMsg,String msgName,String entityId,String action, BatchProcessRequestInterface batchProcessRequestInterface) throws PortalException {
		JSONArray requestsArray=UploadUtil.fetchfileContent(request, portalSession,msgName, entityId);
		batchProcessRequestInterface.setResultSetFromArrayToMsg(request, portalSession,batchIOMsg,requestsArray);
		return batchProcessRequestInterface.fetchResultSetFromMsg(request, portalSession, batchIOMsg);
	}

	public BatchProcessRequestFactory getBatchProcessRequestFactory() {
		return batchProcessRequestFactory;
	}

	public void setBatchProcessRequestFactory(BatchProcessRequestFactory batchProcessRequestFactory) {
		this.batchProcessRequestFactory = batchProcessRequestFactory;
	}

	public void verify(BatchRequestLogDTO ioMsg, HttpServletRequest request,
			HttpServletResponse response) throws PortalException {
		PortalSession portalSession=init(request.getSession().getId());

		String msgName=null;
		String action=null;
		BatchProcessDTO batchIOMsg = null;
		ArrayList<?>resultSet=null;
		BatchProcessRequestInterface batchProcessRequestInterface=null;

		try{
			ioMsg.initialize(portalSession,request);
			portalSession.setData(ioMsg);
			BRL brl=null;
			List <BRL> batchRequests=BatchRequestLogUtil.list(portalSession, null, ioMsg.getSession_id(), null, null,null, null, null, null, null, null, null, null,null,null,null);

			if (batchRequests == null || batchRequests.isEmpty()){
				throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			}

			brl=batchRequests.get(0);
			if (brl.getInstn_id().equals(ioMsg.getInstn_id())&&((brl.getUser_id()!=null)&& brl.getUser_id().equals(ioMsg.getUser_id()))){
				throw new PortalException(PortalException.INVALID_USER_VERIFY);
			}
			if (brl.getVerify_flg()==ActionConstants.VERIFY_STATUS_REJECTED){
				throw new PortalException(PortalException.REQUEST_IS_REJECTED);
			}
			if (brl.getVerify_flg()==ActionConstants.VERIFY_STATUS_VERIFIED){
				throw new PortalException(PortalException.REQUEST_ALREADY_VERIFIED);
			}

			commonImpl.authorize(portalSession, ioMsg);

			msgName=brl.getEvent_id();
			Character actionFlg=brl.getAction_flg();
			if (actionFlg == BatchConstants.ACTION_ADD){
				action=ActionConstants.ADD;
			}
			else if (actionFlg == BatchConstants.ACTION_EXECUTE){
				action=ActionConstants.EXECUTE;
			}
			else if (actionFlg == BatchConstants.ACTION_PROCESS){
				action=ActionConstants.PROCESS;
			}
			else if (actionFlg == BatchConstants.ACTION_MODIFY){
				action=ActionConstants.MODIFY;
			}
			batchProcessRequestInterface= this.getBatchProcessRequestFactory().getService(msgName);
			String messageString=BatchRequestLogUtil.getMessageStringForVerify(portalSession,brl);
			batchIOMsg=BaseBatchProcessHandler.constructMessage(portalSession, messageString, batchProcessRequestInterface.getMetaInfo(portalSession).getMessageClass());
			String entityId=batchProcessRequestInterface.fetchEntityFromMsg(request, portalSession, batchIOMsg);
			portalSession.setMetaData(PdtUtil.getBatchProgramMetaData(portalSession, entityId, msgName));
			asyncBatchLogHandler.verify(portalSession, ioMsg.getSession_id(), ioMsg, new java.sql.Date(System.currentTimeMillis()));	
			ioMsg.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			ioMsg.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			respond(FrameWorkConstants.BATCH_REQUEST, ActionConstants.VERIFY,ioMsg, response);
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

		portalSession.storeObject(PortalSession.POST_VERIFICATION_STEP, true);
		//batchIOMsg.initialize(portalSession,request); Should not get initialized as the record should get processed as the maker.
		portalSession.reset(msgName,action);        //portal , original action needs to get set 
		portalSession.setData(batchIOMsg);
		//upload logic should not be applied as the context is verification
		log.info(LoggerUtil.getLeanEventMessage(LoggerUtil.START_VERIFY, "", portalSession));
		//no initialization or verification authorization needed as it is in verification mode
		//no validation will be done, the results of the validation is already set.  
		resultSet=batchProcessRequestInterface.fetchResultSetFromMsg(request,portalSession, batchIOMsg);
		if (resultSet == null || resultSet.isEmpty()){
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		asyncBatchProcessHandler.doBatchProcess(portalSession,resultSet,action,"",batchIOMsg,batchProcessRequestInterface,asyncBatchLogHandler,asyncProcessRecordHandler);
		return;
	}

	public void reject(BatchRequestLogDTO ioMsg, HttpServletRequest request,
			HttpServletResponse response) throws PortalException{
		PortalSession portalSession=init(request.getSession().getId());

		try{
			ioMsg.initialize(portalSession,request);
			portalSession.setData(ioMsg);

			BRL brl=null;
			List <BRL> batchRequests=BatchRequestLogUtil.list(portalSession, 'I', ioMsg.getSession_id(), "", "", ioMsg.getInstn_id(),ioMsg.getUser_id(),null, ActionConstants.VERIFY_STATUS_PENDING,"", "", "","","",null,null);
			if (batchRequests == null || batchRequests.isEmpty()){
				throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			}
			brl=batchRequests.get(0);
			commonImpl.authorize(portalSession, ioMsg);
			asyncBatchLogHandler.reject(portalSession, brl.getSession_id(), ioMsg, new java.sql.Date(System.currentTimeMillis()));
			ioMsg.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			ioMsg.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			respond(FrameWorkConstants.BATCH_REQUEST, ActionConstants.VERIFY,ioMsg, response);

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
	public void continueProcess(
			HttpServletRequest request, HttpServletResponse response) throws PortalException {
		PortalSession portalSession=init(request.getSession().getId());

		String msgName=null;
		String action=null;
		BatchProcessDTO batchIOMsg = null;
		ArrayList<?>resultSet=null;
		BatchProcessRequestInterface batchProcessRequestInterface=null;
		BatchCallBackDTO ioMsg= new BatchCallBackDTO();
		try{

			StringBuilder buffer = new StringBuilder();
			BufferedReader reader = request.getReader();
			String line;
			JSONParser jsonParser = new JSONParser();
			while ((line = reader.readLine()) != null) {
				buffer.append(line);
			}
			String requestString = buffer.toString();
			JSONArray requestJsonArray = (JSONArray) jsonParser.parse(requestString);
			JSONObject requestJson= (JSONObject) requestJsonArray.get(1);

			ioMsg.setBatch_id((String) requestJson.get("batch_id"));
			ioMsg.setSession_id((String) requestJson.get("session_id"));
			ioMsg.setCallback_action((String) requestJson.get("callback_action"));
			requestJson.put("response_code", "0000");
			requestJson.put("response_msg", "Request accepted successfully");
			ioMsg.initialize(portalSession,request);
			portalSession.setData(ioMsg);
			BRL brl=null;
			List <BRL> batchRequests=BatchRequestLogUtil.list(portalSession, null, ioMsg.getSession_id(), null, null,null, null, null, null, null, null, null, null,null,null,null);
			
			if (batchRequests == null || batchRequests.isEmpty()){
				throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			}

			brl=batchRequests.get(0);
			portalSession.getAttributes().put(PortalSession.LOG_SESSION,brl.getSession_id());

			msgName=brl.getEvent_id();
			batchProcessRequestInterface= this.getBatchProcessRequestFactory().getService(msgName);
			String messageString=BatchRequestLogUtil.getMessageStringForBatchRecord(portalSession,brl);
			batchIOMsg=BaseBatchProcessHandler.constructMessage(portalSession, messageString, batchProcessRequestInterface.getMetaInfo(portalSession).getMessageClass());
			String responseString=requestJsonArray.toJSONString();
			response.setStatus(HttpServletResponse.SC_OK);
			response.setContentType(MediaType.APPLICATION_JSON_UTF8_VALUE);
			response.getWriter().write(responseString);
			response.getWriter().flush();
			response.getWriter().close();
			
			
			if(brl.getAction_flg()==BatchConstants.ACTION_PROCESS) {
				action=ActionConstants.PROCESS;
			}
			else if(brl.getAction_flg()==BatchConstants.ACTION_MODIFY) {
				action=ActionConstants.MODIFY;
			}
			else if(brl.getAction_flg()==BatchConstants.ACTION_ADD) {
				action=ActionConstants.ADD;
			}
		}
		catch (PortalException e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
		}
		catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
		}
		//batchIOMsg.initialize(portalSession,request); Should not get initialized as the record should get processed as the maker.
		portalSession.reset(msgName,action);        //portal , original action needs to get set 
		portalSession.setData(batchIOMsg);
		//upload logic should not be applied as the context is verification
		log.info(LoggerUtil.getLeanEventMessage(LoggerUtil.START, "", portalSession));
		//no initialization or verification authorization needed as it is in verification mode
		//no validation will be done, the results of the validation is already set.  
		resultSet=batchProcessRequestInterface.fetchResultSetFromMsg(request,portalSession, batchIOMsg);
		if (resultSet == null || resultSet.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		String entityId=batchProcessRequestInterface.fetchEntityFromMsg(request, portalSession, batchIOMsg);
		portalSession.setMetaData(PdtUtil.getBatchProgramMetaData(portalSession, entityId, msgName));
		asyncBatchProcessHandler.doBatchContinueProcess(portalSession,resultSet,ioMsg.getCallback_action(),batchIOMsg,batchProcessRequestInterface,asyncBatchLogHandler,asyncProcessRecordHandler);
		return;


	}

	public BatchRequestLogDTO updateChecker(BatchRequestLogDTO ioMsg, HttpServletRequest request,
			HttpServletResponse response) {
		PortalSession portalSession=init(request.getSession().getId());

		String msgName=null;
		String action=null;
		BatchProcessDTO batchIOMsg = null;
		BatchProcessRequestInterface batchProcessRequestInterface=null;
		try{
			ioMsg.initialize(portalSession,request);
			portalSession.setData(ioMsg);
			BRL brl=null;
			List <BRL> batchRequests=BatchRequestLogUtil.list(portalSession, null, ioMsg.getSession_id(), null, null,null, null, null, ActionConstants.MAKER_STATUS_NEEDED, null, null, null, null,null,null,null	);
			
			if (batchRequests == null || batchRequests.isEmpty()){
				throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			}
			commonImpl.authorize(portalSession, ioMsg);
			brl=batchRequests.get(0);
			portalSession.getAttributes().put(PortalSession.LOG_SESSION,brl.getSession_id());
			msgName=brl.getEvent_id();
			batchProcessRequestInterface= this.getBatchProcessRequestFactory().getService(msgName);
			String messageString=BatchRequestLogUtil.getMessageStringForBatchRecord(portalSession,brl);
			batchIOMsg=BaseBatchProcessHandler.constructMessage(portalSession, messageString, batchProcessRequestInterface.getMetaInfo(portalSession).getMessageClass());
			batchIOMsg.initialize(portalSession,request); //Should  get initialized as the record should get processed as the current user.
			portalSession.reset(msgName,action);        //portal , original action needs to get set 
			portalSession.setData(batchIOMsg);
			log.info(LoggerUtil.getLeanEventMessage(LoggerUtil.START, "", portalSession));
			asyncBatchLogHandler.updateMaker(portalSession, (String) portalSession.getAttributes().get(PortalSession.LOG_SESSION), ioMsg,new java.sql.Date(System.currentTimeMillis()));
			
		}
		catch (PortalException e) {
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			commonImpl.setResponseMsg(portalSession, ioMsg, e);
		}
		catch(Exception e){
			ioMsg.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			ioMsg.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			log.error(LoggerUtil.getStackTrace(e, portalSession));
		}
		return ioMsg;
	}

}
