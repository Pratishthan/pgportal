package com.fonepaisa.fpportal.service;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dao.OfferDAO;
import com.fonepaisa.fpportal.dto.OffersCrudDTO;
import com.fonepaisa.fpportal.handler.CRUDRequestHandlerInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service
@Configurable
public class CreateOffer implements CRUDRequestHandlerInterface {

	@Autowired
	OfferDAO offerDAO;
	
	protected static Logger _log = Logger.getLogger(CreateOffer.class);

	@Override
	public void validate(Object ioMessage) throws PortalException {
		_log.debug("coming inside create offer cerification");
		OffersValidation offersValidation=new OffersValidation();
		offersValidation.offerCRUDValidation(ioMessage);
		
	}

	
	@Override
	public Object process(Object ioMessage) throws PortalException {
		int i;
		OffersCrudDTO offersCrudDTO=(OffersCrudDTO)ioMessage;
		try {
				// STEP # 0 : Get the message out of http request
				_log.debug("coming inside the process for the create offers" + offersCrudDTO);
				
				String offerId = offerDAO.createOffer(offersCrudDTO);		
				_log.debug("the offer id is"+ offerId);
				for(i=0;i<offersCrudDTO.getOffer_geo().size();i++)
				{
					offerDAO.createOfferLocation(offersCrudDTO.getOffer_geo().get(i),offerId);	
				}	
			}
			catch(Exception ex)
			{
				_log.error("Error");
				offersCrudDTO.setResp_msg("Internal Server Error");
				offersCrudDTO.setResp_code("001");
				ex.printStackTrace();
				return offersCrudDTO;
			}
		return offersCrudDTO;
	}

}
