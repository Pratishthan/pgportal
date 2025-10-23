package com.fonepaisa.fpportal.service;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Date;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.fpportal.dao.OfferDAO;
import com.fonepaisa.fpportal.dto.OffersCrudDTO;
import com.fonepaisa.fpportal.entity1.Offer_Master_table;
import com.fonepaisa.fpportal.handler.CRUDRequestHandlerInterface;
import com.fonepaisa.fpportal.util.OfferConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service
@Configurable
public class ModifyOffer implements CRUDRequestHandlerInterface {

	
	OfferDAO offerDAO;
	@Autowired
	OffersValidation offersValidation;

	@Override
	public void validate(Object ioMessage) throws PortalException {
	/*	OffersCrudDTO offersCrudDTO =(OffersCrudDTO)ioMessage;
		Offer_Master_table offerMaster = offerDAO.retrieveOffer(offersCrudDTO.getOffer_id());
		if(offersCrudDTO.getOffer_id()==null || offersCrudDTO.getOffer_id()=="")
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
		if(!(offerMaster.getOffer_status().equalsIgnoreCase("expired")) || !(offerMaster.getOffer_status().equalsIgnoreCase("active")) || !(offerMaster.getOffer_status().equalsIgnoreCase("deleted")))
		{
			offersCrudDTO.setResp_code("005");
			offersCrudDTO.setResp_msg("Offer Status is Invalid");
			throw new PortalException(PortalException.OFFER_STATUS_INVALID);
		}
		offersValidation.offerCRUDValidation(ioMessage);*/
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		OffersCrudDTO offersCrudDTO=(OffersCrudDTO)ioMessage;
		Offer_Master_table offerMaster = new Offer_Master_table();
		Properties prop = new Properties();
		String propFileName = OfferConstants.TRUSTED_SOURCE_FILE_NAME;
		OfferDAO offerdao=new OfferDAO();
		Date currentDate=new Date();
		try
		{
			InputStream inputStream = getClass().getClassLoader().getResourceAsStream(propFileName);

			if (inputStream != null) {
				prop.load(inputStream);
			} 
			
			if(prop.getProperty(OfferConstants.TRUSTED_SOURCE).equals(offersCrudDTO.getInstn_id())||offersCrudDTO.getInstn_id().equals(offersCrudDTO.getMerchant_id()))
			{
				offerdao.retrieveOffer(offersCrudDTO.getOffer_id());
				if(offerMaster.getOffer_status()==OfferConstants.CREATED)
				{
					//if status created then one can modify any thing
					offerdao.modifyOffer(offersCrudDTO);
					
				}
				else if(offerMaster.getOffer_status()==OfferConstants.VERIFIED||(offerMaster.getStart_date().before(currentDate) && offerMaster.getEnd_date().after(currentDate)))
				{//if status is verified or active then only expiry date can be modified 
					offerdao.modifyOfferExpireDate(offersCrudDTO);
				}
				else
				{
			//		throw new PortalException(PortalException.OFFER_STATUS_INVALID);
				}
			}
			else
			{
				offersCrudDTO.setResp_code("");
				offersCrudDTO.setResp_msg("Restricted Access");
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}		
		}
		catch(FileNotFoundException ex)
		{
			offersCrudDTO.setResp_code("001");
			offersCrudDTO.setResp_msg("Trusted Partner List Not found");
			return offersCrudDTO;
		}
		catch(Exception ex)
		{
			offersCrudDTO.setResp_code("001");
			offersCrudDTO.setResp_msg("Failure");
			return offersCrudDTO;
		}
		return offersCrudDTO;
	}

}
