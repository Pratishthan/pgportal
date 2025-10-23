package com.fonepaisa.portal.impl.batch;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UploadUtil;
import com.fonepaisa.portal.db.merchleads.EventsDefinition;
import com.fonepaisa.portal.db.merchleads.EvtToTmplt;
import com.fonepaisa.portal.db.merchleads.TemplateMasterTable;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.UploadDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.handler.BaseBatchProcessHandler;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
/*
 * 	
                uiService.archiveExcel(bulk);
                uiService.insertBulkUploadDB(bulk);
                bulk.setResp_code("0000");
                bulk.setResp_msg("Requst bulk upload successful");
  
 * */

public abstract  class BaseUploadImpl extends BaseBatchProcessImpl   implements BatchProcessRequestInterface {

	

	public abstract String getEventId(PortalSession portalSession, UploadDTO ioMsg) throws PortalException;
	
	
	public void init(PortalSession portalSession, BatchProcessDTO ioMsg)
			throws PortalException {
		UploadDTO uploadRequest=(UploadDTO)ioMsg;
		uploadRequest.setEvent_id(this.getEventId(portalSession, uploadRequest));
	}

	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		UploadDTO uploadRequest=(UploadDTO)ioMsg;
		CommonUtil.validateMandatoryInput(uploadRequest.getInstn_id(),TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateNonMandatoryInput(uploadRequest.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		if (CommonUtil.isSet(uploadRequest.getMerchant_id())==false){
			uploadRequest.setMerchant_id(uploadRequest.getInstn_id());
		}
		List<EvtToTmplt> templateList=UploadUtil.getTemplateId(portalSession,uploadRequest.getMerchant_id(),uploadRequest.getEvent_id());
		portalSession.getAttributes().put(BatchConstants.TEMPLATE_DETAILS,templateList.get(0));
		
		List<TemplateMasterTable> tmpltMasterLst = UploadUtil.getTemplateMasterData(portalSession, templateList.get(0).getTmpltId());
		portalSession.getAttributes().put(BatchConstants.TEMPLATE_MASTER_DETAILS,tmpltMasterLst.get(0));
	
		List<EventsDefinition> evtDef = UploadUtil.getEventDefinition(portalSession, templateList.get(0).getEvtId());
		portalSession.getAttributes().put(BatchConstants.EVENT_DEFINITION,evtDef.get(0));
		
		
		return;
	}

	public void validateRequestForModify(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	public void validateRequestForProcess(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	public void validateRequestForExecute(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	public ArrayList<?> fetchResultSet(HttpServletRequest request,PortalSession portalSession,
			BatchProcessDTO ioMsg) {
		String action=(String) portalSession.getAttributes().get(PortalSession.ACTION);
		if (action.equalsIgnoreCase(ActionConstants.PROCESS)){
			/*Fetch records from Database*/
		}
		else {
			/*Fetch records from Upload*/
			
		}
		return null;
	}

	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	public void validateRecordForModify(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	public void modifyRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	public void validateRecordForProcess(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	public void processRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	public String getUploadEventId(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		return null;
	}

	public boolean isSequential(PortalSession portalSession, BatchProcessDTO ioMsg)
			throws PortalException {
		// TODO Auto-generated method stub
		return false;
	}

	public void setResponseMsg(PortalSession portalSession,
			BatchProcessDTO ioMsg, PortalException e) {
		// TODO Auto-generated method stub
		
	}

	
	

}
