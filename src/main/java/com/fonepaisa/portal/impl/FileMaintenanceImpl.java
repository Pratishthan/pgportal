package com.fonepaisa.portal.impl;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.exception.PortalException;

public class FileMaintenanceImpl extends CommonImpl{

	
	public void init(PortalSession portalSession, FileMaintenanceDTO inquiryDto) {
		return;
	}

	public void authorize(PortalSession portalSession, FileMaintenanceDTO inquiryDto) throws PortalException {
		authorize(portalSession,(CommonRequestDTO)inquiryDto);
		return; 
	}
	
	public String getHash(PortalSession portalSession,
			FileMaintenanceDTO inquireDto) throws PortalException {
		return inquireDto.getId()+Constants.HASH_DELIMITER+inquireDto.getInstn_id()+Constants.HASH_DELIMITER+inquireDto.getTime()+Constants.HASH_DELIMITER;
	}
	
	public void setResponseMsg(PortalSession portalSession,
			FileMaintenanceDTO ioMsg, PortalException e) {
		ioMsg.setResp_code(PortalException.getCode(e.getMessage()));
		ioMsg.setResp_msg(PortalException.getDescription(e.getMessage()));	
		return;
	}
	
	public void postProcess(PortalSession portalSession, FileMaintenanceDTO ioMsg)throws PortalException{
		return;
	}
}
