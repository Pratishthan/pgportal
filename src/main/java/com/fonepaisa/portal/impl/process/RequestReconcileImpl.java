package com.fonepaisa.portal.impl.process;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.fpportal.dto.CommonDTO;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.BatchRequestLogUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.RequestReconcileDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;
@Component
public class RequestReconcileImpl extends ProcessImpl implements ProcessRequestInterface{
	static Logger log = Logger.getLogger(RequestReconcileImpl.class.getName());
	@Autowired
	AATMAUtil aatmaUtil;
	@Override
	public String getType() {
		return ProcessRequestConstants.REQUEST_RECONCILE;
	}
	@Override
	public void authorize(PortalSession portalSession, ProcessDTO processDto) throws PortalException {
		aatmaUtil.authorizeUploadClientMessage(portalSession,(CommonRequestDTO)processDto);
		return; 
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		RequestReconcileDTO reqMsg=(RequestReconcileDTO) ioMsg; 
		
		if(false == CommonUtil.isSet(ioMsg.getId())){
			ioMsg.setId(ioMsg.getInstn_id());
		}
		if(false== CommonUtil.isSet(ioMsg.getId())){
			throw new PortalException(PortalException.ID_MANDATORY);
		}
		if(false== CommonUtil.isSet(ioMsg.getId())){
			throw new PortalException(PortalException.ID_MANDATORY);
		}
		if(false == reqMsg.getType().equalsIgnoreCase(UploadConstants.UPLOAD_CLIENT)){
			throw new PortalException(PortalException.INVALID_APP_TYPE);
		}
		if(true == reqMsg.getType().equalsIgnoreCase(UploadConstants.UPLOAD_CLIENT)){
			if(CommonUtil.isSet(reqMsg.getFile_name())==false){
				throw new PortalException(PortalException.INVALID_FILE);
			}
		}
		return;
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		RequestReconcileDTO reqMsg=(RequestReconcileDTO) ioMsg;
		log.debug("TOBEREMOVED: Process");
		if(reqMsg.getType().equals(UploadConstants.UPLOAD_CLIENT)){
			String batchId=BatchRequestLogUtil.getBatchIdForUploadedFile(portalSession,reqMsg.getId(),reqMsg.getFile_name(),3); 
			log.debug("TOBEREMOVED: Batch Id"+batchId);
			if(CommonUtil.isSet(batchId)){
				reqMsg.setStatus(Constants.SUCCESS);
			}
			else {
				ExceptionHandlerTableUtil.createExceptionRequest(
						reqMsg.getType(), 
						CommonUtil.createJsonObjFromObj(reqMsg), //Content 
						"File "+reqMsg.getFile_name()+"upload failed for merchant"+reqMsg.getId(), 
						"CERR",  
						reqMsg, 
						Constants.MIN_SEVERITY, 
						Constants.OPERATIONS_CATEGORY, 
						portalSession);
			}
		}
		return;

	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("id");
		entityKeys.add("url");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(RequestReconcileDTO.class);
		return processMetaVO;
	}

}
