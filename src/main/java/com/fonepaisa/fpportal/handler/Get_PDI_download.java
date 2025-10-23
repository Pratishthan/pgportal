package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.PayoutReqDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("Get_PDI_download")
public class Get_PDI_download implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(Get_PDI_download.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("Get_PDI_download : Create Auth Object");
		PayoutReqDTO PDIdownloadDTO= (PayoutReqDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(PDIdownloadDTO.getInstn_id());
		authorizeMessageVO.setUserId(PDIdownloadDTO.getUser_id());
		authorizeMessageVO.setToken(PDIdownloadDTO.getToken());
		authorizeMessageVO.setDeviceType(PDIdownloadDTO.getDevice_type());
		String hashInput=PDIdownloadDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=PDIdownloadDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=PDIdownloadDTO.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("Get_PDI_download : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("Get_PDI_download : start validation");

		PayoutReqDTO PDIdownloadDTO= (PayoutReqDTO)ioMessage;
		log.info("Get_PDI_download : start validation__ " + PDIdownloadDTO.toString());

		if (PDIdownloadDTO.getToken() == null){
			PDIdownloadDTO.setToken("");
		}
		if (PDIdownloadDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (PDIdownloadDTO.getInstn_id() == null || PDIdownloadDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (PDIdownloadDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (PDIdownloadDTO.getUser_id() == null ){
			PDIdownloadDTO.setUser_id("");
		}
		if (PDIdownloadDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		log.info("Get_PDI_download : completed validation"+PDIdownloadDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		JSONObject jObj = new JSONObject();
		try {
			jObj.put("valid", new Boolean(true));
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return jObj;
	}
}
