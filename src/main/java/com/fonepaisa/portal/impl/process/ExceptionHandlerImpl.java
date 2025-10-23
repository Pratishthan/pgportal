package com.fonepaisa.portal.impl.process;

import java.sql.Date;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.EHT;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.process.ExceptionHandlerDTO;
import com.fonepaisa.portal.dto.process.FeeMasterDetailsMaintainanceDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class ExceptionHandlerImpl extends FileMaintenanceImpl implements FileMaintenanceInterface{
	private static final Logger log = Logger.getLogger(ExceptionHandlerImpl.class);
	
	@Override
	public String getType() {
		return FileMaintenanceConstants.EXCEPTION_HANDLER;
	}
	@Override
	public void authorize(PortalSession portalSession, FileMaintenanceDTO inquiryDto) throws PortalException {
		return; 
	}
	private void validate(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		log.debug("request");
		ExceptionHandlerDTO request = (ExceptionHandlerDTO)ioMsg;
		if(!CommonUtil.isSet(request.getReq_type())){
			throw new PortalException(PortalException.REQUES_TYPE_MANDATORY);
		}
	}

	@Override
	public void validateForModify(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		ExceptionHandlerDTO request = (ExceptionHandlerDTO)ioMsg;
		log.debug("request for modify");
		authorize(portalSession,(CommonRequestDTO)request);
		if(!CommonUtil.isSet(request.getRemarks())){
			throw new PortalException(PortalException.REMARKS_MANDATORY);
		}
		CommonUtil.validateMandatoryInput(request.getAction(), TypeConstants.EXCEPTION_HANDLER_ACTION_LENGTH,
				PortalException.INVALID_ACTION);
		ExceptionHandlerTableUtil.fetchEHT(null, null,
				null, null, Constants.EXCEPTION_RAISED, 
				request.getSeq_no(), request.getReq_type_data(), request.getReq_id(),
				null, null,null, null, portalSession);
	}

	@Override
	public void validateForAdd(PortalSession portalSession,FileMaintenanceDTO ioMsg) throws PortalException {
		ExceptionHandlerDTO request = (ExceptionHandlerDTO)ioMsg;
		if(!CommonUtil.isSet(request.getExcp_reason())){
			throw new PortalException(PortalException.REASON_MANDATORY);
		}
/*		CommonUtil.validateMandatoryInput(request.getDevice_type(), TypeConstants.DEVICE_TYPE_LENGTH,
				PortalException.DEVICE_TYPE_INVALID);
*/
		return;
	}

	@Override
	public void validateForFetch(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
	}

	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		ExceptionHandlerDTO request = (ExceptionHandlerDTO)ioMsg;
		JSONObject json = new JSONObject();
		if(CommonUtil.isSet(request.getDataJson())){
			try{
				json = (JSONObject) (new JSONParser()).parse(request.getDataJson());
			}catch(Exception e ){
				throw new PortalException(PortalException.INVALID_JSON_DATA);
			}
		}
		String req_id= ExceptionHandlerTableUtil.createExceptionRequest(request.getReq_type_data(),
				request.getReq_id(),json, request.getExcp_reason(), request.getExcp_code(),
				request.getApp_type(),request.getFp_ref(), request.getExt_ref(), 
				request.getTran_amt(),request.getUser_dtls(),request.getSeverity(),
				request.getCategory(),request.getDevice_type(),portalSession);
		request.setReq_id(req_id);
		return;
	}

	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		ExceptionHandlerDTO request = (ExceptionHandlerDTO)ioMsg;
		EHT ehtRec = ExceptionHandlerTableUtil.fetchEHT(null, null,
				null, null, Constants.EXCEPTION_RAISED, 
				request.getSeq_no(), request.getReq_type_data(), request.getReq_id(), 
				null, null,null,null, portalSession).get(0);
		ehtRec.setStatus_flg(request.getAction());
		ehtRec.setRemarks(request.getRemarks());
		ehtRec.setHandled_by(request.getUser_id());
		ehtRec.setHandled_on(new Date(System.currentTimeMillis()));
		ehtRec.setLast_edited_by(CommonUtil.getCurrentUser(request));
		ehtRec.setLast_edited_at(new Date(System.currentTimeMillis()));
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, ehtRec, Constants.MODIFY);
	}

	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		ExceptionHandlerDTO request = (ExceptionHandlerDTO)ioMsg;
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("app_type");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("seq_no");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(FeeMasterDetailsMaintainanceDTO.class);
		return processMetaVO;
	}
}
