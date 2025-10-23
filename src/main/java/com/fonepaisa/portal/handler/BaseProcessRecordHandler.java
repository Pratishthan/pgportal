package com.fonepaisa.portal.handler;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.interfaces.DaemonRequestInterface;
@Component
@Transactional
public class BaseProcessRecordHandler {
	static Logger log = Logger.getLogger(BaseProcessRecordHandler.class);
	
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void edit (PortalSession portalSession, String action, BatchProcessRecordDTO batchProcessRec,BatchProcessRequestInterface batchProcessRequestInterface) throws PortalException{
		try{
			if (action.equals(ActionConstants.ADD)){
				batchProcessRequestInterface.addRecord(portalSession, batchProcessRec);	
			}
			else if (action.equals(ActionConstants.MODIFY)){
				batchProcessRequestInterface.modifyRecord(portalSession, batchProcessRec);
			}
			else if (action.equals(ActionConstants.EXECUTE)){
				batchProcessRequestInterface.addRecord(portalSession, batchProcessRec);
			}
		}
		catch(PortalException e){
			batchProcessRec.setResp_code(PortalException.getCode(e.getMessage()));
			batchProcessRec.setResp_msg(PortalException.getDescription(e.getMessage()));
			throw e;
		}
		catch(Exception e){
			batchProcessRec.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			batchProcessRec.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}
	
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void process (PortalSession portalSession, String action, BatchProcessRecordDTO batchProcessRec,BatchProcessRequestInterface batchProcessRequestInterface) throws PortalException{
		try{
			if (action.equals(ActionConstants.PROCESS)){
				batchProcessRequestInterface.processRecord(portalSession, batchProcessRec);
			}
			else if (action.equals(ActionConstants.EXECUTE)){
				batchProcessRequestInterface.processRecord(portalSession, batchProcessRec);
			}
		}
		catch(PortalException e){
			batchProcessRec.setResp_code(PortalException.getCode(e.getMessage()));
			batchProcessRec.setResp_msg(PortalException.getDescription(e.getMessage()));
			throw e;
		}
		catch(Exception e){
			batchProcessRec.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			batchProcessRec.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}

	}
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void process (PortalSession portalSession, BatchProcessRecordDTO batchProcessRec,DaemonRequestInterface daemonRequestInterface) throws PortalException{
		try{
			daemonRequestInterface.processRecord(portalSession, batchProcessRec);
			
		}
		catch(PortalException e){
			batchProcessRec.setResp_code(PortalException.getCode(e.getMessage()));
			batchProcessRec.setResp_msg(PortalException.getDescription(e.getMessage()));
			throw e;
		}
		catch(Exception e){
			batchProcessRec.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			batchProcessRec.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}

	}
}

