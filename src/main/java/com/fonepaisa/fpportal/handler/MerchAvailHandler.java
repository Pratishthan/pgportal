package com.fonepaisa.fpportal.handler;


import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.MerchantAvailDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("merchAvailability")
public class MerchAvailHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(MerchAvailHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("merchant availability : Create Auth Object");
		MerchantAvailDTO merchAvailDTO= (MerchantAvailDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(merchAvailDTO.getInstn_id());
		authorizeMessageVO.setUserId(merchAvailDTO.getUser_id());
		authorizeMessageVO.setToken(merchAvailDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=merchAvailDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=merchAvailDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=merchAvailDTO.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("merchant availability : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("merchant availability: start validation");

		MerchantAvailDTO merchAvailDTO= (MerchantAvailDTO)ioMessage;
		log.info("merchant availability : start validation__ " + merchAvailDTO.toString());

		if (merchAvailDTO.getToken() == null){
			merchAvailDTO.setToken("");
		}
		if (merchAvailDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (merchAvailDTO.getInstn_id() == null || merchAvailDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (merchAvailDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (merchAvailDTO.getUser_id() == null ){
			merchAvailDTO.setUser_id("");
		}
		if (merchAvailDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		merchAvailDTO.setRespCode("");
		merchAvailDTO.setRespMsg("");
		log.info("merchant availability : completed validation"+merchAvailDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("merchant availability: start process"+ioMessage);
		MerchantAvailDTO merchAvailDTO = (MerchantAvailDTO)ioMessage;		
		try{
			merchAvailDTO = uautDAO.checkavailability(merchAvailDTO, uautDAO);
		}catch(Exception e){
			e.printStackTrace();
		}
		log.info("merchant availability : completed process"+merchAvailDTO);
		return merchAvailDTO;
	}
}
