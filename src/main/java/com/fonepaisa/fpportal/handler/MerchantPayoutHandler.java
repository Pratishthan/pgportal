package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.MerchantPayoutDTO;
import com.fonepaisa.fpportal.dto.ProcUserProfileDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("merchantPayout")
public class MerchantPayoutHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(MerchantPayoutHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("merchantPayout : Create Auth Object");
		MerchantPayoutDTO merchPay= (MerchantPayoutDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(merchPay.getInstn_id());
		authorizeMessageVO.setUserId(merchPay.getUser_id());
		authorizeMessageVO.setToken(merchPay.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=merchPay.getToken()+Constants.HASH_DELIMITER;
		hashInput+=merchPay.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=merchPay.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("merchantPayout : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("merchantPayout : start validation");

		MerchantPayoutDTO merchPay= (MerchantPayoutDTO)ioMessage;
		log.info("merchantPayout : start validation__ " + merchPay.toString());

		if (merchPay.getToken() == null){
			merchPay.setToken("");
		}
		if (merchPay.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (merchPay.getInstn_id() == null || merchPay.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (merchPay.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (merchPay.getUser_id() == null ){
			merchPay.setUser_id("");
		}
		if (merchPay.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		merchPay.setResponse_code("");
		merchPay.setResponse_display_message("");
		log.info("merchantPayout : completed validation"+merchPay);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("merchantPayout : start process"+ioMessage);
		MerchantPayoutDTO merchDTO= (MerchantPayoutDTO)ioMessage;		
		aatmaRequestsUtil.doMerchantPayout(merchDTO, uautDAO);
		log.info("merchantPayout : completed process"+merchDTO);
		return merchDTO;
	}
}
