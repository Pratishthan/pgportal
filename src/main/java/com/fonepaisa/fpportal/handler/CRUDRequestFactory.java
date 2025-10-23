package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.service.CreateOffer;
import com.fonepaisa.fpportal.service.DeleteOffer;
import com.fonepaisa.fpportal.service.ModifyOffer;
import com.fonepaisa.fpportal.service.RetrieveOffer;
import com.fonepaisa.fpportal.util.OfferConstants;

@Service
@Configurable
public class CRUDRequestFactory {
	@Autowired
	private CreateOffer createOffer;
	@Autowired
	private ModifyOffer modifyOffer;
	@Autowired
	private DeleteOffer deleteOffer;
	@Autowired
	private RetrieveOffer retrieveOffer;
	
	protected static Logger _log = Logger.getLogger(CRUDRequestFactory.class);
	
	public CRUDRequestHandlerInterface getCrudHandler(String msgName) {
		if(msgName.equals(OfferConstants.CREATE_OFFER)) {
		//CreateOffer createOffer = new CreateOffer();
			_log.debug("coming inside create offer factory");
			return createOffer;
		}
		if(msgName.equals(OfferConstants.MODIFY_OFFER)) {
	///		ModifyOffer modifyOffer=new ModifyOffer();
			return modifyOffer;
		}
		if(msgName.equals(OfferConstants.DELETE_OFFER)) {
	//		DeleteOffer deleteOffer=new DeleteOffer();
			return deleteOffer;
		}
		if(msgName.equals(OfferConstants.RETRIEVE_OFFER)) {
//			RetrieveOffer retrieveOffer=new RetrieveOffer();
			_log.debug("coming inside retrieve offer factory");
			return retrieveOffer;
		}
		
		return null;
	}

}
