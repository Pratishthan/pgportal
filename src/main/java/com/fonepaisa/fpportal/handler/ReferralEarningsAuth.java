package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;

import com.fonepaisa.fpportal.dto.ReferralEarningsDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;

public class ReferralEarningsAuth {
	static Logger log = Logger.getLogger(ReferMerchantAuth.class.getName());
	
	public static AuthorizeMessageVO getAuthorizeObject(ReferralEarningsDTO referralEarnings) {
		log.info("ReferralEarningsAuth : Create Auth Object");
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(referralEarnings.getInstnId());
		authorizeMessageVO.setUserId(referralEarnings.getUserId());
		authorizeMessageVO.setDeviceType(referralEarnings.getDeviceType());
		authorizeMessageVO.setDeviceId(referralEarnings.getDeviceId());
		authorizeMessageVO.setToken(referralEarnings.getToken());
		authorizeMessageVO.setMsgHash(referralEarnings.getMsgHash());
		
		String hashInput=referralEarnings.getInstnId()+Constants.HASH_DELIMITER;
		hashInput+=referralEarnings.getUserId()+Constants.HASH_DELIMITER;
		hashInput+=referralEarnings.getDeviceId()+Constants.HASH_DELIMITER;
		authorizeMessageVO.setHashInput(hashInput);
		log.info("ReferralEarningsAuth : Create Auth Object completed");
		return authorizeMessageVO;

	}
}
