package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.LastUplodTranDateDTO;
import com.fonepaisa.portal.exception.PortalException;



@Service("tranUploadInfoHandler")
public class TranUploadInfoHandler implements ServiceRequestHandlerInterface {

	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(TranUploadInfoHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		

		
		log.info("tranUploadInfoHandler : Create Auth Object");
		LastUplodTranDateDTO apiDTO= (LastUplodTranDateDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(apiDTO.getInstn_id());
		authorizeMessageVO.setUserId(apiDTO.getUser_id());
		authorizeMessageVO.setToken(apiDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=apiDTO.getId()+Constants.HASH_DELIMITER;
		hashInput+=apiDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=apiDTO.getUser_id();
		authorizeMessageVO.setMsgHash(apiDTO.getSign());
		authorizeMessageVO.setHashInput(hashInput);
		log.info("TranUploadInfoHandler : Create Auth Object completed");
		return authorizeMessageVO;
	
		
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		
		log.info("inside validate method");
		log.info("TranUploadInfoHandler : start validation");

		LastUplodTranDateDTO apiDTO= (LastUplodTranDateDTO)ioMessage;
		log.info("TranUploadInfoHandler : start validation__ " + apiDTO.toString());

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
		apiDTO.setResp_code("");
		apiDTO.setResp_msg("");
		log.info("TranUploadInfoHandler : completed validation"+apiDTO);
	
		
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("TranUploadInfoHandler : start process"+ioMessage);
		LastUplodTranDateDTO apiDTO= (LastUplodTranDateDTO)ioMessage;
		String instn_class= uautDAO.checkInstnClass(apiDTO.getInstn_id());
		if(instn_class.equals("01")){
		uautDAO.fetchLastTarnInfo(apiDTO);
		}else{
			throw new PortalException(PortalException.UNAUTHORIZED_ACCESS);
		}
		log.info("TranUploadInfoHandler : completed process"+apiDTO);
		return apiDTO;
	
		
	}

}
