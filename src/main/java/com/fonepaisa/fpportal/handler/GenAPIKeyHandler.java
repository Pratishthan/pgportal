package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.APIKeyDTO;
import com.fonepaisa.fpportal.dto.ProcUserProfileDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("genApiKey")
public class GenAPIKeyHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(GenAPIKeyHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("GenAPIKeyHandler : Create Auth Object");
		APIKeyDTO apiDTO= (APIKeyDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(apiDTO.getInstn_id());
		authorizeMessageVO.setUserId(apiDTO.getUser_id());
		authorizeMessageVO.setToken(apiDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=apiDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=apiDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=apiDTO.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("GenAPIKeyHandler : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("GenAPIKeyHandler : start validation");

		APIKeyDTO apiDTO= (APIKeyDTO)ioMessage;
		log.info("GenAPIKeyHandler : start validation__ " + apiDTO.toString());

		if (apiDTO.getToken() == null){
			apiDTO.setToken("");
		}
		if (apiDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (apiDTO.getInstn_id() == null || apiDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (apiDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (apiDTO.getUser_id() == null ){
			apiDTO.setUser_id("");
		}
		if (apiDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		apiDTO.setResponse_code("");;
		apiDTO.setResponse_display_message("");
		log.info("GenAPIKeyHandler : completed validation"+apiDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("GenAPIKeyHandler : start process"+ioMessage);
		APIKeyDTO apiDTO = (APIKeyDTO)ioMessage;
		if(uautDAO.check_eligible(apiDTO))
			aatmaRequestsUtil.generateApiKey(apiDTO, uautDAO);
		else
			throw new PortalException(PortalException.NOT_SETUP);
		log.info("GenAPIKeyHandler : completed process"+apiDTO);
		return apiDTO;
	}
}
