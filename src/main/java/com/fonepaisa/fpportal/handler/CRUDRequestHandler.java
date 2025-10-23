package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.service.CreateOffer;
import com.fonepaisa.fpportal.service.DeleteOffer;
import com.fonepaisa.fpportal.service.ModifyOffer;
import com.fonepaisa.fpportal.service.OfferAuthorization;
import com.fonepaisa.fpportal.service.RetrieveOffer;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.exception.PortalException;

@Service
@Configurable
@Transactional
public class CRUDRequestHandler {
	@Autowired
	CRUDRequestFactory crudRequestFactory;
	@Autowired
	private UautDAO uautDAO;

	
	OfferAuthorization offerAuthorization;
	protected static Logger _log = Logger.getLogger(CRUDRequestHandler.class);
	
	
	public Object process(String msgName,Object ioMessage) throws PortalException {
		_log.debug("coming inside CRUDRequestHandler class");
		CRUDRequestHandlerInterface crudRequestHandlerInterface=crudRequestFactory.getCrudHandler(msgName);
		
		
		/* Step 1 - Validate Mandatory Fields Request */
		crudRequestHandlerInterface.validate(ioMessage);
		
		/* Step 2 - Authorize Request *//** needs to be implemented from amazon*/
		/*AuthorizeMessageVO authMessageVO=offerAuthorization.getCRUDAuthorizeObject(ioMessage);
		AATMARequestsUtil aatmaRequestsUtil =  new AATMARequestsUtil();
		if ( 0 != aatmaRequestsUtil.authorizeMessage(authMessageVO, uautDAO)){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}*/
		/* Step 3 - Call Service */
		return crudRequestHandlerInterface.process(ioMessage);
	}

}
