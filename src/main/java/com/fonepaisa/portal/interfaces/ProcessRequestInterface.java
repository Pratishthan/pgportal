package com.fonepaisa.portal.interfaces;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.security.NoSuchAlgorithmException;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public interface ProcessRequestInterface {
	String getType();
	String getHash(PortalSession portalSession,ProcessDTO processDto) throws PortalException;
	void authorize(PortalSession portalSession,ProcessDTO processDto) throws PortalException;
	void init(PortalSession portalSession, ProcessDTO ioMsg)throws PortalException;
	void validate(PortalSession portalSession, ProcessDTO ioMsg)throws PortalException;
	void process(PortalSession portalSession, ProcessDTO ioMsg)throws PortalException, NoSuchAlgorithmException;
	void setResponseMsg(PortalSession portalSession, ProcessDTO ioMsg,PortalException e);
	void fetchFileDownload(PortalSession portalSession, ProcessDTO ioMsg,ByteArrayOutputStream out,String format)throws PortalException;
	void postProcess(PortalSession portalSession, ProcessDTO ioMsg)throws PortalException;
	ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException;
	
}

