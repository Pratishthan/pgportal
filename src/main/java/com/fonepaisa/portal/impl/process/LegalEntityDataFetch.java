package com.fonepaisa.portal.impl.process;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.LEMTUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.LEMT;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.LegalEntityDataFetchImpl;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class LegalEntityDataFetch  extends ProcessImpl implements ProcessRequestInterface{


	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(LegalEntityDataFetch.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.LEGAL_ENTITY_DATA_FETCH;
	}
	
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		LegalEntityDataFetchImpl request =  (LegalEntityDataFetchImpl) ioMsg;
		
		CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
		CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
		//check if user is authorized
		if (PropertyImpl.isOperations(portalSession, request.getInstn_id())==false){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		LEMTUtil.fetchLemtData(portalSession, request.getLegal_entity_id());
		return;
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		LegalEntityDataFetchImpl request  =  (LegalEntityDataFetchImpl) ioMsg;
		LEMT lemt = LEMTUtil.fetchLemtData(portalSession, request.getLegal_entity_id());
		request.setLegal_entity_data(LEMTUtil.mapData(portalSession,lemt));
		return;
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("legal_entity_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("legal_entity_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(LegalEntityDataFetchImpl.class);
		return processMetaVO;
	}
		
}
