package com.fonepaisa.fpportal.handler;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.GetStoreDetails;
import com.fonepaisa.fpportal.dto.PayUsingShortUrlDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("getStoreDetails")
public class GetStoreDetailsHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(GetStoreDetailsHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		return null;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("shortDTO : start validation ");
		Pattern pattern = Pattern.compile("[a-zA-Z0-9]*");
		Matcher matcher;
		
		GetStoreDetails shortDTO= (GetStoreDetails)ioMessage;
		if ( shortDTO.getShortURL().equals("")){
			if(( shortDTO.getStoreId().equals(""))&&(shortDTO.getMerchId().equals("")))
			throw new PortalException(PortalException.SHORT_NO_FIELDS);
		}
		
		if(shortDTO.getMerchId().equals("")){
			if(shortDTO.getShortURL().equals("")){
				if(!shortDTO.getStoreId().equals(""))
				throw new PortalException(PortalException.MERCHANT_SLASH_STORE_INVALID);
			}
		}
		if(shortDTO.getStoreId().equals("")){
			if(shortDTO.getShortURL().equals("")){
				if(!shortDTO.getMerchId().equals(""))
				throw new PortalException(PortalException.MERCHANT_SLASH_STORE_INVALID);
			}
		}
		matcher = pattern.matcher(shortDTO.getMerchId());
		 
	      if (!matcher.matches()) {
	    	  throw new PortalException(PortalException.SPECIAL_MERCHID);
	      } 
	      matcher = pattern.matcher(shortDTO.getStoreId());

	      if (!matcher.matches()) {
	    	  throw new PortalException(PortalException.SPECIAL_STOREID);
	      } 
	      matcher = pattern.matcher(shortDTO.getShortURL());

	      if (!matcher.matches()) {
	    	  throw new PortalException(PortalException.SPECIAL_SHORTCODE);
	      } 
		
		log.info("shortDTO : completed validation");

	}

	@SuppressWarnings("unchecked")
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("shortDTO : start process");
		GetStoreDetails req= (GetStoreDetails)ioMessage;
		log.info("__ " + req.toString());
		GetStoreDetails reqProcessed = uautDAO.fetchMerchantByShortURL(req);
		return reqProcessed;
	}

}
