package com.fonepaisa.fpportal.handler;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.MerchantDetailedInfoDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;

@Service("fetchMerchantDetailedInfoHandler")
public class FetchMerchantDetailedInfoHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;

	static Logger log = Logger.getLogger(FetchLegalEntity.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("Get MerchantDetailedInfoDTO : Create Auth Object");
		MerchantDetailedInfoDTO merch = (MerchantDetailedInfoDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(merch.getInstnId());
		authorizeMessageVO.setUserId(merch.getUserId());
		authorizeMessageVO.setToken(merch.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);

		String hashInput=merch.getInstnId()+Constants.HASH_DELIMITER;
		hashInput+=merch.getFmtUserId();

		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("Get MerchantDetailedInfoDTO : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("Get MerchantDetailedInfoDTO : validation required");
		MerchantDetailedInfoDTO obj = (MerchantDetailedInfoDTO)ioMessage;
		Pattern pattern = Pattern.compile("[a-zA-Z0-9]*");
		Matcher matcher;
		
		if(obj.getMerch_id() == null){
			throw new PortalException(PortalException.MAND_MERCHANT_ID);
		}
		matcher = pattern.matcher(obj.getMerch_id());
		if(!matcher.matches()){

	    	  throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("Get MerchantDetailedInfoDTO : start process");

		/*Prepare Message and make AATMA Request*/
		MerchantDetailedInfoDTO obj = (MerchantDetailedInfoDTO)ioMessage;
		obj = uautDAO.fetchMerchantDetailedInfo(obj);
		log.info("Get MerchantDetailedInfoDTO : completed process");
		return obj;
	}

}
