package com.fonepaisa.portal.interfaces;
import java.security.NoSuchAlgorithmException;
import org.springframework.stereotype.Component;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.QryDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public interface QryInterface {
	String getType();
	String getHash(PortalSession portalSession,QryDTO processDto) throws PortalException;
	void authorize(PortalSession portalSession,QryDTO processDto) throws PortalException;
	void init(PortalSession portalSession, QryDTO ioMsg)throws PortalException;
	void validate(PortalSession portalSession, QryDTO ioMsg)throws PortalException;
	void fetch(PortalSession portalSession, QryDTO ioMsg)throws PortalException, NoSuchAlgorithmException;
	void setResponseMsg(PortalSession portalSession, QryDTO ioMsg,PortalException e);
	ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException;
	
}

