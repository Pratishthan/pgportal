package com.fonepaisa.portal.impl.batch;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.common.UploadUtil;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.db.core.User_wallet_details;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.BulkUserActOrDeactDTO;
import com.fonepaisa.portal.dto.process.UserActOrDeactData;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class BulkUserDeactivateImpl extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger log = Logger.getLogger(BulkUserDeactivateImpl.class);

	@Override
	public String getType() {
		return BatchConstants.BULK_USER_DEACTVIATE;
	}

	@Override
	public String getHash(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		BulkUserActOrDeactDTO request=(BulkUserActOrDeactDTO)ioMsg;
		log.info("Validate Request for Add");
		if(CommonUtil.isSet(request.getSign())==false){
			CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
			CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
			CommonUtil.validateNonMandatoryInput(request.getRequest_id(), TypeConstants.BATCH_ID_LENGTH,PortalException.REQEST_ID_INVALID);
			if(CommonUtil.isSet(request.getId())==false){
				request.setId(request.getInstn_id());
			}
			if(CommonUtil.isSet(request.getMerchant_id())==false){
				request.setMerchant_id(request.getInstn_id());
			}
		}else{
			CommonUtil.validateMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_PROG_ID);
			CommonUtil.validateMandatoryInput(request.getRequest_id(), TypeConstants.BATCH_ID_LENGTH,PortalException.REQEST_ID_INVALID);

			if(CommonUtil.isSet(request.getMerchant_id())){
				if( ! CommonUtil.validateInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH )){
					throw new PortalException(PortalException.INVALID_MERCHANT_ID);
				}
			}

			if(!request.getId().equals(request.getMerchant_id())){
				log.info("Authorization of Institution");
				if (AuthUtil.doesInstnPermissionExist(portalSession,request.getId(),request.getMerchant_id())){
					throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
				}
			}
		}

		if (CommonUtil.isSet(request.getRequest_id())==false){
			if(request.getSign() == null || request.getSign().trim().isEmpty()){
				Calendar cal = Calendar.getInstance();
				request.setRequest_id(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
			}
		}

		CommonUtil.validateMandatoryInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		log.info("Validate Request for Add completed");
		return;
	}

	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg,JSONArray requestsArray)
					throws PortalException {
		log.debug("fetch result set");
		BulkUserActOrDeactDTO reqMsg=(BulkUserActOrDeactDTO)ioMsg;

		log.debug("fetch result upload request");
		ArrayList<UserActOrDeactData> requests = (ArrayList<UserActOrDeactData>) CommonUtil.generateArrayListFromJsonArray(requestsArray, UserActOrDeactData.class, portalSession);
		HashMap<String, Integer> hashmap = new HashMap<>();
		for(int i=0;i<requests.size();i++){
			if(hashmap.containsKey(requests.get(i).getUser_id())){
				UserActOrDeactData UserActOrDeactData = requests.get(i);
				UserActOrDeactData.setResp_code(PortalException.DUPLICATE_USER_ID);
				requests.set(i,UserActOrDeactData);
				Integer mainIndex = hashmap.get(requests.get(i).getUser_id());
				UserActOrDeactData UserActOrDeactDataMainObj = requests.get(mainIndex);
				UserActOrDeactDataMainObj.setResp_code(PortalException.DUPLICATE_USER_ID);
				requests.set(mainIndex,UserActOrDeactDataMainObj);
			}else{
				hashmap.put(requests.get(i).getUser_id(), i);
			}
		}
		reqMsg.setRequests(requests);
		return;
	}


	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg){
		BulkUserActOrDeactDTO reqMsg=(BulkUserActOrDeactDTO)ioMsg;
		return reqMsg.getRequests();
	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		UserActOrDeactData rec= (UserActOrDeactData) ioMsg;
		BulkUserActOrDeactDTO request=(BulkUserActOrDeactDTO) portalSession.getMesgData();
		if(CommonUtil.isSet(rec.getResp_code())){
			if(rec.getResp_code().equals(PortalException.DUPLICATE_USER_ID)  && request.getMerchant_id().equals(Constants.BAGRI) ) {
				throw new PortalException(PortalException.DUPLICATE_FARMER);
			}
			throw new PortalException(rec.getResp_code());
		}
		log.debug("validate record add "+rec.toString());
		CommonUtil.validateMandatoryInput(rec.getUser_id(), TypeConstants.USER_ID_LENGTH, PortalException.REGISTRATION_NO_INVALID);
		try{
			UserUtil.getUserDetailsOnFMTID(portalSession, request.getMerchant_id(), rec.getUser_id());
		}catch(Exception e ){
			if(e.getMessage().equals(PortalException.USER_ID_INVALID)){
				if(request.getMerchant_id().equals(Constants.BAGRI)) {
					throw new PortalException(PortalException.NO_FARMER_CREATED_WITH_REG_NO);
				}else {
					throw e;	
				}
			}else{
				throw e;
			}
		}
		if(!UserUtil.checkIfUserActive(portalSession,request.getMerchant_id(),rec.getUser_id())){
			if(request.getMerchant_id().equals(Constants.BAGRI)){
				throw new PortalException(PortalException.FARMER_ALREADY_INACTIVE);
			}else{
				throw new PortalException(PortalException.USER_ID_ALREADY_INACTIVE);
			}
		}
		log.debug("validate record add done "+rec.toString());
		return;
	}

	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.info("pre add request");
		return;
	}

	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {

		return;
	}
	@SuppressWarnings("unchecked")
	@Override
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		UserActOrDeactData rec= (UserActOrDeactData) ioMsg;
		BulkUserActOrDeactDTO request=(BulkUserActOrDeactDTO) portalSession.getMesgData();
		if(!UserUtil.checkIfUserActive(portalSession,request.getMerchant_id(),rec.getUser_id())){
			if(request.getMerchant_id().equals(Constants.BAGRI)){
				throw new PortalException(PortalException.FARMER_ALREADY_INACTIVE);
			}else{
				throw new PortalException(PortalException.USER_ID_ALREADY_INACTIVE);
			}
		}else{
			if(UserUtil.deactivateUser(portalSession, request.getMerchant_id(), 
					rec.getUser_id(), request)){
				try {
					Uaut_Table uaut = UserUtil.getUserDetailsOnFMTID(portalSession, request.getMerchant_id(), rec.getUser_id());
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
	public void validateRecordForModify(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void validateRequestForModify(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void validateRequestForProcess(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void validateRequestForExecute(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}



	@Override
	public void preModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {

	}

	@Override
	public void postModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {

	}

	@Override
	public void preProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void postProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@SuppressWarnings("unchecked")
	@Override
	public void modifyRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void validateRecordForProcess(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void processRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}
	@Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		BatchProcessMetaVO batchProcessMetaVo=new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(BulkUserActOrDeactDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setResultSetClass(UserActOrDeactData.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		return batchProcessMetaVo;
	}

	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
					throws PortalException {
		return ((BulkUserActOrDeactDTO) batchIOMsg).getMerchant_id();
	}

}
