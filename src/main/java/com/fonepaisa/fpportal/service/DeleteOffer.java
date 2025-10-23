package com.fonepaisa.fpportal.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.stereotype.Service;






import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.fpportal.dao.OfferDAO;
import com.fonepaisa.fpportal.dto.OffersCrudDTO;
import com.fonepaisa.fpportal.handler.CRUDRequestHandlerInterface;
import com.fonepaisa.portal.exception.PortalException;



@Service
@Configurable
public class DeleteOffer implements CRUDRequestHandlerInterface {

	@Autowired
	OfferDAO offerDAO;

	
/*	public void validate(Object ioMessage) throws PortalException {
		
		OffersCrudDTO offersCrudDTO =(OffersCrudDTO)ioMessage;
		Offer_Master_table offerMaster = offerDAO.retrieveOffer(offersCrudDTO.getOffer_id());
		
		if(offersCrudDTO.getOffer_id().isEmpty())
		{
			offersCrudDTO.setResp_code("038");
			offersCrudDTO.setResp_msg("Offer Id is Mandatory");
			throw new PortalException(PortalException.OFFER_ID_MANDATORY);
		}
		if(offersCrudDTO.getOffer_id().length()<16 || offerMaster==null)
		{
			offersCrudDTO.setResp_code("037");
			offersCrudDTO.setResp_msg("Offer Id is Invalid");
			throw new PortalException(PortalException.OFFER_ID_INVALID);
		}
		
		
		if(offersCrudDTO.getOffer_status().isEmpty())
		{
			offersCrudDTO.setResp_code("027");
			offersCrudDTO.setResp_msg("Offer Status is Mandatory");
			throw new PortalException(PortalException.OFFER_STATUS_MANDATORY);
		}
		if(offersCrudDTO.getOffer_status().length()>=10 || !(offerMaster.getOffer_status().equals(offersCrudDTO.getOffer_status())) || !(offerMaster.getOffer_status().equalsIgnoreCase("active")) || !(offerMaster.getOffer_status().equalsIgnoreCase("deleted")))
		{
			offersCrudDTO.setResp_code("005");
			offersCrudDTO.setResp_msg("Offer Status is Invalid");
			throw new PortalException(PortalException.OFFER_STATUS_INVALID);
		}
	}
*/
	@Override
	public Object process(Object ioMessage) throws PortalException {
	
		OffersCrudDTO offersCrudDTO = (OffersCrudDTO)ioMessage;
		offerDAO.deleteOffer(offersCrudDTO);
		offersCrudDTO.setResp_code("00");
		offersCrudDTO.setResp_msg("success");
		return ioMessage;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		// TODO Auto-generated method stub
		
	}

}
