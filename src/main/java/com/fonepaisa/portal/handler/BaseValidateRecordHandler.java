package com.fonepaisa.portal.handler;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
@Component
@Transactional(readOnly = true)
public class BaseValidateRecordHandler {
	static Logger log = Logger.getLogger(BaseValidateRecordHandler.class);
	
	public void validate (PortalSession portalSession, String action, BatchProcessRecordDTO batchProcessRec,BatchProcessRequestInterface batchProcessRequestInterface) throws PortalException{
		try{
			if (action.equals(ActionConstants.ADD)){
				batchProcessRequestInterface.validateRecordForAdd(portalSession, batchProcessRec);	
			}
			else if (action.equals(ActionConstants.MODIFY)){
				batchProcessRequestInterface.validateRecordForModify(portalSession, batchProcessRec);
			}
			else if (action.equals(ActionConstants.PROCESS)){
				batchProcessRequestInterface.validateRecordForProcess(portalSession, batchProcessRec);
			}
			else if (action.equals(ActionConstants.EXECUTE)){
				batchProcessRequestInterface.validateRecordForAdd(portalSession, batchProcessRec);
			}
			batchProcessRec.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			batchProcessRec.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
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

