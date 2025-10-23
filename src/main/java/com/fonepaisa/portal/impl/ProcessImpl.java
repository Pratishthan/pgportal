package com.fonepaisa.portal.impl;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.exception.PortalException;

public class ProcessImpl extends CommonImpl{

	
	public void init(PortalSession portalSession, ProcessDTO inquiryDto) {
		return;
	}

	public void authorize(PortalSession portalSession, ProcessDTO inquiryDto) throws PortalException {
		authorize(portalSession,(CommonRequestDTO)inquiryDto);
		return; 
	}
	
	public String getHash(PortalSession portalSession,
			ProcessDTO inquireDto) throws PortalException {
		return inquireDto.getId()+Constants.HASH_DELIMITER+inquireDto.getInstn_id()+Constants.HASH_DELIMITER+inquireDto.getTime()+Constants.HASH_DELIMITER;
	}
	
	public void setResponseMsg(PortalSession portalSession,
			ProcessDTO ioMsg, PortalException e) {
		ioMsg.setResp_code(PortalException.getCode(e.getMessage()));
		ioMsg.setResp_msg(PortalException.getDescription(e.getMessage()));	
		return;
	}
	public void fetchFileDownload(PortalSession portalSession, ProcessDTO ioMsg,ByteArrayOutputStream out,String format) throws PortalException{
		log.info("no file download function written so returning blank");
	}
	public void postProcess(PortalSession portalSession, ProcessDTO inquiryDto) throws PortalException {
		return;
	}
}
