package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.OnboardingDashDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("onboardingDashhandler")
public class OnboardingDashboardHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(OnboardingDashboardHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("onboarding dash : Create Auth Object");
		OnboardingDashDTO setup= (OnboardingDashDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(setup.getInstn_id());
		authorizeMessageVO.setUserId(setup.getUser_id());
		authorizeMessageVO.setToken(setup.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=setup.getToken()+Constants.HASH_DELIMITER;
		hashInput+=setup.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=setup.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("onboarding dash : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("onboarding dash: start validation");

		OnboardingDashDTO setup= (OnboardingDashDTO)ioMessage;
		log.info("onboarding dash : start validation__ " + setup.toString());

		if (setup.getToken() == null){
			setup.setToken("");
		}
		if (setup.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (setup.getInstn_id() == null || setup.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (setup.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (setup.getUser_id() == null ){
			setup.setUser_id("");
		}
		if (setup.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		setup.setRespCode("");
		setup.setRespMsg("");
		log.info("onboarding dash : completed validation"+setup);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("onboarding dash: start process"+ioMessage);
		OnboardingDashDTO setup = (OnboardingDashDTO)ioMessage;
		setup = uautDAO.fetchOnboardingDash(setup);
		log.info("onboarding dash : completed process"+setup);
		return setup;
	}
}
