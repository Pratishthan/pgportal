package com.fonepaisa.portal.handler;

import java.io.IOException;
import java.util.concurrent.Future;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.FileManager;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ReportHanderUtil;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.InquireResultRecDTO;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.interfaces.DaemonRequestInterface;
import com.fonepaisa.portal.interfaces.ReportInterface;
@Service
public class AsyncProcessRecordHandler {
	static Logger log = Logger.getLogger(AsyncProcessRecordHandler.class);
	@Autowired 
	BaseProcessRecordHandler baseProcessRecordHandler;
	@Autowired 
	BaseValidateRecordHandler baseValidateRecordHandler;

	@Async("AsyncBatchEditTaskExecutor")
	public Future<Boolean> edit (PortalSession portalSession, String action, BatchProcessRecordDTO batchProcessRec,BatchProcessRequestInterface batchProcessRequestInterface){
		try{
			baseProcessRecordHandler.edit(portalSession, action, batchProcessRec, batchProcessRequestInterface);
		}
		catch(PortalException e){
			log.debug("Request was a failure");
			batchProcessRec.set_status_flg(BaseBatchProcessHandler.EDITED_FAILED);
			return new AsyncResult<Boolean>(false);
		}
		catch(Exception e){

			log.debug("Request was a failure");
			log.debug(LoggerUtil.getStackTrace(e, portalSession));
			batchProcessRec.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			batchProcessRec.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			batchProcessRec.set_status_flg(BaseBatchProcessHandler.EDITED_FAILED);
			return new AsyncResult<Boolean>(false);
		}
		log.debug("Request was successful");
		batchProcessRec.set_status_flg(BaseBatchProcessHandler.EDITED_SUCCESSFULLY);
		return new AsyncResult<Boolean>(true);
	}
	@Async("AsyncBatchValidateTaskExecutor")
	public Future<Boolean> validate (PortalSession portalSession, String action, BatchProcessRecordDTO batchProcessRec,BatchProcessRequestInterface batchProcessRequestInterface){
		try{
			baseValidateRecordHandler.validate(portalSession, action, batchProcessRec, batchProcessRequestInterface);

		}
		catch(PortalException e){
			log.debug("Request was a failure");
			batchProcessRec.set_status_flg(BaseBatchProcessHandler.VALIDATION_FAILED);
			return new AsyncResult<Boolean>(false);
		}catch(Exception e){

			log.debug("Request was a failure");
			log.debug(LoggerUtil.getStackTrace(e, portalSession));
			batchProcessRec.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			batchProcessRec.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			batchProcessRec.set_status_flg(BaseBatchProcessHandler.VALIDATION_FAILED);
			return new AsyncResult<Boolean>(false);
		}
		batchProcessRec.set_status_flg(BaseBatchProcessHandler.VALIDATED_SUCCESSFULLY);
		log.debug("Request was successful");
		return new AsyncResult<Boolean>(true);
	}

	@Async("AsyncBatchProcessTaskExecutor")
	public Future<Boolean> process (PortalSession portalSession, String action, BatchProcessRecordDTO batchProcessRec,BatchProcessRequestInterface batchProcessRequestInterface){
		try{
			baseProcessRecordHandler.process(portalSession, action, batchProcessRec, batchProcessRequestInterface);
		}
		catch(PortalException e){
			log.debug("Request was a failure");
			batchProcessRec.set_status_flg(BaseBatchProcessHandler.PROCESS_FAILED);
			return new AsyncResult<Boolean>(false);
		}
		catch(Exception e){

			log.debug("Request was a failure");
			log.debug(LoggerUtil.getStackTrace(e, portalSession));
			batchProcessRec.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			batchProcessRec.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			batchProcessRec.set_status_flg(BaseBatchProcessHandler.PROCESS_FAILED);
			return new AsyncResult<Boolean>(false);
		}
		log.debug("Request was successful");
		batchProcessRec.set_status_flg(BaseBatchProcessHandler.PROCESS_SUCCESSFULLY);
		return new AsyncResult<Boolean>(true);
	}
	@Async("AsyncBatchProcessTaskExecutor")
	public Future<Boolean> process (PortalSession portalSession, BatchProcessRecordDTO batchProcessRec,DaemonRequestInterface daemonRequestInterface){
		try{
			baseProcessRecordHandler.process(portalSession, batchProcessRec, daemonRequestInterface);
		}
		catch(PortalException e){
			log.debug("Request was a failure");
			batchProcessRec.set_status_flg(BaseBatchProcessHandler.PROCESS_FAILED);
			return new AsyncResult<Boolean>(false);
		}
		catch(Exception e){

			log.debug("Request was a failure");
			log.debug(LoggerUtil.getStackTrace(e, portalSession));
			batchProcessRec.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			batchProcessRec.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			batchProcessRec.set_status_flg(BaseBatchProcessHandler.PROCESS_FAILED);
			return new AsyncResult<Boolean>(false);
		}
		log.debug("Request was successful");
		batchProcessRec.set_status_flg(BaseBatchProcessHandler.PROCESS_SUCCESSFULLY);
		return new AsyncResult<Boolean>(true);
	}
	@Async("AsyncBatchEditTaskExecutor")
	public Future<Boolean> prepareRecord(PortalSession fPortalSession,
			InquireResultRecDTO rec ,InquiryRequestDTO fInqMsg, ReportInterface fReportInterface)  {
		boolean consider=fReportInterface.prepareRecord(fPortalSession,rec,fInqMsg);
		if(consider) {
			FileManager fileManager=(FileManager) fPortalSession.getAttributes().get(PortalSession.FILE_MANAGER);
			try {
				fileManager.push(ReportHanderUtil.prepareStringForRecord(fPortalSession,rec));
			} catch (IOException | PortalException e) {
				log.info(LoggerUtil.getStackTrace(e, fPortalSession));
			}
		}
		return new AsyncResult<Boolean>(true);
	}
}

