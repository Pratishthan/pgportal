package com.fonepaisa.portal.impl.process;


import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.UserDeactivateDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class UserDeactivateImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(UserDeactivateImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.USER_DEACTVIATE;
	}
	@Override
	public String getHash(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		UserDeactivateDTO request =  (UserDeactivateDTO) ioMsg;
		return request.getReq_user_id() + Constants.HASH_DELIMITER;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		UserDeactivateDTO request =  (UserDeactivateDTO) ioMsg;
		CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
		CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
		//check if user is authorized
		if (PropertyImpl.isOperations(portalSession, request.getInstn_id())==false){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		// Remarks non mandatory
		/*Validate if PG exists in EPGM*/
		try{
			if(!UserUtil.checkIfUserActive(portalSession,request.getMerchant_id(),request.getReq_user_id())){
				if(request.getMerchant_id().equals(Constants.BAGRI)){
					throw new PortalException(PortalException.FARMER_ALREADY_INACTIVE);
				}else{
					throw new PortalException(PortalException.USER_ID_ALREADY_INACTIVE);
				}
			}else{
				log.info("user inactive so considering");
			}
		}catch(PortalException e){
			if(e.getMessage().equals(PortalException.USER_ID_INVALID)){
				if(request.getMerchant_id().equals(Constants.BAGRI)){
					throw new PortalException(PortalException.FARMER_NOT_EXISTS_IN_SYSTEM);
				}else{
					throw e;
				}
			}else{
				throw e;
			}
		}
		return;
		
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		UserDeactivateDTO request =  (UserDeactivateDTO) ioMsg;
		if(!UserUtil.checkIfUserActive(portalSession,request.getMerchant_id(),request.getReq_user_id())){
			if(request.getMerchant_id().equals(Constants.BAGRI)){
				throw new PortalException(PortalException.FARMER_ALREADY_INACTIVE);
			}else{
				throw new PortalException(PortalException.USER_ID_ALREADY_INACTIVE);
			}
		}else{
			if(UserUtil.deactivateUser(portalSession, request.getMerchant_id(), 
					request.getReq_user_id(), request)){
				try {
					Uaut_Table uaut = UserUtil.getUserDetailsOnFMTID(portalSession, request.getMerchant_id(), request.getReq_user_id());
		    		JSONArray notifCoordinates = new JSONArray();
		    		
		    		if(CommonUtil.isSet(uaut.getEmail_id())){
			            NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
				        coordinate1.setType("E");
				        coordinate1.setId_1(uaut.getEmail_id());
				        notifCoordinates.add(coordinate1);
		    		}
		    		if(CommonUtil.isSet(uaut.getMobile_num())){
			            NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
				        coordinate1.setType("M");
				        coordinate1.setId_1(uaut.getMobile_num());
				        notifCoordinates.add(coordinate1);
		    		}
			        Boolean status = CommonUtil.sendToNotificationServer(CommonUtil.createJsonObjFromObj(uaut)
			        		, notifCoordinates, Constants.FARMER_DEACTIVATE_NOTIF, request.getMerchant_id());
			        if(status){
			        	log.debug("notification sent successfully");
			        }else{
			        	log.debug("notification sending failed");
			        }
				} catch (Exception e) {
					log.error(LoggerUtil.getStackTrace(e, portalSession));
				}
				return;
			}else{
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
		}
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		entityKeys.add("req_user_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(UserDeactivateDTO.class);
		return processMetaVO;
	}
	
}
