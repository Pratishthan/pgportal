package com.fonepaisa.fpportal.handler;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.MerchanListDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("merchantListHandler")
public class MerchantListHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(MerchantListHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("MerchantListHandler: Create Auth Object");
		MerchanListDTO merchanListDTO = (MerchanListDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(merchanListDTO.getInstn_id());
		authorizeMessageVO.setUserId(merchanListDTO.getUser_id());
		authorizeMessageVO.setToken(merchanListDTO.getXtoken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=merchanListDTO.getXtoken()+Constants.HASH_DELIMITER;
		hashInput += merchanListDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput += merchanListDTO.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("MerchantListHandler : Create Auth Object completed");
		return authorizeMessageVO;

	}
	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("MerchantListHandler : start validation");

		MerchanListDTO merchanListDTO = (MerchanListDTO)ioMessage;
		log.info("MerchantListHandler : start validation__ " + merchanListDTO.toString());

		if (merchanListDTO.getXtoken() == null){
			merchanListDTO.setXtoken("");
		}
		if (merchanListDTO.getXtoken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if(merchanListDTO.getInstn_id() == null || merchanListDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if(merchanListDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(merchanListDTO.getUser_id() == null ){
			merchanListDTO.setUser_id("");
		}
		if(merchanListDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		merchanListDTO.setResponseCode("");
		merchanListDTO.setResponseMessage("");
		log.info("MerchantListHandler : completed validation"+merchanListDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("MerchantListHandler : start process");
		MerchanListDTO merchanListDTO = (MerchanListDTO)ioMessage;
		uautDAO.fetchMerchantList(merchanListDTO);
		log.info("MerchantListHandler : completed process");
		return merchanListDTO;
	}
}









