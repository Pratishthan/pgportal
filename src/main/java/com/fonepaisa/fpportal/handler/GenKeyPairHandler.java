package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.KeyPairDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("genKeyPair")
public class GenKeyPairHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(GenKeyPairHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("genKeyPairHandler : Create Auth Object");
		KeyPairDTO kpDto= (KeyPairDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(kpDto.getInstn_id());
		authorizeMessageVO.setUserId(kpDto.getUser_id());
		authorizeMessageVO.setToken(kpDto.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=kpDto.getToken()+Constants.HASH_DELIMITER;
		hashInput+=kpDto.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=kpDto.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("genKeyPairHandler : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("genKeyPairHandler : start validation");

		KeyPairDTO procUsrDTO= (KeyPairDTO)ioMessage;
		log.info("genKeyPairHandler : start validation__ " + procUsrDTO.toString());

		if (procUsrDTO.getToken() == null){
			procUsrDTO.setToken("");
		}
		if (procUsrDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (procUsrDTO.getInstn_id() == null || procUsrDTO.getInstn_id().trim().isEmpty()){

			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}

		if (procUsrDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (procUsrDTO.getUser_id() == null ){
			procUsrDTO.setUser_id("");
		}
		if (procUsrDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}

		procUsrDTO.setResp_code("");
		procUsrDTO.setResp_msg("");
		log.info("genKeyPairHandler : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("genKeyPairHandler : start process");
		KeyPairDTO kpDto= (KeyPairDTO)ioMessage;
		kpDto.setResp_code("SUCCESS");
		log.info("genKeyPairHandler : completed process");
		return kpDto;
	}

}
