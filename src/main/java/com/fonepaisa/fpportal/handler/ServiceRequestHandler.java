package com.fonepaisa.fpportal.handler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.DBHelperDAO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.exception.PortalException;

@Service("serviceRequestHandler")
public class ServiceRequestHandler {
	@Autowired
	private ServiceRequestFactory serviceRequestFactory;
	
	@Autowired
	private UautDAO uautDAO;
	@Autowired 
	private DBHelperDAO dBHelperDAO;

	public Object process(String msgName,Object ioMessage) throws PortalException {
		ServiceRequestHandlerInterface serviceRequestHandler = serviceRequestFactory.getServiceHandler(msgName);
	
		/* Step 1 - Validate Mandatory Fields Request */
		serviceRequestHandler.validate(ioMessage);
		
		/* Step 2 - Authorize Request */
		AuthorizeMessageVO authMessageVO=serviceRequestHandler.getAuthorizeObject(ioMessage);
		
		if(authMessageVO != null){
        	AATMARequestsUtil aatmaRequestsUtil =  new AATMARequestsUtil();
        	if ( 0 != aatmaRequestsUtil.authorizeMessage(authMessageVO, uautDAO)){
        		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
        	}
		}
		/* Step 3 - Call Service */
		
		return serviceRequestHandler.process(ioMessage);
	}

}
