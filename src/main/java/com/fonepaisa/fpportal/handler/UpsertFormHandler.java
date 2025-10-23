package com.fonepaisa.fpportal.handler;

import java.security.MessageDigest;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ChangePasswordDTO;
import com.fonepaisa.fpportal.dto.ProcUserProfileDTO;
import com.fonepaisa.fpportal.dto.UpsertFormDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("upsertForm")
public class UpsertFormHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(UpsertFormHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("Upsert form : Create Auth Object");
		UpsertFormDTO upsertDTO= (UpsertFormDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(upsertDTO.getInstn_id());
		authorizeMessageVO.setUserId(upsertDTO.getUser_id());
		authorizeMessageVO.setToken(upsertDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=upsertDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=upsertDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=upsertDTO.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("Upsert form : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("upsert form: start validation");

		UpsertFormDTO upsertDTO= (UpsertFormDTO)ioMessage;
		log.info("upsert form : start validation__ " + upsertDTO.toString());

		if (upsertDTO.getToken() == null){
			upsertDTO.setToken("");
		}
		if (upsertDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (upsertDTO.getInstn_id() == null || upsertDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (upsertDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (upsertDTO.getUser_id() == null ){
			upsertDTO.setUser_id("");
		}
		if (upsertDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if(upsertDTO.getChk_form_id() ==null || upsertDTO.getChk_form_id()== ' ' ){
			upsertDTO.setChk_form_id('N');
		}
		upsertDTO.setRespCode("");
		upsertDTO.setRespMsg("");
		log.info("upsert form : completed validation"+upsertDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("Upsert form : start process "+ioMessage);
		UpsertFormDTO upsertDTO= (UpsertFormDTO)ioMessage;
		if(upsertDTO.getChk_form_id().equals(Constants.CHECK_FORM_ID)){
			if(uautDAO.checkFormIdForMerchType(upsertDTO.getCreated_for(), upsertDTO.getForm_id(), upsertDTO.getForm_type())){
				throw new PortalException(PortalException.FORM_ID_ALREADY_EXISTS);
			}
		}
		try{
			uautDAO.upsertMerchantForm(upsertDTO);
		}catch(Exception e){
			e.printStackTrace();
		}
		log.info("Upsert form : completed process"+upsertDTO);
		return upsertDTO;
	}
}
