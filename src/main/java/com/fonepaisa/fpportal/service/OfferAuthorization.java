package com.fonepaisa.fpportal.service;

import org.apache.log4j.Logger;

import com.fonepaisa.fpportal.dto.OffersCrudDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;

public class OfferAuthorization {
	static Logger log = Logger.getLogger(OfferAuthorization.class.getName());

	public AuthorizeMessageVO getCRUDAuthorizeObject(Object ioMessage) throws PortalException{
		
		OffersCrudDTO offersCrudDTO=(OffersCrudDTO)ioMessage;
		log.info("ReferMerchantAuth : Create Auth Object");
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(offersCrudDTO.getInstn_id());
		authorizeMessageVO.setUserId(offersCrudDTO.getUser_id());
		//authorizeMessageVO.setDeviceType(offersCrudDTO.getdeviceType());
		//authorizeMessageVO.setDeviceId(offersCrudDTO.getdeviceId());
		authorizeMessageVO.setToken(offersCrudDTO.getToken());
		authorizeMessageVO.setMsgHash(offersCrudDTO.getHash_msg());
		
		String hashInput=offersCrudDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=offersCrudDTO.getUser_id()+Constants.HASH_DELIMITER;
		/** Ask Nischal */
		/*hashInput+=offersCrudDTO.getmobile_number()+Constants.HASH_DELIMITER;
		hashInput+=offersCrudDTO.getemail()+Constants.HASH_DELIMITER;
		hashInput+=offersCrudDTO.getcontact_person_name()+Constants.HASH_DELIMITER;*/
		authorizeMessageVO.setHashInput(hashInput);
		log.info("WalletFundsTransfer : Create Auth Object completed");
		return authorizeMessageVO;
		
	}
}
