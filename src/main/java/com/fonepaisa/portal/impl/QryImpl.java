package com.fonepaisa.portal.impl;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.QryDTO;
import com.fonepaisa.portal.exception.PortalException;

public class QryImpl extends CommonImpl{

	
	public void init(PortalSession portalSession, QryDTO queryDto) {
		return;
	}

	public void authorize(PortalSession portalSession, QryDTO queryDto) throws PortalException {
		authorize(portalSession,(CommonRequestDTO)queryDto);
		return; 
	}
	
	public String getHash(PortalSession portalSession,
			QryDTO queryDto) throws PortalException {
		return queryDto.getId()+Constants.HASH_DELIMITER+queryDto.getInstn_id()+Constants.HASH_DELIMITER+queryDto.getTime()+Constants.HASH_DELIMITER;
	}
	
	public void setResponseMsg(PortalSession portalSession,
			QryDTO ioMsg, PortalException e) {
		ioMsg.setResp_code(PortalException.getCode(e.getMessage()));
		ioMsg.setResp_msg(PortalException.getDescription(e.getMessage()));	
		return;
	}	
}
