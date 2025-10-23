package com.fonepaisa.portal.interfaces;

import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Component
public interface InquiryRequestInterface {
	String getType();
	String getHash(PortalSession portalSession,InquiryRequestDTO inquireDto) throws PortalException;
	void authorize(PortalSession portalSession,InquiryRequestDTO inquireDto) throws PortalException;
	void init(PortalSession portalSession, InquiryRequestDTO ioMsg)throws PortalException;
	void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)throws PortalException;
	void setDownloadParams(PortalSession portalSession, InquiryRequestDTO ioMsg);
	void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)throws PortalException;
	void setResponseMsg(PortalSession portalSession, InquiryRequestDTO ioMsg,PortalException e);
	ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg);
	String[] fetchResultSetKeysAndHeaders(PortalSession portalSession, InquiryRequestDTO ioMsg);
	void massageResultSetForDownload(PortalSession portalSession, InquiryRequestDTO ioMsg);
	InquireMetaVO getMetaInfo(PortalSession portalSession) throws PortalException;
	void clearResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg);
}

