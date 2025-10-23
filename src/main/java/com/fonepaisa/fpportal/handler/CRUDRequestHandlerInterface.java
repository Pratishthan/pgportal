package com.fonepaisa.fpportal.handler;

import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.exception.PortalException;
@Service
public interface CRUDRequestHandlerInterface {

	
	public void validate(Object ioMessage)throws PortalException;
	public Object process(Object ioMessage) throws PortalException;
	
}
