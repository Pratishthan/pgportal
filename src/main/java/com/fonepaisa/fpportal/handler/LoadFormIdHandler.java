package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.LoadFormIdDTO;
import com.fonepaisa.fpportal.dto.UpsertFormDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("loadFormIdHandler")
public class LoadFormIdHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(LoadFormIdHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("load form id : Create Auth Object");
		LoadFormIdDTO loadFormDTO= (LoadFormIdDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(loadFormDTO.getInstn_id());
		authorizeMessageVO.setUserId(loadFormDTO.getUser_id());
		authorizeMessageVO.setToken(loadFormDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=loadFormDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=loadFormDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=loadFormDTO.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("load form id : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("load form id: start validation");

		LoadFormIdDTO loadFormDTO= (LoadFormIdDTO)ioMessage;
		log.info("load form id : start validation__ " + loadFormDTO.toString());

		if (loadFormDTO.getToken() == null){
			loadFormDTO.setToken("");
		}
		if (loadFormDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (loadFormDTO.getInstn_id() == null || loadFormDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (loadFormDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (loadFormDTO.getUser_id() == null ){
			loadFormDTO.setUser_id("");
		}
		if (loadFormDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		loadFormDTO.setRespCode("");
		loadFormDTO.setRespMsg("");
		log.info("load form id : completed validation"+loadFormDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("load form id: start process"+ioMessage);
		LoadFormIdDTO loadFormDTO= (LoadFormIdDTO)ioMessage;		
		try{
			loadFormDTO = uautDAO.loadFormIds(loadFormDTO);
		}catch(Exception e){
			
		}
		log.info("load form id : completed process"+loadFormDTO);
		return loadFormDTO;
	}
}
