package com.fonepaisa.fpportal.service;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Properties;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.fpportal.dao.OfferDAO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.OffersCrudDTO;
import com.fonepaisa.fpportal.entity1.Offer_Master_table;
import com.fonepaisa.portal.exception.PortalException;

@Service
@Configurable
public class VerifyOffer {
	
	@Autowired
	OffersValidation offersValidation ;
	@Autowired
	OfferDAO offerDAO;
	OfferAuthorization offerAuthorization = new OfferAuthorization();
	@Autowired
	private UautDAO uautDAO;
	
	
	protected static Logger log = Logger.getLogger(VerifyOffer.class);
	@Transactional
	public OffersCrudDTO processVerifyOffer(OffersCrudDTO offersCrudDTO) throws Exception
	{
		
		Properties prop = new Properties();
		String propFileName = "TrustedEditorPartner.properties";
		try
		{
			InputStream inputStream = getClass().getClassLoader().getResourceAsStream(propFileName);

			if (inputStream != null) {
				prop.load(inputStream);
			} 
			
			if(prop.getProperty("TrustedSource").equals(offersCrudDTO.getInstn_id()))
			{
				if(!offersCrudDTO.getUser_id().equals(offersCrudDTO.getCreated_by()))
				{
					/* Step -1 validation */
					
					Offer_Master_table offerMaster = offerDAO.retrieveOffer(offersCrudDTO.getOffer_id());
					if(offerMaster!=null)
					{
						if(offerMaster.getOffer_status().equalsIgnoreCase("created"))
						{
							offersValidation.offerCRUDValidation(offersCrudDTO);
							log.debug("here::::::::::::::::::::");
							offerDAO.verifyOffer(offersCrudDTO,offerMaster,offerDAO);
						}
						else
						{
							offersCrudDTO.setResp_code("005");
							offersCrudDTO.setResp_msg("Offer Status is Invalid");
							return offersCrudDTO;
						//	throw new PortalException(PortalException.OFFER_STATUS_INVALID);
						}
					}
					else
					{
						offersCrudDTO.setResp_code("037");
						offersCrudDTO.setResp_msg("Offer Id is Invalid");
						return offersCrudDTO;
					//	throw new PortalException(PortalException.OFFER_ID_INVALID);
					}
					
					/* Step -2 authentication */
				/*	AuthorizeMessageVO authMessageVO=offerAuthorization.getCRUDAuthorizeObject(offersCrudDTO);
					
					AATMARequestsUtil aatmaRequestsUtil =  new AATMARequestsUtil();
					if ( 0 != aatmaRequestsUtil.authorizeMessage(authMessageVO, uautDAO)){
						throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
					}*/
					/* Step -3 process*/
					
				}
				else
					throw new PortalException(PortalException.USER_ID_INVALID);
			}
			else
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			
	
		}
		catch(FileNotFoundException ex)
		{
			offersCrudDTO.setResp_code("001");
			offersCrudDTO.setResp_msg("Trusted Partner List Not found");
			return offersCrudDTO;
		}
		catch(PortalException px)
		{
			throw px;
		}
		catch(Exception ex)
		{
			offersCrudDTO.setResp_code("001");
			offersCrudDTO.setResp_msg("Failure");
			ex.printStackTrace();
			return offersCrudDTO;
		}
		offersCrudDTO.setResp_code("000");
		offersCrudDTO.setResp_msg("Success");
		return offersCrudDTO;
	}

}
