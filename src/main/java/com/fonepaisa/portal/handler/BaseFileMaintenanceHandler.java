package com.fonepaisa.portal.handler;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.AuditUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.VFT;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.ProcessRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.factory.FileMaintenanceFactory;
import com.fonepaisa.portal.impl.CommonImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;


@Component("BaseFileMaintenanceHandler")
@Transactional
public class BaseFileMaintenanceHandler extends BaseProcessHandler {

	@Autowired
	private FileMaintenanceFactory fileMaintenanceFactory;
	Logger log = Logger.getLogger(BaseFileMaintenanceHandler.class);
	@Autowired
	AsyncAuditLogHandler asyncAuditLogHandler;
	@Autowired
	CommonImpl commonImpl;
	public PortalSession process(String msgName,String action,Object  ioMsg, HttpServletRequest request) throws PortalException {

		PortalSession portalSession=init(request.getSession().getId(),msgName,action);
		FileMaintenanceInterface fileMaintenanceInterface =  getFileMaintenanceFactory().getService(msgName);

		try {
			/*Initialize Service */
			((FileMaintenanceDTO) ioMsg).initialize(portalSession,request);

			portalSession.setData(ioMsg);
			log.info(LoggerUtil.getEventMessage(LoggerUtil.START, "", portalSession));

			if (((FileMaintenanceDTO)ioMsg).getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)){
				String hashValue=fileMaintenanceInterface.getHash(portalSession, (FileMaintenanceDTO)ioMsg);
				((FileMaintenanceDTO)ioMsg).setHash_input(hashValue);
			}
			fileMaintenanceInterface.authorize(portalSession,(FileMaintenanceDTO)ioMsg);

			log.info(LoggerUtil.getEventMessage(LoggerUtil.INIT, "", portalSession));
			fileMaintenanceInterface.init(portalSession,(FileMaintenanceDTO)ioMsg);

			log.info(LoggerUtil.getEventMessage(LoggerUtil.VALIDATE, "", portalSession));
			if (action.equalsIgnoreCase(ActionConstants.ADD)){
				fileMaintenanceInterface.validateForAdd(portalSession,(FileMaintenanceDTO)ioMsg);	
			}
			else if (action.equalsIgnoreCase(ActionConstants.MODIFY)){
				fileMaintenanceInterface.validateForModify(portalSession,(FileMaintenanceDTO)ioMsg);
			}
			else if (action.equalsIgnoreCase(ActionConstants.FETCH)){
				fileMaintenanceInterface.validateForFetch(portalSession,(FileMaintenanceDTO)ioMsg);
			}

			portalSession.setData(ioMsg);
			//processing the request
			log.info(LoggerUtil.getEventMessage(LoggerUtil.PROCESS, "", portalSession));
			if (action.equalsIgnoreCase(ActionConstants.FETCH)){
				fileMaintenanceInterface.fetch(portalSession,(FileMaintenanceDTO)ioMsg);
			}
			if (AuditUtil.isVerificationReqdForEvent(portalSession,msgName,action,(CommonRequestDTO)ioMsg,fileMaintenanceInterface)){
				log.info(LoggerUtil.getEventMessage(LoggerUtil.VERIFICATION, "", portalSession));
				if(!CommonUtil.isSet(((FileMaintenanceDTO)ioMsg).getResp_code())){
					((FileMaintenanceDTO)ioMsg).setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
				}
				if(!CommonUtil.isSet(((FileMaintenanceDTO)ioMsg).getResp_msg())){
					((FileMaintenanceDTO)ioMsg).setResp_msg(PortalException.getDescription(PortalException.REQUEST_ACCEPTED_FOR_VERIFICATION));
				}
				Character actionInd=ActionConstants.ACTION_PROCESS;
				if (action.equalsIgnoreCase(ActionConstants.ADD)){
					actionInd=ActionConstants.ACTION_ADD;	
				}
				else if (action.equalsIgnoreCase(ActionConstants.MODIFY)){
					actionInd=ActionConstants.ACTION_MODIFY;
				}
				else if (action.equalsIgnoreCase(ActionConstants.DELETE)){
					actionInd=ActionConstants.ACTION_DELETE;
				}
				addVerificationRecord(portalSession, msgName,actionInd,(CommonRequestDTO)ioMsg,ActionConstants.VERIFY_STATUS_PENDING,fileMaintenanceInterface);
				portalSession.getAttributes().put(PortalSession.MESSAGE_NAME,msgName);
				portalSession.getAttributes().put(PortalSession.ACTION,action);
				portalSession.getAttributes().put(PortalSession.MAKER_MSG,ioMsg);
				portalSession.getAttributes().put(PortalSession.VERIFY,Constants.Y);
				
				return portalSession;
			}

			if (action.equalsIgnoreCase(ActionConstants.ADD)){
				fileMaintenanceInterface.add(portalSession,(FileMaintenanceDTO)ioMsg);	
			}
			else if (action.equalsIgnoreCase(ActionConstants.MODIFY)){
				fileMaintenanceInterface.modify(portalSession,(FileMaintenanceDTO)ioMsg);

			}

			if(!CommonUtil.isSet(((FileMaintenanceDTO)ioMsg).getResp_code())){
				((FileMaintenanceDTO)ioMsg).setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			}
			if(!CommonUtil.isSet(((FileMaintenanceDTO)ioMsg).getResp_msg())){
				((FileMaintenanceDTO)ioMsg).setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			}
			log.info(LoggerUtil.getEventMessage(LoggerUtil.COMPLETED, "", portalSession));
			portalSession.getAttributes().put(PortalSession.MESSAGE_NAME,msgName);
			portalSession.getAttributes().put(PortalSession.ACTION,action);
			portalSession.getAttributes().put(PortalSession.MAKER_MSG,ioMsg);
			portalSession.getAttributes().put(PortalSession.VERIFY,Constants.N);
			return portalSession;

		} catch (PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			fileMaintenanceInterface.setResponseMsg(portalSession,(FileMaintenanceDTO)ioMsg, e);
			throw e;
		}
		catch (Exception e){
			log.error(LoggerUtil.getStackTrace(e));
			((FileMaintenanceDTO)ioMsg).setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			((FileMaintenanceDTO)ioMsg).setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}

	}

	private void addVerificationRecord(PortalSession portalSession,
			String msgName, Character action, CommonRequestDTO ioMsg,
			Character status,
			FileMaintenanceInterface fileMaintenanceInterface) {
		try {
			ObjectMapper objectMapper =  new ObjectMapper();
			ProcessMetaVO processMetaVO = fileMaintenanceInterface.getMetaInfo(portalSession); 
			if (processMetaVO != null && processMetaVO.isToAudit()){
				asyncAuditLogHandler.create(portalSession, msgName, true,action,status,objectMapper.writeValueAsString(ioMsg),processMetaVO, new java.sql.Date(System.currentTimeMillis()));
			}
		} catch (JsonProcessingException | ParseException e) {
			log.error(LoggerUtil.getStackTrace(e));
		} catch (PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
		}

	}

	public FileMaintenanceFactory getFileMaintenanceFactory() {
		return fileMaintenanceFactory;
	}

	public void setFileMaintenanceFactory(FileMaintenanceFactory fileMaintenanceFactory) {
		this.fileMaintenanceFactory = fileMaintenanceFactory;
	}

	public CommonRequestDTO reject(ProcessRequestDTO ioMsg, HttpServletRequest request,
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
			FileMaintenanceInterface fileMaintenanceInterface =  getFileMaintenanceFactory().getService(vft.getEvent_id());
			AuditUtil.setVfyDataInSession(portalSession,vft,ioMsg,fileMaintenanceInterface);
			asyncAuditLogHandler.reject(portalSession, ioMsg, new java.sql.Date(System.currentTimeMillis()));
			ioMsg.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			ioMsg.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			return ioMsg; 
		}
		catch (PortalException e) {
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			commonImpl.setResponseMsg(portalSession, ioMsg, e);
			throw e;
		}
		catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			ioMsg.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			ioMsg.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			throw new PortalException(PortalException.SYSTEM_ERROR);	
		}


	}
	public PortalSession verify(ProcessRequestDTO ioMsg,
			HttpServletRequest request, HttpServletResponse response) throws PortalException {
		PortalSession portalSession=init(request.getSession().getId());

		String action=null;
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
			vft.getEvent_id();
			FileMaintenanceInterface fileMaintenanceInterface =  getFileMaintenanceFactory().getService(vft.getEvent_id());

			AuditUtil.setVfyDataInSession(portalSession,vft,ioMsg,fileMaintenanceInterface);
			action=(String) portalSession.getAttributes().get(PortalSession.ACTION);
			FileMaintenanceDTO makerMsg=(FileMaintenanceDTO)portalSession.getAttributes().get(PortalSession.MAKER_MSG);
			makerMsg.setResp_code("");
			makerMsg.setResp_msg("");

			//upload logic should not be applied as the context is verification
			log.info(LoggerUtil.getEventMessage(LoggerUtil.START_VERIFY, "", portalSession));
			if (action.equalsIgnoreCase(ActionConstants.ADD)){
				fileMaintenanceInterface.add(portalSession,(FileMaintenanceDTO)makerMsg);	
			}
			else if (action.equalsIgnoreCase(ActionConstants.MODIFY)){
				fileMaintenanceInterface.modify(portalSession,(FileMaintenanceDTO)makerMsg);
			}
			if(!CommonUtil.isSet(((FileMaintenanceDTO)makerMsg).getResp_code())){
				((FileMaintenanceDTO)makerMsg).setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			}
			if(!CommonUtil.isSet(((FileMaintenanceDTO)makerMsg).getResp_msg())){
				((FileMaintenanceDTO)makerMsg).setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			}

			if(!CommonUtil.isSet(makerMsg.getResp_code())){
				makerMsg.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			}
			if(!CommonUtil.isSet(makerMsg.getResp_msg())){
				makerMsg.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			}
			log.info(LoggerUtil.getEventMessage(LoggerUtil.COMPLETED, "", portalSession));
			return portalSession;

		}
		catch (PortalException e) {
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			commonImpl.setResponseMsg(portalSession, ioMsg, e);
			throw e;
		}
		catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			ioMsg.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			ioMsg.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			throw new PortalException(PortalException.SYSTEM_ERROR);	
		}


	}

	private void addAudit(PortalSession portalSession, String msgName,
			String action, FileMaintenanceDTO ioMsg, Character status,
			FileMaintenanceInterface fileMaintenanceInterface) {

		try {
			ObjectMapper objectMapper =  new ObjectMapper();
			ProcessMetaVO processMetaVO = fileMaintenanceInterface.getMetaInfo(portalSession); 

			if (processMetaVO != null && processMetaVO.isToAudit()){
				asyncAuditLogHandler.create(portalSession, msgName, false,ActionConstants.ACTION_PROCESS,status,objectMapper.writeValueAsString(ioMsg),processMetaVO, new java.sql.Date(System.currentTimeMillis()));
			}
		} catch (JsonProcessingException | ParseException e) {
			log.error(LoggerUtil.getStackTrace(e));
		} catch (PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
		}


	}

	public void postProcess(PortalSession portalSession, String msgName, String action, Object ioMsg,
			HttpServletRequest request) throws PortalException {
		log.info("postProcess is called");
		
		/*Initialize Service */
		FileMaintenanceInterface fileMaintenanceInterface =  getFileMaintenanceFactory().getService(msgName);
		log.info(LoggerUtil.getEventMessage(LoggerUtil.POST_PROCESS, "", portalSession));
		try {
			fileMaintenanceInterface.postProcess(portalSession,(FileMaintenanceDTO)ioMsg);
		} catch (PortalException e) {
			portalSession.setData(ioMsg);
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			fileMaintenanceInterface.setResponseMsg(portalSession,(FileMaintenanceDTO)ioMsg, e);
			throw e;
		}
		catch (Exception e){
			portalSession.setData(ioMsg);
			log.error(LoggerUtil.getStackTrace(e));
			fileMaintenanceInterface.setResponseMsg(portalSession,(FileMaintenanceDTO)ioMsg, new PortalException(PortalException.SYSTEM_ERROR));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		if(!CommonUtil.isSet(((FileMaintenanceDTO)ioMsg).getResp_code())){
			((FileMaintenanceDTO)ioMsg).setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
		}
		if(!CommonUtil.isSet(((FileMaintenanceDTO)ioMsg).getResp_msg())){
			((FileMaintenanceDTO)ioMsg).setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}
		portalSession.setData(ioMsg);
		log.info(LoggerUtil.getEventMessage(LoggerUtil.COMPLETED, "", portalSession));

		addAudit(portalSession, msgName,action,(FileMaintenanceDTO)ioMsg,ActionConstants.SUCCESS,fileMaintenanceInterface);
		asyncAuditLogHandler.verify(portalSession,(CommonRequestDTO)ioMsg,new java.sql.Date(System.currentTimeMillis()));	
		return;
	}

	
}
