package com.fonepaisa.portal.handler;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.BatchUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.interfaces.DaemonRequestInterface;
@Configuration
@EnableAsync
@Component
@Transactional
public class AsyncBatchProcessHandler {
	static Logger log = Logger.getLogger(AsyncBatchProcessHandler.class);
	@Autowired
	ProcessRecordHandler processRecordHandler;
	private static void doBatchValidate(PortalSession portalSession,ArrayList<?>resultSet, String action, 
			BatchProcessDTO batchIOMsg,BatchProcessRequestInterface batchProcessRequestInterface,
			AsyncProcessRecordHandler asyncProcessRecordHandler) {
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


	private void updateErrorToMsg(ArrayList<BatchProcessRecordDTO> resultSet,
			Character statusChk, String error) {
		for (BatchProcessRecordDTO rec : resultSet){
			if (CommonUtil.hasError(rec)){
				continue;
			}
			if (statusChk == BatchConstants.STATUS_POST_EDIT){
				rec.set_status_flg(BaseBatchProcessHandler.EDITED_FAILED);
				rec.setResp_code(PortalException.getCode(error));
				rec.setResp_msg(PortalException.getDescription(error));
			}
			else if (statusChk == BatchConstants.STATUS_POST_PROCESS){
				rec.set_status_flg(BaseBatchProcessHandler.PROCESS_FAILED);
				rec.setResp_code(PortalException.getCode(error));
				rec.setResp_msg(PortalException.getDescription(error));
			}
		}
		return;
	}
	private void applyStatsToMsg(BatchProcessDTO batchIOMsg,
			ArrayList<BatchProcessRecordDTO> resultSet, Character statusChk) {
		int total=resultSet.size();
		int succ=0;
		int fail=0;
		for (BatchProcessRecordDTO rec : resultSet){
			if (statusChk == BatchConstants.STATUS_POST_EDIT){
				if (rec.get_status_flg()==BaseBatchProcessHandler.EDITED_SUCCESSFULLY){
					succ++;
				}
			}
			else if (statusChk == BatchConstants.STATUS_POST_PROCESS){
				if (rec.get_status_flg()==BaseBatchProcessHandler.PROCESS_SUCCESSFULLY){
					succ++;
				}
			}
		}
		fail=total-succ;
		batchIOMsg.setRecord_count(total);
		batchIOMsg.setError_count(fail);
		batchIOMsg.setSuccess_count(succ);

		return;
	}

	private static boolean isRecordEditInScope(String action) {
		if (action.equalsIgnoreCase(ActionConstants.ADD)){
			return true;
		}
		if (action.equalsIgnoreCase(ActionConstants.MODIFY)){
			return true;
		}
		if (action.equalsIgnoreCase(ActionConstants.EXECUTE)){
			return true;
		}
		return false;
	}

	private static boolean isProcessingInScope(String action) {
		if (action.equalsIgnoreCase(ActionConstants.PROCESS)){
			return true;
		}
		if (action.equalsIgnoreCase(ActionConstants.EXECUTE)){
			return true;
		}
		return false;
	}
	@Async("SyncTaskExecutor")
	public void doBatchProcess(PortalSession portalSession,ArrayList<?>resultSet, String action,
			String subAction,BatchProcessDTO batchIOMsg,BatchProcessRequestInterface batchProcessRequestInterface , AsyncBatchLogHandler asyncBatchLogHandler, AsyncProcessRecordHandler asyncProcessRecordHandler ) {
		try{

			if (resultSet == null || resultSet.isEmpty()){
				throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			}
			
			ObjectMapper objectMapper =  new ObjectMapper();
			if (batchProcessRequestInterface.getMetaInfo(portalSession).isSequential()){

				Iterator <?> itr = resultSet.iterator();
				if (AsyncBatchProcessHandler.isRecordEditInScope(action)){
					if (AsyncBatchProcessHandler.isOnlyPostActionInScope(action,subAction)==false ) {
						try{
							if (action.equals(ActionConstants.ADD)||action.equalsIgnoreCase(ActionConstants.EXECUTE)){
								batchProcessRequestInterface.preAddRequest(portalSession,batchIOMsg);	
							}
							else if (action.equals(ActionConstants.MODIFY)){
								batchProcessRequestInterface.preModifyRequest(portalSession,batchIOMsg);
							}
						}
						catch(PortalException e){
							updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT,e.getMessage());
							applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT);
							asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_EDIT,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
							throw e;
						}
						catch(Exception e){
							updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT,PortalException.SYSTEM_ERROR);
							applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT);
							asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_EDIT,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
							throw e;
						}
						while (itr.hasNext()){
							BatchProcessRecordDTO batchProcessRec=(BatchProcessRecordDTO)itr.next();
							if (CommonUtil.hasError(batchProcessRec)) {
								continue;
							}
							processRecordHandler.edit(portalSession, action, batchProcessRec, batchProcessRequestInterface);
						}
					}
					try{
						if (action.equals(ActionConstants.ADD) || action.equalsIgnoreCase(ActionConstants.EXECUTE)){
							batchProcessRequestInterface.postAddRequest(portalSession,batchIOMsg);	
						}
						else if (action.equals(ActionConstants.MODIFY)){
							batchProcessRequestInterface.postModifyRequest(portalSession,batchIOMsg);
						}
					}
					catch(PortalException e){
						updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT,e.getMessage());
						applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT);
						asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_EDIT,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
						throw e;
					}
					catch(Exception e){
						updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT,PortalException.SYSTEM_ERROR);
						applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT);
						asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_EDIT,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
						throw e;
					}
					try {
						applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT);
						asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_EDIT,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
					} catch (JSONException | JsonProcessingException e) {
						log.info(LoggerUtil.getStackTrace(e, portalSession));
						return;
					}
				}

				if (AsyncBatchProcessHandler.isProcessingInScope(action)){

					if (AsyncBatchProcessHandler.isOnlyPostActionInScope(action, subAction)==false){
						try{
							batchProcessRequestInterface.preProcessRequest(portalSession,batchIOMsg);

						}
						catch(PortalException e){
							updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS,e.getMessage());
							applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS);
							asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_PROCESS,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
							throw e;
						}
						catch(Exception e){
							updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS,PortalException.SYSTEM_ERROR);
							applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS);
							asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_PROCESS,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
							throw e;
						}
						while (itr.hasNext()){
							BatchProcessRecordDTO batchProcessRec=(BatchProcessRecordDTO)itr.next();
							if (CommonUtil.hasError(batchProcessRec)){
								continue;
							}
							processRecordHandler.process(portalSession, action, batchProcessRec, batchProcessRequestInterface);
						}

					}
					try{	
						batchProcessRequestInterface.postProcessRequest(portalSession,batchIOMsg);

					}
					catch(PortalException e){
						updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS,e.getMessage());
						applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS);
						asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_PROCESS,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
						throw e;
					}
					catch(Exception e){
						updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS,PortalException.SYSTEM_ERROR);
						applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS);
						asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_PROCESS,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
						throw e;
					}
					try {

						applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS);
						asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_PROCESS,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
					} catch (JSONException | JsonProcessingException e) {
						log.info(LoggerUtil.getStackTrace(e, portalSession));
						return;
					}
				}
			}
			else {
				if (AsyncBatchProcessHandler.isRecordEditInScope(action)){

					if (AsyncBatchProcessHandler.isOnlyPostActionInScope(action, subAction)==false){
						try{	
							if (action.equals(ActionConstants.ADD)||action.equals(ActionConstants.EXECUTE)){
								batchProcessRequestInterface.preAddRequest(portalSession,batchIOMsg);	
							}
							else if (action.equals(ActionConstants.MODIFY)){
								batchProcessRequestInterface.preModifyRequest(portalSession,batchIOMsg);
							}
						}
						catch(PortalException e){
							updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT,e.getMessage());
							applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT);
							asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_EDIT,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
							throw e;
						}
						catch(Exception e){
							updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT,PortalException.SYSTEM_ERROR);
							applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT);
							asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_EDIT,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
							throw e;
						}
						ArrayList <Future<Boolean>>validResult= new ArrayList<Future<Boolean>>();
						/*Parallel Logic */
						Iterator <?> itr = resultSet.iterator();
						while (itr.hasNext()){
							BatchProcessRecordDTO batchProcessRec=(BatchProcessRecordDTO)itr.next();
							if (CommonUtil.hasError(batchProcessRec)){
								continue;
							}
							Future<Boolean>ret=asyncProcessRecordHandler.edit(portalSession,action,batchProcessRec,batchProcessRequestInterface);
							validResult.add(ret);
						}
						BatchUtil.waitForParallelExecution(validResult);
					}

					try{
						if (action.equals(ActionConstants.ADD) || action.equalsIgnoreCase(ActionConstants.EXECUTE)){
							batchProcessRequestInterface.postAddRequest(portalSession,batchIOMsg);	
						}
						else if (action.equals(ActionConstants.MODIFY)){
							batchProcessRequestInterface.postModifyRequest(portalSession,batchIOMsg);
						}
					}
					catch(PortalException e){
						updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT,e.getMessage());
						applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT);
						asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_EDIT,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
						throw e;
					}
					catch(Exception e){
						updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT,PortalException.SYSTEM_ERROR);
						applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT);
						asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_EDIT,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
						throw e;
					}
					try {
						applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_EDIT);
						asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_EDIT,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
					} catch (JSONException | JsonProcessingException e) {
						log.info(LoggerUtil.getStackTrace(e, portalSession));
						return;
					}
				}

				if (AsyncBatchProcessHandler.isProcessingInScope(action)){

					if (AsyncBatchProcessHandler.isOnlyPostActionInScope(action, subAction)==false){

						try{
							batchProcessRequestInterface.preProcessRequest(portalSession,batchIOMsg);

						}
						catch(PortalException e){
							updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS,e.getMessage());
							applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS);
							asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_PROCESS,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
							throw e;
						}
						catch(Exception e){
							updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS,PortalException.SYSTEM_ERROR);
							applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS);
							asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_PROCESS,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
							throw e;
						}

						ArrayList <Future<Boolean>>validResult= new ArrayList<Future<Boolean>>();
						/*Parallel Logic */
						Iterator <?> itr = resultSet.iterator();
						while (itr.hasNext()){
							BatchProcessRecordDTO batchProcessRec=(BatchProcessRecordDTO)itr.next();
							if (CommonUtil.hasError(batchProcessRec)){
								continue;
							}
							Future<Boolean>ret=asyncProcessRecordHandler.process(portalSession,action,batchProcessRec,batchProcessRequestInterface);
							validResult.add(ret);

						}
						BatchUtil.waitForParallelExecution(validResult);

					}
					try{
						batchProcessRequestInterface.postProcessRequest(portalSession,batchIOMsg);

					}
					catch(PortalException e){
						updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS,e.getMessage());
						applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS);
						asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_PROCESS,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
						throw e;
					}
					catch(Exception e){
						updateErrorToMsg((ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS,PortalException.SYSTEM_ERROR);
						applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS);
						asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_PROCESS,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
						throw e;
					}
					try {
						applyStatsToMsg(batchIOMsg,(ArrayList<BatchProcessRecordDTO>) resultSet,BatchConstants.STATUS_POST_PROCESS);
						asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_PROCESS,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
					} catch (JSONException | JsonProcessingException e) {
						log.info(LoggerUtil.getStackTrace(e, portalSession));
						return;
					}
				}

				log.info(LoggerUtil.getLeanEventMessage(LoggerUtil.PROCESS, "", portalSession));	
			}
		}
		catch (PortalException e) {
			portalSession.setData(batchIOMsg);
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			batchProcessRequestInterface.setResponseMsg(portalSession,batchIOMsg, e);
		}
		catch (Exception e) {
			e.printStackTrace();
			portalSession.setData(batchIOMsg);
			log.error(LoggerUtil.getLeanEventMessage(LoggerUtil.SYSTEM_ERROR,e.getMessage(), portalSession));
			batchIOMsg.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			batchIOMsg.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
		}
		return;
	}
	private static boolean isOnlyPostActionInScope(String action, String subAction) {
		if (action.equalsIgnoreCase(ActionConstants.ADD)){
			if (subAction != null && subAction.equalsIgnoreCase(BatchConstants.CALLBACK_ACTION_POST_ADD)){
				return true;
			}
			
		}
		else if (action.equalsIgnoreCase(ActionConstants.MODIFY)){
			if (subAction != null && subAction.equalsIgnoreCase(BatchConstants.CALLBACK_ACTION_POST_MODIFY)){
				return true;
			}
			
		}
		else if (action.equalsIgnoreCase(ActionConstants.PROCESS)){
			if (subAction != null && subAction.equalsIgnoreCase(BatchConstants.CALLBACK_ACTION_POST_PROCESS)){
				return true;
			}
			
		}
		return false;
	}
	
	@Async("SyncTaskExecutor")
	public void asyncDoWork(PortalSession portalSession, ArrayList<?> resultSet,String msgName, String action,  BatchProcessDTO batchIOMsg,
			BatchProcessRequestInterface batchProcessRequestInterface, AsyncBatchLogHandler asyncBatchLogHandler, AsyncBatchProcessHandler asyncBatchProcessHandler,
			AsyncProcessRecordHandler asyncProcessRecordHandler) {
		doBatchValidate(portalSession,resultSet,action,batchIOMsg,batchProcessRequestInterface, asyncProcessRecordHandler);
		boolean allerrors=false;
		if (batchIOMsg.getError_count()==batchIOMsg.getRecord_count()){
			allerrors=true;
		}
		boolean tobeVerified=false;
		try {
			ObjectMapper objectMapper =  new ObjectMapper();
			if (allerrors==false && BatchCommonUtil.isVerificationRequired(portalSession)){
				tobeVerified=true;
			}
			
			asyncBatchLogHandler.updateStatus(portalSession,BatchConstants.STATUS_POST_VALIDATE,objectMapper.writeValueAsString(batchIOMsg),new java.sql.Date(System.currentTimeMillis()));
		} catch (JSONException | JsonProcessingException e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
			return;
		}
		if (allerrors==true){
			return;
		}
		
		if (tobeVerified){
			return;
		}
		asyncBatchProcessHandler.doBatchProcess(portalSession,resultSet,action,"",batchIOMsg,batchProcessRequestInterface,asyncBatchLogHandler,asyncProcessRecordHandler);
		return;
	}

	public void doBatchContinueProcess(PortalSession portalSession,
			ArrayList<?> resultSet, String callBackAction, BatchProcessDTO batchIOMsg,
			BatchProcessRequestInterface batchProcessRequestInterface,
			AsyncBatchLogHandler asyncBatchLogHandler,
			AsyncProcessRecordHandler asyncProcessRecordHandler) throws PortalException {
		String action=null;
		if (callBackAction.equalsIgnoreCase(BatchConstants.CALLBACK_ACTION_POST_ADD)||callBackAction.equalsIgnoreCase(BatchConstants.CALLBACK_ACTION_PRE_ADD)){
			action=ActionConstants.ADD;
		}
		else if (callBackAction.equalsIgnoreCase(BatchConstants.CALLBACK_ACTION_POST_MODIFY)||callBackAction.equalsIgnoreCase(BatchConstants.CALLBACK_ACTION_PRE_MODIFY)){
			action=ActionConstants.MODIFY;
		}
		else if (callBackAction.equalsIgnoreCase(BatchConstants.CALLBACK_ACTION_POST_PROCESS)||callBackAction.equalsIgnoreCase(BatchConstants.CALLBACK_ACTION_PRE_PROCESS)){
			action=ActionConstants.PROCESS;
		}
		else {
			throw new PortalException(PortalException.SYSTEM_ERROR);	
		}
		portalSession.getAttributes().put(PortalSession.ACTION,action);
		doBatchProcess(portalSession,resultSet,action,callBackAction,batchIOMsg,batchProcessRequestInterface,asyncBatchLogHandler,asyncProcessRecordHandler );
		return;
	}
	@Async("SyncTaskExecutor")
	public void doDaemonProcess(PortalSession portalSession,ArrayList<?>resultSet, BatchProcessDTO batchIOMsg,DaemonRequestInterface daemonRequestInterface , AsyncProcessRecordHandler asyncProcessRecordHandler ) {
		try{

			if (resultSet == null || resultSet.isEmpty()){
				throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			}
			ObjectMapper objectMapper =  new ObjectMapper();
			if (daemonRequestInterface.getMetaInfo(portalSession).isSequential()){

				Iterator <?> itr = resultSet.iterator();
				try{
					daemonRequestInterface.preProcessRequest(portalSession,batchIOMsg);

				}
				catch(PortalException e){
					log.info(LoggerUtil.getStackTrace(e, portalSession));
					throw e;
				}
				catch(Exception e){
					log.info(LoggerUtil.getStackTrace(e, portalSession));
					throw e;
				}
				while (itr.hasNext()){
					BatchProcessRecordDTO batchProcessRec=(BatchProcessRecordDTO)itr.next();
					if (CommonUtil.hasError(batchProcessRec)){
						continue;
					}
					processRecordHandler.process(portalSession, batchProcessRec, daemonRequestInterface);
				}

				try{	
					daemonRequestInterface.postProcessRequest(portalSession,batchIOMsg);

				}
				catch(PortalException e){
					log.info(LoggerUtil.getStackTrace(e, portalSession));
					throw e;
				}
				catch(Exception e){
					log.info(LoggerUtil.getStackTrace(e, portalSession));
					throw e;
				}
			}
			else {
				try{
					daemonRequestInterface.preProcessRequest(portalSession,batchIOMsg);

				}
				catch(PortalException e){
					log.info(LoggerUtil.getStackTrace(e, portalSession));
					throw e;
				}
				catch(Exception e){
					log.info(LoggerUtil.getStackTrace(e, portalSession));
					throw e;
				}

				ArrayList <Future<Boolean>>validResult= new ArrayList<Future<Boolean>>();
				/*Parallel Logic */
				Iterator <?> itr = resultSet.iterator();
				while (itr.hasNext()){
					BatchProcessRecordDTO batchProcessRec=(BatchProcessRecordDTO)itr.next();
					if (CommonUtil.hasError(batchProcessRec)){
						continue;
					}
					Future<Boolean>ret=asyncProcessRecordHandler.process(portalSession,batchProcessRec,daemonRequestInterface);
					validResult.add(ret);
				}
				BatchUtil.waitForParallelExecution(validResult);

				try{
					daemonRequestInterface.postProcessRequest(portalSession,batchIOMsg);

				}
				catch(PortalException e){
					log.info(LoggerUtil.getStackTrace(e, portalSession));
					throw e;
				}
				catch(Exception e){
					log.info(LoggerUtil.getStackTrace(e, portalSession));
					throw e;
				}
				log.info(LoggerUtil.getLeanEventMessage(LoggerUtil.PROCESS, "", portalSession));	
			}
		}
		catch (PortalException e) {
			portalSession.setData(batchIOMsg);
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			daemonRequestInterface.setResponseMsg(portalSession,batchIOMsg, e);
		}
		catch (Exception e) {
			e.printStackTrace();
			portalSession.setData(batchIOMsg);
			log.error(LoggerUtil.getLeanEventMessage(LoggerUtil.SYSTEM_ERROR,e.getMessage(), portalSession));
			batchIOMsg.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			batchIOMsg.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
		}
		return;
	}
}
