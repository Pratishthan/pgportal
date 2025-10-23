
package com.fonepaisa.fpportal.service;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;

import org.apache.commons.logging.Log;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.fpportal.dao.OfferDAO;
import com.fonepaisa.fpportal.dto.OffersCrudDTO;
import com.fonepaisa.fpportal.entity1.Offer_Location;
import com.fonepaisa.fpportal.entity1.Offer_Master_table;
import com.fonepaisa.fpportal.handler.CRUDRequestHandlerInterface;
import com.fonepaisa.fpportal.util.OfferConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service
@Configurable
public class RetrieveOffer implements CRUDRequestHandlerInterface {

	@Autowired
	OfferDAO offerDAO;
	@Autowired
	DataSetterAndConvertor dataSetterAndConvertor;
	protected static Logger log = Logger.getLogger(RetrieveOffer.class);
	
	
	

	@Override
	public void validate(Object ioMessage) throws PortalException {
		OffersCrudDTO offersCrudDTO =(OffersCrudDTO)ioMessage;
		
		
		if(offersCrudDTO.getOffer_id().isEmpty())
		{
			offersCrudDTO.setResp_code("038");
			offersCrudDTO.setResp_msg("Offer Id is Mandatory");
			throw new PortalException(PortalException.OFFER_ID_MANDATORY);
		}
		if(offersCrudDTO.getOffer_id().length()<16)
		{
			offersCrudDTO.setResp_code("037");
			offersCrudDTO.setResp_msg("Offer Id is Invalid");
			
			throw new PortalException(PortalException.OFFER_ID_INVALID);
		}
	}

	@Override
	public Object process(Object ioMessage) throws PortalException  {
		OffersCrudDTO offersCrudDTO =(OffersCrudDTO)ioMessage;
		log.debug("the offer id is"+offersCrudDTO.getOffer_id());
		Offer_Master_table offerMaster = offerDAO.retrieveOffer(offersCrudDTO.getOffer_id());
		Properties trustedSrc = new Properties();
		Properties consumerSrc = new Properties();
		String TrustedFileName = OfferConstants.TRUSTED_SOURCE_FILE_NAME;
		String ConsumerFileName= OfferConstants.CONSUMER_FILE_NAME;
		
		try
		{
			InputStream trustedStream = getClass().getClassLoader().getResourceAsStream(TrustedFileName);
			InputStream consumerStream = getClass().getClassLoader().getResourceAsStream(ConsumerFileName);
			if (trustedStream != null && consumerStream!=null) {
				trustedSrc.load(trustedStream);
				consumerSrc.load(consumerStream);
			} 
			
			if(offerMaster!=null)
			{
				if(!(trustedSrc.getProperty(OfferConstants.TRUSTED_SOURCE).equals(offersCrudDTO.getInstn_id())) && !(consumerSrc.getProperty(OfferConstants.CONSUMER_SOURCE).equals(offersCrudDTO.getInstn_id())))
				{
					if(!offerMaster.getMerchant_id().equals(offersCrudDTO.getInstn_id()))
					{
						offersCrudDTO.setResp_code("037");
						offersCrudDTO.setResp_msg("Offer Id is Invalid");
			//			throw new PortalException(PortalException.OFFER_ID_INVALID);
					}
				}
			} else {
				
				offersCrudDTO.setResp_code("037");
				offersCrudDTO.setResp_msg("Offer Id is Invalid");
		//		throw new PortalException(PortalException.OFFER_ID_INVALID);
			}
			dataSetterAndConvertor.setToCrudDto(offerMaster, offersCrudDTO);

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
			ex.printStackTrace();
			offersCrudDTO.setResp_code("001");
			offersCrudDTO.setResp_msg("Failure");
			return offersCrudDTO;
		}
		
		Object obj = new Object();
		List<Offer_Location> locationList =offerDAO.retrieveOfferLocation(offersCrudDTO.getOffer_id());
		dataSetterAndConvertor.setToOfferLocation(locationList,offersCrudDTO.getOffer_geo());
		return obj;
	}

}
