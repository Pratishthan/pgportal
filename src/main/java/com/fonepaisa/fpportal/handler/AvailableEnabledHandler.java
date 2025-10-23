package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.APIKeyDTO;
import com.fonepaisa.fpportal.dto.AvailableEnabledMenusDTO;
import com.fonepaisa.fpportal.dto.TransactionHistoryDTO;
import com.fonepaisa.fpportal.dto.TransactionHistoryHeadDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("availableEnabledHandler")
public class AvailableEnabledHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;

	static Logger log = Logger.getLogger(AvailableEnabledHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		
		log.info("AvailableEnabledHandler : Create Auth Object");
		AvailableEnabledMenusDTO apiDTO= (AvailableEnabledMenusDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(apiDTO.getInstnId());
		authorizeMessageVO.setUserId(apiDTO.getUserId());
		authorizeMessageVO.setToken(apiDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=apiDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=apiDTO.getInstnId()+Constants.HASH_DELIMITER;
		hashInput+=apiDTO.getUserId();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("AvailableEnabledHandler : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("inside validate method");
		log.info("AvailableEnabledHandler : start validation");

		AvailableEnabledMenusDTO apiDTO= (AvailableEnabledMenusDTO)ioMessage;
		log.info("AvailableEnabledHandler : start validation__ " + apiDTO.toString());

		if (apiDTO.getToken() == null){
			apiDTO.setToken("");
		}
		if (apiDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (apiDTO.getInstnId() == null || apiDTO.getInstnId().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (apiDTO.getInstnId().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (apiDTO.getUserId() == null ){
			apiDTO.setUserId("");;
		}
		if (apiDTO.getUserId().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		apiDTO.setRespCode("");
		apiDTO.setRespMsg("");
		log.info("AvailableEnabledHandler : completed validation"+apiDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("AvailableEnabledHandler : start process"+ioMessage);
		AvailableEnabledMenusDTO apiDTO= (AvailableEnabledMenusDTO)ioMessage;
		try {
			uautDAO.fetchAvailableEnabledMenus(apiDTO);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		log.info("AvailableEnabledHandler : completed process"+apiDTO);
		return apiDTO;
	}
}
