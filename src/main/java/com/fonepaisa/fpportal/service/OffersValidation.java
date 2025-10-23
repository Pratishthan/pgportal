package com.fonepaisa.fpportal.service;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dto.OffersCrudDTO;
import com.fonepaisa.portal.exception.PortalException;


@Service
public class OffersValidation {
	protected static Logger _log = Logger.getLogger(OffersValidation.class);
	public void offerCRUDValidation(Object ioMessage) throws PortalException
	{
		OffersCrudDTO offersCrudDTO=(OffersCrudDTO)ioMessage;
		
		if(offersCrudDTO.getUser_id().isEmpty())
		{
			offersCrudDTO.setResp_code("023");
			offersCrudDTO.setResp_msg("User Id Mandatory");
			throw new PortalException(PortalException.USER_ID_MANDATORY);
		}
		if(offersCrudDTO.getUser_id().length() > 32)
		{
			offersCrudDTO.setResp_code("001");
			offersCrudDTO.setResp_msg("User Id length invalid");
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if(offersCrudDTO.getInstn_id().isEmpty())
		{
			offersCrudDTO.setResp_code("024");
			offersCrudDTO.setResp_msg("Institution Id Mandatory");
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if(offersCrudDTO.getInstn_id().length() >16)
		{
			offersCrudDTO.setResp_code("002");
			offersCrudDTO.setResp_msg("Institution Id length invalid");
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(offersCrudDTO.getMerchant_id().isEmpty())
		{
			offersCrudDTO.setResp_code("028");
			offersCrudDTO.setResp_msg("Merchant Id Mandatory");
			throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
		}
		if(offersCrudDTO.getMerchant_id().length() > 32)
		{
			offersCrudDTO.setResp_code("006");
			offersCrudDTO.setResp_msg("Merchant Id length invalid");
			throw new PortalException(PortalException.MERCHANT_ID_INVALID);
		}
		if(offersCrudDTO.getMerchant_name().isEmpty())
		{
			offersCrudDTO.setResp_code("029");
			offersCrudDTO.setResp_msg("Merchant Name Mandatory");
			throw new PortalException(PortalException.MERCHANT_NAME_MANDATORY);
		}
		if(offersCrudDTO.getMerchant_name().length() > 50)
		{
			offersCrudDTO.setResp_code("007");
			offersCrudDTO.setResp_msg("Merchant Name length invalid");
			throw new PortalException(PortalException.MERCHANT_NAME_INVALID);
		}
		if(offersCrudDTO.getOffer_category().isEmpty())
		{
			offersCrudDTO.setResp_code("026");
			offersCrudDTO.setResp_msg("Offer Category Mandatory");
			throw new PortalException(PortalException.OFFER_CATEGORY_MANDATORY);
		}
		if(offersCrudDTO.getOffer_category().length() > 25)
		{
			offersCrudDTO.setResp_code("004");
			offersCrudDTO.setResp_msg("Offer Category length invalid");
			throw new PortalException(PortalException.OFFER_CATEGORY_INVALID);
		}
		if(offersCrudDTO.getOffer_status().isEmpty())
		{
			offersCrudDTO.setResp_code("027");
			offersCrudDTO.setResp_msg("Offer Status Mandatory");
			throw new PortalException(PortalException.OFFER_STATUS_MANDATORY);
		}
		if(offersCrudDTO.getOffer_status().length() > 10)
		{
			offersCrudDTO.setResp_code("005");
			offersCrudDTO.setResp_msg("Offer Status length invalid");
			throw new PortalException(PortalException.OFFER_STATUS_INVALID);
		}
		
		if(offersCrudDTO.getDiscount().length() > 7)
		{
			offersCrudDTO.setResp_code("008");
			offersCrudDTO.setResp_msg("Discount length invalid");
			throw new PortalException(PortalException.DISCOUNT_INVALID);
		}
		
		if(offersCrudDTO.getOffer_desc().isEmpty())
		{
			offersCrudDTO.setResp_code("031");
			offersCrudDTO.setResp_msg("Offer Description Mandatory");
			throw new PortalException(PortalException.OFFER_DESC_MANDATORY);
		}
		if(offersCrudDTO.getOffer_desc().length() > 50)
		{
			offersCrudDTO.setResp_code("009");
			offersCrudDTO.setResp_msg("Offer Description length invalid");
			throw new PortalException(PortalException.OFFER_DESC_INVALID);
		}
		if(offersCrudDTO.getStart_date().isEmpty())
		{
			offersCrudDTO.setResp_code("032");
			offersCrudDTO.setResp_msg("Start Date Mandatory");
			throw new PortalException(PortalException.START_DATE_MANDATORY);
		}
	/**
	 * Need to check the length or the format for the start and end date validation	
	 */
	
		if(offersCrudDTO.getEnd_date().isEmpty())
		{
			offersCrudDTO.setResp_code("033");
			offersCrudDTO.setResp_msg("End Date Mandatory");
			throw new PortalException(PortalException.END_DATE_MANDATORY);
		}
	
		/**
		 * do we need to check mandatory of offer details?
		 */

		if(offersCrudDTO.getOffer_details().isEmpty())
		{
			offersCrudDTO.setResp_code("036");
			offersCrudDTO.setResp_msg("Offer Details mandatory");
			throw new PortalException(PortalException.OFFER_DETAILS_INVALID);
		}
		if(offersCrudDTO.getOffer_details().length() > 500)
		{
			offersCrudDTO.setResp_code("010");
			offersCrudDTO.setResp_msg("Offer Details length invalid");
			throw new PortalException(PortalException.OFFER_DETAILS_INVALID);
		}
		if(offersCrudDTO.getTerms_cond().length() > 50)
		{
			offersCrudDTO.setResp_code("013");
			offersCrudDTO.setResp_msg("Conditions length invalid");
			throw new PortalException(PortalException.TERMS_CONDITION_INVALID);
		}
		
		if(offersCrudDTO.getCall_details().length() > 20)
		{
			offersCrudDTO.setResp_code("014");
			offersCrudDTO.setResp_msg("Call Details length invalid");
			throw new PortalException(PortalException.CALL_DETAILS_INVALID);
		}
		
	
		if(offersCrudDTO.getRemarks().length() > 200)
		{
			offersCrudDTO.setResp_code("015");
			offersCrudDTO.setResp_msg("Remark length invalid");
			throw new PortalException(PortalException.REMARKS_INVALID);
		}
		
		if(offersCrudDTO.getShare_link().length() > 50)
		{
			offersCrudDTO.setResp_code("016");
			offersCrudDTO.setResp_msg("Share Link length invalid");
			throw new PortalException(PortalException.SHARE_LINK_INVALID);
		}
		
		for(int i=0;i<offersCrudDTO.getOffer_geo().size();i++)
		{
			if(offersCrudDTO.getOffer_geo().get(i).getLoc_id().isEmpty())
			{
				offersCrudDTO.setResp_code("034");
				offersCrudDTO.setResp_msg("Location Id Mandatory");
				throw new PortalException(PortalException.LOCATION_ID_MANDATORY);
			}
			if(offersCrudDTO.getOffer_geo().get(i).getLoc_id().length()>16)
			{
				offersCrudDTO.setResp_code("020");
				offersCrudDTO.setResp_msg("Location Id length invalid");
				throw new PortalException(PortalException.LOCATION_ID_INVALID);
			}
			if(offersCrudDTO.getOffer_geo().get(i).getLoc_type().isEmpty())
			{
				offersCrudDTO.setResp_code("035");
				offersCrudDTO.setResp_msg("Location Type Mandatory");
				throw new PortalException(PortalException.LOCATION_TYPE_MANDATORY);
			}
			if(offersCrudDTO.getOffer_geo().get(i).getLoc_type().length()>2)
			{
				offersCrudDTO.setResp_code("021");
				offersCrudDTO.setResp_msg("Location Type length invalid");
				throw new PortalException(PortalException.LOCATION_TYPE_INVALID);
			}
			if(offersCrudDTO.getOffer_geo().get(i).getLoc_desc().length()>25)
			{
				offersCrudDTO.setResp_code("022");
				offersCrudDTO.setResp_msg("Location Description length invalid");
				throw new PortalException(PortalException.LOCATION_DESC_INVALID);
			}
		}

		
	}

}
