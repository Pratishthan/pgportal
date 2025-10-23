package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;

import com.fonepaisa.fpportal.dto.LeadsMerchantDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;

public class ReferMerchantAuth {
	static Logger log = Logger.getLogger(ReferMerchantAuth.class.getName());
	
	public static AuthorizeMessageVO getAuthorizeObject(Object ioMessage) {
		log.debug("ReferMerchantAuth : Create Auth Object");
		LeadsMerchantDTO LeadsNewMerchantDTO= (LeadsMerchantDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(LeadsNewMerchantDTO.getinstnId());
		authorizeMessageVO.setUserId(LeadsNewMerchantDTO.getuserId());
		authorizeMessageVO.setDeviceType(LeadsNewMerchantDTO.getdeviceType());
		authorizeMessageVO.setDeviceId(LeadsNewMerchantDTO.getdeviceId());
		authorizeMessageVO.setToken(LeadsNewMerchantDTO.gettoken());
		authorizeMessageVO.setMsgHash(LeadsNewMerchantDTO.getmsgHash());
		
		String hashInput=LeadsNewMerchantDTO.getinstnId()+Constants.HASH_DELIMITER;
		hashInput+=LeadsNewMerchantDTO.getuserId()+Constants.HASH_DELIMITER;
		hashInput+=LeadsNewMerchantDTO.getmobile_number()+Constants.HASH_DELIMITER;
		hashInput+=LeadsNewMerchantDTO.getname_of_business()+Constants.HASH_DELIMITER;
		hashInput+=LeadsNewMerchantDTO.getcontact_person_name()+Constants.HASH_DELIMITER;
		authorizeMessageVO.setHashInput(hashInput);
		log.debug("ReferMerchantAuth : Create Auth Object completed");
		return authorizeMessageVO;

	}

}
