package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ProcUserProfileDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("processUserProfile")
public class ProcUserProfileHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(ProcUserProfileHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("ProcUserProfile : Create Auth Object");
		ProcUserProfileDTO procUserDTO= (ProcUserProfileDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(procUserDTO.getInstn_id());
		authorizeMessageVO.setUserId(procUserDTO.getUser_id());
		authorizeMessageVO.setToken(procUserDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=procUserDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=procUserDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=procUserDTO.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("ProcUserProfile : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("processUserProfile : start validation");

		ProcUserProfileDTO procUsrDTO= (ProcUserProfileDTO)ioMessage;
		log.info("processUserProfile : start validation__ " + procUsrDTO.toString());

		procUsrDTO.setMsg_ver("1.0");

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
		procUsrDTO.setResponse_code("");;
		procUsrDTO.setResponse_message("");;
		log.info("processUserProfile : completed validation"+procUsrDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("processUserProfile : start process"+ioMessage);
		ProcUserProfileDTO procUsrDTO= (ProcUserProfileDTO)ioMessage;		
		aatmaRequestsUtil.processUserProfile(procUsrDTO, uautDAO);
		/*Copy from Process Payment to Wallet Transfer*/
		procUsrDTO.setResponse_code(procUsrDTO.getResponse_code());
		procUsrDTO.setResponse_message(procUsrDTO.getResponse_message());
		log.info("processUserProfile : completed process"+procUsrDTO);
		return procUsrDTO;
	}
}
