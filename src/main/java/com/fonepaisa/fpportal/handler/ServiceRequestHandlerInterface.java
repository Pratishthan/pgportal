package com.fonepaisa.fpportal.handler;

import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.exception.PortalException;

public interface ServiceRequestHandlerInterface {

	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException;
	public void validate(Object ioMessage)throws PortalException;
	public Object process(Object ioMessage) throws PortalException;

}
