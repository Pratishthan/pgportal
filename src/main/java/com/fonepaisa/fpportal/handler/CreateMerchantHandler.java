package com.fonepaisa.fpportal.handler;

import java.io.IOException;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.ActivateUserVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.CreateMerchantDTO;
import com.fonepaisa.fpportal.dto.LoadFormIdDTO;
import com.fonepaisa.fpportal.dto.NotifyNewMerchantDTO;
import com.fonepaisa.fpportal.util.JSONValidator;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("createMerchant")
public class CreateMerchantHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(CreateMerchantHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("create merchant : Create Auth Object");
		CreateMerchantDTO createMerchDTO= (CreateMerchantDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(createMerchDTO.getInstn_id());
		authorizeMessageVO.setUserId(createMerchDTO.getUser_id());
		authorizeMessageVO.setToken(createMerchDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=createMerchDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=createMerchDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=createMerchDTO.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("create merchant : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("create merchant: start validation");

		CreateMerchantDTO createMerchDTO= (CreateMerchantDTO)ioMessage;
		log.info("create merchant : start validation__ " + createMerchDTO.toString());

		if (createMerchDTO.getToken() == null){
			createMerchDTO.setToken("");
		}
		if (createMerchDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (createMerchDTO.getInstn_id() == null || createMerchDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (createMerchDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (createMerchDTO.getUser_id() == null ){
			createMerchDTO.setUser_id("");
		}
		if (createMerchDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
	/*	JSONValidator jv = new JSONValidator();
		try {
			if(createMerchDTO.getMain_object() !=null){
			JSONObject json = new JSONObject(createMerchDTO.getMain_object().toString());
			createMerchDTO.setSuccess_data(jv.validateJson(json));
			createMerchDTO.setErrors(createMerchDTO.getSuccess_data());
			}
		} catch (IOException | JSONException e) {
			e.printStackTrace();
		}
		createMerchDTO.setRespCode("");
		createMerchDTO.setRespMsg(""); */
		log.info("create merchant : completed validation"+createMerchDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("create merchant: start process"+ioMessage);
		CreateMerchantDTO createMerchDTO = (CreateMerchantDTO)ioMessage;		
		try{
			if(createMerchDTO.getErrors() == null) {
				log.info("reached createMerchDTO = uautDAO.createMerchant(createMerchDTO)");
				createMerchDTO = uautDAO.createMerchant(createMerchDTO, uautDAO);
				if(createMerchDTO.getMain_object() !=null){
			   if(createMerchDTO.getActivate_user_flg().equals(Constants.YES)){
				JSONObject main_object = new JSONObject(createMerchDTO.getMain_object().toString());
				ActivateUserVO activate = new ActivateUserVO();
				activate.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
				activate.setInstnId(createMerchDTO.getInstn_id());
				activate.setMessageOrig(AATMAConstants.PORTAL_MSG_ORIG);
				activate.setUserId(createMerchDTO.getUser_id());
				activate.setActInstnId(main_object.getString("instn_id"));
				activate.setDeviceId(AATMAConstants.PORTAL_DEVICE_TYPE);
				activate.setActFmtUserIds(createMerchDTO.getUsersToActivate());
				activate.setToken(createMerchDTO.getToken());
				try{
			    	ActivateUserVO actDTO = null;
					if(!(createMerchDTO.getOperation() != null && createMerchDTO.getOperation().equals("update"))) {
						actDTO = (ActivateUserVO)serviceRequestHandler.process(MessageConstants.ACTIVATE_USER,activate);
					}
			    	log.info(activate.getResponseMsg());
				}
		    	catch(Exception e){
		    		activate.setResponseCode(PortalException.getCode(e.getMessage()));
		    		activate.setResponseMsg(PortalException.getDescription(e.getMessage()));
		    	}
			   }
				log.info("Users Created::");
				String merch_id="";
				if(createMerchDTO.getMain_object()!=null){
				JSONObject obj = new JSONObject(createMerchDTO.getMain_object().toString());
				merch_id= obj.getString("instn_id");
				}
		        if(createMerchDTO.getNotify_flag().equals(Constants.YES)){
				if( (createMerchDTO.getOperation_c() != null && (!createMerchDTO.getOperation_c().equals("update")))) {
					NotifyNewMerchantDTO notifMessage = new NotifyNewMerchantDTO();
					notifMessage.setInstnId(createMerchDTO.getInstn_id());
					notifMessage.setUserId(createMerchDTO.getUser_id());
					notifMessage.setToken(createMerchDTO.getToken());
					notifMessage.setMerchantId(merch_id);
					notifMessage = (NotifyNewMerchantDTO)serviceRequestHandler.process(MessageConstants.NOTIFY_NEW_MERCH, notifMessage);
				}
		        }else{
		        	log.info("not to notify");
		        }	
			  }	
			} else {
				log.info("reached retutn createMerchDTO");
				return createMerchDTO;
			}
		/*	if(createMerchDTO.getOperation().equals("update")){
			createMerchDTO.setRespCode("0000");
		        createMerchDTO.setRespMsg(" Updated  successfully");
			}else{
				createMerchDTO.setRespCode("0000");
	        createMerchDTO.setRespMsg("merchant created and charges set successfully");
			} */
			createMerchDTO.setRespCode("0000");
	        createMerchDTO.setRespMsg("Successfully Completed");
			
		}catch(Exception e){
			e.printStackTrace();
		}
		log.info("create merchant : completed process"+createMerchDTO);
		return createMerchDTO;
	}
}
