package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ConsumerRegDTO;
import com.fonepaisa.fpportal.dto.Wallet_disablingDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("Walletdisablehandler")
public class Walletdisablehandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	
	static Logger log = Logger.getLogger(WalletTranInquiry.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("ConsumerRegistatrion : Create Auth Object");
		Wallet_disablingDTO wallet_disDTO= (Wallet_disablingDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(wallet_disDTO.getInstn_id());
		String hashInput=wallet_disDTO.getInstn_id()+Constants.HASH_DELIMITER;
		authorizeMessageVO.setHashInput(hashInput);
		log.info("Consumer Registatrion : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		
		Wallet_disablingDTO wallet_disDTO= (Wallet_disablingDTO)ioMessage;
		
		if (wallet_disDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("ConsumerRegistatrion : start process");
		
		/*Prepare Process Payment Message and make AATMA Request*/
		Wallet_disablingDTO wallet_disDTO= (Wallet_disablingDTO)ioMessage;
		aatmaRequestsUtil.Wallet_disable_handler(wallet_disDTO, uautDAO);
		log.info("Consumer Registatrion : completed process");
		return wallet_disDTO;
	}

}