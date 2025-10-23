package com.fonepaisa.fpportal.handler;
import java.security.MessageDigest;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.StoreIdDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("serviceGetUserPreference")
public class UserGetPreferenceHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(UserGetPreferenceHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("ProcGetUserPreference : Create Auth Object");
		StoreIdDTO storeIdDTO= (StoreIdDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(storeIdDTO.getInstn_id());
		authorizeMessageVO.setUserId(storeIdDTO.getUser_id());
		authorizeMessageVO.setToken(storeIdDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=storeIdDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=storeIdDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=storeIdDTO.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("ProcGetUserPreferences : Create Auth Object completed"+authorizeMessageVO);
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("processGetUserPrefernce : start validation");

		StoreIdDTO storeId= (StoreIdDTO)ioMessage;
		log.info("processGetUserPreferences : start validation__ " + storeId.toString());

		storeId.setMsg_ver("1.0");  
		if (storeId.getUser_id() == null){
			throw new PortalException(PortalException.USER_ID_MANDATORY);
		}
		if(storeId.getInstn_id() == null){
			throw new PortalException(PortalException.INVALID_SUPERVISOR_ID);
		}
		if(storeId.getToken()== null){
			throw new PortalException(PortalException.PROHIBITED_TOKEN);			
		}
		log.info("process Get User Preference : completed validation");
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info(" GetUserPreferenc : start process");
		StoreIdDTO storeId= (StoreIdDTO)ioMessage;	 
		log.info("INSIDE___  " +storeId.toString());
        aatmaRequestsUtil.processGetUserPrefernces(storeId,uautDAO);

		log.info("process Get User Preference : completed process"+storeId);
		return storeId;
	}
}

