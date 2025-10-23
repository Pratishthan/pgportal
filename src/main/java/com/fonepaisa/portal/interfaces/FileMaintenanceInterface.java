package com.fonepaisa.portal.interfaces;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public interface FileMaintenanceInterface {
	
	String getType();
	String getHash(PortalSession portalSession,FileMaintenanceDTO FileMaintenanceDTO) throws PortalException;
	void authorize(PortalSession portalSession,FileMaintenanceDTO FileMaintenanceDTO) throws PortalException;
	void init(PortalSession portalSession, FileMaintenanceDTO ioMsg)throws PortalException;
	void validateForModify(PortalSession portalSession, FileMaintenanceDTO ioMsg)throws PortalException;
	void validateForAdd(PortalSession portalSession, FileMaintenanceDTO ioMsg)throws PortalException;
	void validateForFetch(PortalSession portalSession, FileMaintenanceDTO ioMsg)throws PortalException;
	void add(PortalSession portalSession, FileMaintenanceDTO ioMsg)throws PortalException;
	void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg)throws PortalException;
	void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg)throws PortalException;
	void setResponseMsg(PortalSession portalSession, FileMaintenanceDTO ioMsg,PortalException e);
	ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException;
	void postProcess(PortalSession portalSession, FileMaintenanceDTO ioMsg)throws PortalException;
}

