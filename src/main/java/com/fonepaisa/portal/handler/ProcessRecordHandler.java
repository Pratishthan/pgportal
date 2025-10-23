package com.fonepaisa.portal.handler;

import java.util.concurrent.Future;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.interfaces.DaemonRequestInterface;
@Service
public class ProcessRecordHandler {
	static Logger log = Logger.getLogger(ProcessRecordHandler.class);
	@Autowired 
	BaseProcessRecordHandler baseProcessRecordHandler;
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
}

