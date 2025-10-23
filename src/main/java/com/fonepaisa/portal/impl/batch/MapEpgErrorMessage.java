package com.fonepaisa.portal.impl.batch;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.EPGErrorMessageUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.FarmerCreationDTO;
import com.fonepaisa.portal.dto.process.FarmerData;
import com.fonepaisa.portal.dto.process.MapEPGErrorMessages;
import com.fonepaisa.portal.dto.process.MapErrData;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;

import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class MapEpgErrorMessage extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	static Logger log = Logger.getLogger(MapEpgErrorMessage.class.getName());

	@Override
	public String getType() {
		return BatchConstants.UPDATE_ERROR_MESSAGE;
	}

	@Override
	public String getHash(PortalSession portalSession, BatchProcessDTO BatchProcessDTO) throws PortalException {
		// TODO Auto-generated method stub
		return null;
	}

	

	@Override
	public void validateRequestForModify(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		
		MapEPGErrorMessages request=(MapEPGErrorMessages)ioMsg;
		CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
		CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
		if(!(EPGErrorMessageUtil.validateFPReasonCode(request.getFp_reason_code(), portalSession)))
		{
			throw new PortalException(PortalException.REASON_CODE_INVALID);	
		}
		
	}

	
	

		@Override
	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request, PortalSession portalSession, BatchProcessDTO ioMsg)
			throws PortalException {
		MapEPGErrorMessages reqMsg=(MapEPGErrorMessages)ioMsg;
		return reqMsg.getRequest();
	}

	@Override
	public void validateRecordForModify(PortalSession portalSession, BatchProcessRecordDTO ioMsg)
			throws PortalException {
		
		MapErrData req=(MapErrData)ioMsg;

		
		if(!(EPGErrorMessageUtil.validateRecord(req,portalSession)))
		{
			throw new PortalException(PortalException.INVALID_EPG_RECORD);	
	         
		}
			
		
	}

	@Override
	public void modifyRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		MapErrData reqMsg=(MapErrData)ioMsg;
		
		MapEPGErrorMessages request=(MapEPGErrorMessages)portalSession.getMesgData();
		EPGErrorMessageUtil.mapErrorMessage(portalSession,reqMsg,request);
	}
	@Override
	public void postModifyRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// fetch the modified record here after commit
		//MapErrData reqMsg=(MapErrData)ioMsg;
		MapEPGErrorMessages reqMsg=(MapEPGErrorMessages)batchIOMsg;
		EPGErrorMessageUtil.fetchupdatedRecord(reqMsg,portalSession);
		
		
		
	}


	
	@Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		

		BatchProcessMetaVO batchProcessMetaVo=new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(MapEPGErrorMessages.class);
		batchProcessMetaVo.setRequestField("request");
		batchProcessMetaVo.setResultSetClass(MapErrData.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.ACTION_MODIFY);
		return batchProcessMetaVo;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void validateRequestForProcess(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void validateRequestForExecute(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void preAddRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void postAddRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void preModifyRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	
	@Override
	public void preProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void postProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void addRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void validateRecordForProcess(PortalSession portalSession, BatchProcessRecordDTO ioMsg)
			throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void processRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}



	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request, PortalSession portalSession,
			BatchProcessDTO batchIOMsg, JSONArray requestsArray) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String fetchEntityFromMsg(HttpServletRequest request, PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub
		return null;
	}

}
