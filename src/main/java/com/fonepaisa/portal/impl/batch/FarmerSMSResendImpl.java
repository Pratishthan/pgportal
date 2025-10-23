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
import com.fonepaisa.portal.db.core.User_wallet_details;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.FarmerSMSResendDTO;
import com.fonepaisa.portal.dto.process.FarmerDataForResend;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class FarmerSMSResendImpl extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger log = Logger.getLogger(FarmerSMSResendImpl.class);

	@Override
	public String getType() {
		return BatchConstants.FARMER_RESEND_SMS;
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
		FarmerSMSResendDTO request=(FarmerSMSResendDTO)ioMsg;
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
		FarmerSMSResendDTO reqMsg=(FarmerSMSResendDTO)ioMsg;
		ArrayList<FarmerDataForResend> requests = (ArrayList<FarmerDataForResend>) CommonUtil.generateArrayListFromJsonArray(requestsArray, FarmerDataForResend.class, portalSession);
		HashMap<String, Integer> hashmap = new HashMap<>();
		for(int i=0;i<requests.size();i++){
			if(hashmap.containsKey(requests.get(i).getRegistration_no())){
				FarmerDataForResend FarmerDataForResend = requests.get(i);
				FarmerDataForResend.setResp_code(PortalException.DUPLICATE_FARMER);
				requests.set(i,FarmerDataForResend);
				Integer mainIndex = hashmap.get(requests.get(i).getRegistration_no());
				FarmerDataForResend FarmerDataForResendMainObj = requests.get(mainIndex);
				FarmerDataForResendMainObj.setResp_code(PortalException.DUPLICATE_FARMER);
				requests.set(mainIndex,FarmerDataForResendMainObj);
			}else{
				hashmap.put(requests.get(i).getRegistration_no(), i);
			}
		}
		reqMsg.setRequests(requests);
		return;
	}

	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg){
		FarmerSMSResendDTO reqMsg=(FarmerSMSResendDTO)ioMsg;
		return reqMsg.getRequests();
	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		FarmerDataForResend rec= (FarmerDataForResend) ioMsg;
		FarmerSMSResendDTO request=(FarmerSMSResendDTO) portalSession.getMesgData();
		if(CommonUtil.isSet(rec.getResp_code())){
			throw new PortalException(rec.getResp_code());
		}
		log.debug("validate record add "+rec.toString());
		CommonUtil.validateMandatoryInput(rec.getRegistration_no(), TypeConstants.AADHAR_LENGTH, PortalException.REGISTRATION_NO_INVALID);
		if(CommonUtil.isSet(rec.getRegistration_no())){
			if(CommonUtil.regexValidation(rec.getRegistration_no(),Constants.INVALID_ALPHA_NUMERIC)||
					rec.getRegistration_no().length()>TypeConstants.AADHAR_LENGTH){
				throw new PortalException(PortalException.REGISTRATION_NO_INVALID);
			}
		}
		try{
			UserUtil.getUserDetailsOnFMTID(portalSession, request.getMerchant_id(), rec.getRegistration_no());
		}catch(Exception e ){
			if(e.getMessage().equals(PortalException.USER_ID_INVALID)){
				throw new PortalException(PortalException.NO_FARMER_CREATED_WITH_REG_NO);
			}else{
				throw e;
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
		FarmerDataForResend rec= (FarmerDataForResend) ioMsg;
		FarmerSMSResendDTO request=(FarmerSMSResendDTO) portalSession.getMesgData();
		User_wallet_details user_details  = UserUtil.getUserWalletDetailsOnFMTID(portalSession,
				request.getMerchant_id(),rec.getRegistration_no());
		try {
			JSONArray notifCoordinates = new JSONArray();
			if(CommonUtil.isSet(user_details.getEmail_id())){
				NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
				coordinate1.setType("E");
				coordinate1.setId_1(user_details.getEmail_id());
				notifCoordinates.add(coordinate1);
			}
			if(CommonUtil.isSet(user_details.getMobile_num())){
				NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
				coordinate1.setType("M");
				coordinate1.setId_1(user_details.getMobile_num());
				notifCoordinates.add(coordinate1);
			}
			Boolean status = CommonUtil.sendToNotificationServer(CommonUtil.createJsonObjFromObj(user_details)
					, notifCoordinates, Constants.RESEND_FARMER_ONBOARDING_NOTIF, request.getMerchant_id());
			if(status){
				log.debug("notification sent successfully");
				return;
			}else{
				log.debug("notification failed top send ");
				throw new PortalException(PortalException.FAILED_TO_NOTIFY);
			}
		} catch (Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.FAILED_TO_NOTIFY);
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
		batchProcessMetaVo.setMessageClass(FarmerSMSResendDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setResultSetClass(FarmerDataForResend.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		return batchProcessMetaVo;
	}

	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
					throws PortalException {
		return ((FarmerSMSResendDTO)batchIOMsg).getMerchant_id();
	}

}
