package com.fonepaisa.portal.impl.batch;

import java.io.IOException;
import java.math.BigDecimal;
import java.security.MessageDigest;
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
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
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
import com.fonepaisa.portal.common.WTDUtil;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.CreateSingleUserForMerchDTO;
import com.fonepaisa.portal.dto.process.EditUserForMerch;
import com.fonepaisa.portal.dto.process.FarmerCreationDTO;
import com.fonepaisa.portal.dto.process.FarmerData;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.handler.BaseBatchProcessHandler;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class FarmerCreationImpl extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger log = Logger.getLogger(FarmerCreationImpl.class);

	@Override
	public String getType() {
		return BatchConstants.FARMER_CREATION;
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
		FarmerCreationDTO request=(FarmerCreationDTO)ioMsg;
		log.debug("Validate Request for Add");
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
				log.debug("Authorization of Institution");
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
		wallet_account_master walletDtl=WalletUtil.fetchWallet(portalSession,request.getMerchant_id(),request.getMerchant_id());
		if(walletDtl==null){
			throw new PortalException(PortalException.FEATURE_NOT_ENABLED_FOR_MERCHANT);
		}
		log.debug("Validate Request for Add completed");
		request.setTotal_subsidy(new BigDecimal(0.0));
		request.setReversal_subsidy(new BigDecimal(0.0));
		return;


	}

	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg,JSONArray requestsArray)
					throws PortalException {
		log.debug("fetch result set");
		FarmerCreationDTO reqMsg=(FarmerCreationDTO)ioMsg;
		ArrayList<FarmerData> requests = (ArrayList<FarmerData>) CommonUtil.generateArrayListFromJsonArray(requestsArray, FarmerData.class, portalSession);
		HashMap<String, Integer> hashmap = new HashMap<>();
		for(int i=0;i<requests.size();i++){
			if(hashmap.containsKey(requests.get(i).getRegistration_no())){
				FarmerData farmerData = requests.get(i);
				farmerData.setResp_code(PortalException.DUPLICATE_FARMER);
				requests.set(i,farmerData);
				Integer mainIndex = hashmap.get(requests.get(i).getRegistration_no());
				FarmerData farmerDataMainObj = requests.get(mainIndex);
				farmerDataMainObj.setResp_code(PortalException.DUPLICATE_FARMER);
				requests.set(mainIndex,farmerDataMainObj);
			}else{
				hashmap.put(requests.get(i).getRegistration_no(), i);
			}
		}
		reqMsg.setRequests(requests);
		return;
	}


	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg){
		FarmerCreationDTO reqMsg=(FarmerCreationDTO)ioMsg;
		return reqMsg.getRequests();
	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		FarmerData rec= (FarmerData) ioMsg;
		FarmerCreationDTO request=(FarmerCreationDTO) portalSession.getMesgData();
		if(CommonUtil.isSet(rec.getResp_code())){
			throw new PortalException(rec.getResp_code());
		}
		log.debug("validate record add "+rec.toString());
		CommonUtil.validateMandatoryInput(rec.getMobile_no(), TypeConstants.MOBILE_NO_LENGTH, PortalException.MOBILENUMBER_INVALID);
		CommonUtil.validateMandatoryInput(rec.getName(), TypeConstants.NAME_MAX_LENGTH, PortalException.NAME_INVALID);
		CommonUtil.validateMandatoryInput(rec.getRegistration_no(), TypeConstants.AADHAR_LENGTH, PortalException.REGISTRATION_NO_INVALID);
		if(CommonUtil.isSet(rec.getRegistration_no())){
			if(CommonUtil.regexValidation(rec.getRegistration_no(),Constants.INVALID_ALPHA_NUMERIC)||
					rec.getRegistration_no().length()>TypeConstants.AADHAR_LENGTH){
				throw new PortalException(PortalException.REGISTRATION_NO_INVALID);
			}
		}
		if(CommonUtil.isSet(rec.getName())){
			if(CommonUtil.regexValidation(rec.getName(),Constants.INVALID_ALPHA_NUMERIC_WITH_SPACE)||
					rec.getName().length()>TypeConstants.NAME_MAX_LENGTH){
				throw new PortalException(PortalException.NAME_INVALID);
			}
		}
		if(CommonUtil.isSet(rec.getDistrict_name())){
			if(CommonUtil.regexValidation(rec.getDistrict_name(),Constants.INVALID_ALPHA_NUMERIC_WITH_SPACE)||
					rec.getDistrict_name().length()>TypeConstants.DISTRICT_NAME_MAX_LENGTH){
				throw new PortalException(PortalException.DISTRICT_NAME_INVALID);
			}
		}
		if(CommonUtil.isSet(rec.getBlock_name())){
			if(CommonUtil.regexValidation(rec.getBlock_name(),Constants.INVALID_ALPHA_NUMERIC_WITH_SPACE)||
					rec.getBlock_name().length()>TypeConstants.BLOCK_NAME_MAX_LENGTH){
				throw new PortalException(PortalException.BLOCK_NAME_INVALID);
			}
		}
		if(CommonUtil.isSet(rec.getMobile_no())){
			if(CommonUtil.regexValidation(rec.getMobile_no(),Constants.INVALID_NUMBER_REGEX)||
					rec.getMobile_no().length()!=TypeConstants.MOBILE_NO_LENGTH){
				throw new PortalException(PortalException.MOBILENUMBER_INVALID);
			}
		}
		if (rec.getSubsidy_approved()==null || rec.getSubsidy_approved().compareTo(CommonUtil.initAmount())<0){
			throw new PortalException(PortalException.INVALID_SUBSIDY_AMOUNT);
		}
		request.setTotal_subsidy(request.getTotal_subsidy().add(rec.getSubsidy_approved()));
		log.debug("total sum "+request.getTotal_subsidy());
		log.debug("validate record add done "+rec.toString());
		return;
	}

	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		FarmerCreationDTO request=(FarmerCreationDTO)batchIOMsg;

		ProcessAcctTxnVo procAcct = new ProcessAcctTxnVo();
		procAcct.setTxn_type(Constants.DR_IND);
		procAcct.setAcct_type(AATMAConstants.WALLET.charAt(0));
		procAcct.setInstn_id(request.getMerchant_id());
		procAcct.setAcct_fmt_id(request.getMerchant_id());
		procAcct.setTran_amt(request.getTotal_subsidy().doubleValue());
		procAcct.setTrial_flg(AATMAConstants.TRIAL_FLAG_CASHOUT.charAt(0));
		procAcct.setRemarks(Constants.MASTER_WALLET_DEBIT_MSG+request.getRequest_id());
		procAcct.setEvent_id(AATMAConstants.LIMIT_RESET);
		procAcct.setPayment_reference(request.getRequest_id());
		log.debug("process act data "+procAcct.toString());
		aatmaUtil.processAcctTrxn(portalSession,procAcct);
		log.debug("process act data after process "+procAcct.toString());
		request.setReversal_subsidy(new BigDecimal(0.0));		
		if(procAcct.getResponse_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
			log.info("Successfully debited");
		}else if (request.getMerchant_id().equals(Constants.BAGRI)){
			throw new PortalException(PortalException.INSUFFICENT_BAGRI_FUND);
		}else{
			throw new PortalException(PortalException.FAILED_TO_DEBIT_WALLET);
		}

		return;
	}

	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {

		FarmerCreationDTO request=(FarmerCreationDTO)batchIOMsg;
		if(request.getReversal_subsidy().compareTo(CommonUtil.initAmount())!=0){
			ProcessAcctTxnVo procAcct = new ProcessAcctTxnVo();
			procAcct.setAcct_type(AATMAConstants.WALLET.charAt(0));
			procAcct.setInstn_id(request.getMerchant_id());
			procAcct.setAcct_fmt_id(request.getMerchant_id());
			procAcct.setTrial_flg(AATMAConstants.TRIAL_FLAG_CASHOUT.charAt(0));
			if(request.getReversal_subsidy().compareTo(CommonUtil.initAmount())>0){
				procAcct.setTxn_type(Constants.CR_IND);
				procAcct.setTran_amt(request.getReversal_subsidy().doubleValue());
				procAcct.setRemarks(Constants.FARMER_LIMIT_CB_CREDIT_MSG+request.getRequest_id());
				procAcct.setEvent_id(AATMAConstants.LIMIT_RESET);
			}else{
				procAcct.setTxn_type(Constants.DR_IND);
				procAcct.setTran_amt(request.getReversal_subsidy().doubleValue());
				procAcct.setRemarks(Constants.FARMER_LIMIT_CB_DEBIT_MSG+request.getRequest_id());
				procAcct.setEvent_id(AATMAConstants.LIMIT_RESET);
			}
			procAcct.setPayment_reference(request.getRequest_id());
			log.debug("process act data "+procAcct.toString());
			aatmaUtil.processAcctTrxn(portalSession,procAcct);
			log.debug("process act data after process "+procAcct.toString());
			request.setReversal_subsidy(new BigDecimal(0.0));		
			if(procAcct.getResponse_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
				log.info("Successfully Credited");
			}else{
				CommonUtil.sendOperationsEmail(CommonUtil.createJsonObjFromObj(procAcct)
						, Constants.MASTER_WALLET_RECREDIT_FAILED);
			}
		}else{
			log.info("No amount to be returned");
		}

		BigDecimal TBRAmt =  new BigDecimal(0);
		//Iterator<FarmerData> itr = request.getRequests().iterator();
		for(int i=0;i<request.getRequests().size();i++){
			FarmerData farmerData =  request.getRequests().get(i);
			if(CommonUtil.hasEditError(farmerData)){
				if(WTDUtil.checkIfTranExists(portalSession,
						request.getRequest_id(),farmerData.getRegistration_no(),
						AATMAConstants.LIMIT_RESET,null,farmerData.getSubsidy_approved().doubleValue())){
					log.info("had failure before but now success so resetting the status");
					farmerData.set_status_flg(BaseBatchProcessHandler.EDITED_SUCCESSFULLY);
					request.getRequests().set(i,farmerData);
				}else{
					TBRAmt = TBRAmt.add(farmerData.subsidy_approved);
				}
			}
		}
		if(TBRAmt.compareTo(CommonUtil.initAmount())!=0){
			ProcessAcctTxnVo procAcct = new ProcessAcctTxnVo();
			procAcct.setAcct_type(AATMAConstants.WALLET.charAt(0));
			procAcct.setInstn_id(request.getMerchant_id());
			procAcct.setAcct_fmt_id(request.getMerchant_id());
			procAcct.setTrial_flg(AATMAConstants.TRIAL_FLAG_CASHOUT.charAt(0));
			if(TBRAmt.compareTo(CommonUtil.initAmount())>0){
				procAcct.setTxn_type(Constants.CR_IND);
				procAcct.setTran_amt(TBRAmt.doubleValue());
				procAcct.setRemarks(Constants.FAILURE_REV_WALLET_CREDIT_MSG+request.getRequest_id());
				procAcct.setEvent_id(AATMAConstants.LIMIT_RESET);
			}else{
				procAcct.setTxn_type(Constants.DR_IND);
				procAcct.setTran_amt(TBRAmt.doubleValue());
				procAcct.setRemarks(Constants.FAILURE_REV_WALLET_DEBIT_MSG+request.getRequest_id());
				procAcct.setEvent_id(AATMAConstants.LIMIT_RESET);
			}
			procAcct.setPayment_reference(request.getRequest_id());
			log.debug("process act data "+procAcct.toString());
			aatmaUtil.processAcctTrxn(portalSession,procAcct);
			log.debug("process act data after process "+procAcct.toString());
			request.setReversal_subsidy(new BigDecimal(0.0));		
			if(procAcct.getResponse_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
				log.info("Successfully Credited");
			}else{
				CommonUtil.sendOperationsEmail(CommonUtil.createJsonObjFromObj(procAcct)
						, Constants.MASTER_WALLET_RECREDIT_FAILED);
			}
		}else{
			log.info("No amount to be returned");
		}
		return;
	}
	@SuppressWarnings("unchecked")
	@Override
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		FarmerData rec= (FarmerData) ioMsg;
		log.error("rec start "+rec.getRegistration_no());
		FarmerCreationDTO request=(FarmerCreationDTO) portalSession.getMesgData();
		CreateSingleUserForMerchDTO csufm= new CreateSingleUserForMerchDTO();

		//user login data
		csufm.setInstn_id(request.getInstn_id());
		csufm.setUser_id(request.getUser_id());
		csufm.setToken(request.getToken());

		csufm.setMerchantId_TBC(request.getMerchant_id());
		csufm.setAadhaar_no(rec.getRegistration_no());
		csufm.setUser_id_TBC(rec.getRegistration_no());
		csufm.setMobileNo_TBC(rec.getMobile_no());
		String def_pass =  "111111";
		try{
			byte byt[] = def_pass.getBytes();
			MessageDigest mdigest;
			mdigest = MessageDigest.getInstance("SHA-1");
			for (int i = 0; i < 3; i++) {
				byt = mdigest.digest(byt);
			}
			String str = CommonUtil.bytesToHexString(byt);
			csufm.setPassword_TBC(str);
		}catch(Exception e ){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			csufm.setPassword_TBC(def_pass);
		}
		if(CommonUtil.isSet(rec.getName())){
			csufm.setName_TBC(rec.getName());;
		}
		if(CommonUtil.isSet(rec.getDistrict_name())){
			csufm.setDistrict_name_TBC(rec.getDistrict_name());;
		}
		if(CommonUtil.isSet(rec.getBlock_name())){
			csufm.setBlock_name_TBC(rec.getBlock_name());
		}
		csufm.setUser_category(Constants.FERT_MERCHANT_USER_CATEGORY);
		csufm.setUser_category_desc(Constants.FERT_MERCHANT_CATEGORY_DESCRIPTION);
		csufm.setAddWallet_TBC(Constants.YES);
		csufm.setRole_TBC(Constants.CONSUMER_ROLE);
		csufm.setBatch_id(request.getRequest_id());
		csufm.setInit_wallet_amt(rec.getSubsidy_approved().doubleValue());
		log.debug("creating user for data "+csufm.toString());
		try{
			aatmaUtil.createUserForMerch(portalSession, csufm);
			log.error("rec c resp "+rec.getRegistration_no());
			if(csufm.getRespCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
				try {
					JSONArray notifCoordinates = new JSONArray();

					if(CommonUtil.isSet(csufm.getEmail_TBC())){
						NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
						coordinate1.setType("E");
						coordinate1.setId_1(csufm.getEmail_TBC());
						notifCoordinates.add(coordinate1);
					}
					if(CommonUtil.isSet(csufm.getMobileNo_TBC())){
						NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
						coordinate1.setType("M");
						coordinate1.setId_1(csufm.getMobileNo_TBC());
						notifCoordinates.add(coordinate1);
					}
					log.error("rec notif start "+rec.getRegistration_no());
					CommonUtil.asyncSendToNotificationServer(CommonUtil.createJsonObjFromObj(csufm)
							, notifCoordinates, Constants.FARMER_ONBOARDING_NOTIF, request.getMerchant_id());
					log.error("rec notif stop "+rec.getRegistration_no());
				} catch (Exception e) {
					log.error(LoggerUtil.getStackTrace(e, portalSession));
				}
				return;
			}else if(csufm.getRespCode().equals(AATMAConstants.DUPLICATE_USER)){

				EditUserForMerch edfm= new EditUserForMerch();

				//user login data
				edfm.setInstn_id(request.getInstn_id());
				edfm.setUser_id(request.getUser_id());
				edfm.setToken(request.getToken());

				edfm.setMerchantId_TBE(request.getMerchant_id());
				edfm.setAadhaar_no(rec.getRegistration_no());
				edfm.setUser_id_TBE(rec.getRegistration_no());
				edfm.setMobileNo_TBE(rec.getMobile_no());
				if(CommonUtil.isSet(rec.getName())){
					edfm.setName_TBE(rec.getName());;
				}
				if(CommonUtil.isSet(rec.getDistrict_name())){
					edfm.setDistrict_name_TBE(rec.getDistrict_name());;
				}
				if(CommonUtil.isSet(rec.getBlock_name())){
					edfm.setBlock_name_TBE(rec.getBlock_name());
				}
				edfm.setUser_category(Constants.FERT_MERCHANT_USER_CATEGORY);
				edfm.setUser_category_desc(Constants.FERT_MERCHANT_CATEGORY_DESCRIPTION);
				edfm.setRole_TBE(Constants.CONSUMER_ROLE);
				edfm.setInitialise_wallet_bal(Constants.YES);
				edfm.setInit_wallet_amt(rec.getSubsidy_approved().doubleValue());
				edfm.setBatch_id(request.getRequest_id());
				log.debug("creating user for data "+edfm.toString());
				aatmaUtil.editUserForMerch(portalSession, edfm);
				if(edfm.getRespCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
					if(edfm.getPrev_wallet_amt_dr_cr_ind().equals(Constants.DR_IND)){
						request.setReversal_subsidy(request.getReversal_subsidy().subtract(rec.getSubsidy_approved()));
					}else{
						request.setReversal_subsidy(request.getReversal_subsidy().add(rec.getSubsidy_approved()));
					}
					try {
						JSONArray notifCoordinates = new JSONArray();
						if(CommonUtil.isSet(edfm.getEmail_TBE())){
							NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
							coordinate1.setType("E");
							coordinate1.setId_1(edfm.getEmail_TBE());
							notifCoordinates.add(coordinate1);
						}
						if(CommonUtil.isSet(edfm.getMobileNo_TBE())){
							NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
							coordinate1.setType("M");
							coordinate1.setId_1(edfm.getMobileNo_TBE());
							notifCoordinates.add(coordinate1);
						}
						CommonUtil.asyncSendToNotificationServer(CommonUtil.createJsonObjFromObj(edfm)
								, notifCoordinates, Constants.FARMER_EDIT_NOTIF, request.getMerchant_id());

					} catch (Exception e) {
						log.error(LoggerUtil.getStackTrace(e, portalSession));
					}
					return;
				}else {
					//request.setReversal_subsidy(request.getReversal_subsidy().add(rec.getSubsidy_approved()));
					throw new PortalException(PortalException.SYSTEM_ERROR);
				}
			}else if(csufm.getRespCode().equals(AATMAConstants.DUPLICATE_AADHAAR_ID)){
				//request.setReversal_subsidy(request.getReversal_subsidy().add(rec.getSubsidy_approved()));
				throw new PortalException(PortalException.DUPLICATE_FARMER_ID);
			}else {
				//request.setReversal_subsidy(request.getReversal_subsidy().add(rec.getSubsidy_approved()));
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
		}catch (PortalException e){
			//request.setReversal_subsidy(request.getReversal_subsidy().add(rec.getSubsidy_approved()));
			throw e;
		}catch(Exception e ){
			//request.setReversal_subsidy(request.getReversal_subsidy().add(rec.getSubsidy_approved()));
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}


	@Override
	public void validateRecordForModify(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		FarmerData rec= (FarmerData) ioMsg;
		FarmerCreationDTO request=(FarmerCreationDTO) portalSession.getMesgData();
		log.debug("validate record add "+rec.toString());
		CommonUtil.validateMandatoryInput(rec.getMobile_no(), TypeConstants.MOBILE_NO_LENGTH, PortalException.MOBILENUMBER_INVALID);
		CommonUtil.validateMandatoryInput(rec.getName(), TypeConstants.NAME_MAX_LENGTH, PortalException.NAME_INVALID);
		CommonUtil.validateMandatoryInput(rec.getRegistration_no(), TypeConstants.AADHAR_LENGTH, PortalException.REGISTRATION_NO_INVALID);
		try{
			UserUtil.getUserDetailsOnFMTID(portalSession, request.getMerchant_id(), rec.getRegistration_no());
		}catch(Exception e ){
			if(e.getMessage().equals(PortalException.USER_ID_INVALID)){
				throw new PortalException(PortalException.NO_FARMER_CREATED_WITH_REG_NO);
			}else{
				throw e;
			}
		}
		if(CommonUtil.isSet(rec.getRegistration_no())){
			if(CommonUtil.regexValidation(rec.getRegistration_no(),Constants.INVALID_ALPHA_NUMERIC)||
					rec.getRegistration_no().length()>TypeConstants.AADHAR_LENGTH){
				throw new PortalException(PortalException.REGISTRATION_NO_INVALID);
			}
		}
		if(CommonUtil.isSet(rec.getName())){
			if(CommonUtil.regexValidation(rec.getName(),Constants.INVALID_ALPHA_NUMERIC_WITH_SPACE)||
					rec.getName().length()>TypeConstants.NAME_MAX_LENGTH){
				throw new PortalException(PortalException.NAME_INVALID);
			}
		}
		if(CommonUtil.isSet(rec.getDistrict_name())){
			if(CommonUtil.regexValidation(rec.getDistrict_name(),Constants.INVALID_ALPHA_NUMERIC_WITH_SPACE)||
					rec.getDistrict_name().length()>TypeConstants.DISTRICT_NAME_MAX_LENGTH){
				throw new PortalException(PortalException.DISTRICT_NAME_INVALID);
			}
		}
		if(CommonUtil.isSet(rec.getBlock_name())){
			if(CommonUtil.regexValidation(rec.getBlock_name(),Constants.INVALID_ALPHA_NUMERIC_WITH_SPACE)||
					rec.getBlock_name().length()>TypeConstants.BLOCK_NAME_MAX_LENGTH){
				throw new PortalException(PortalException.BLOCK_NAME_INVALID);
			}
		}
		if(CommonUtil.isSet(rec.getMobile_no())){
			if(CommonUtil.regexValidation(rec.getMobile_no(),Constants.INVALID_NUMBER_REGEX)||
					rec.getMobile_no().length()!=TypeConstants.MOBILE_NO_LENGTH){
				throw new PortalException(PortalException.MOBILENUMBER_INVALID);
			}
		}

		log.debug("validate record add done "+rec.toString());
		return;		
	}

	@Override
	public void validateRequestForModify(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		FarmerCreationDTO request=(FarmerCreationDTO)ioMsg;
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
		wallet_account_master walletDtl=WalletUtil.fetchWallet(portalSession,request.getMerchant_id(),request.getMerchant_id());
		if(walletDtl==null){
			throw new PortalException(PortalException.FEATURE_NOT_ENABLED_FOR_MERCHANT);
		}
		log.info("Validate Request for Add completed");
		return;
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
		FarmerData rec= (FarmerData) ioMsg;
		FarmerCreationDTO request=(FarmerCreationDTO) portalSession.getMesgData();
		EditUserForMerch edfm= new EditUserForMerch();

		//user login data
		edfm.setInstn_id(request.getInstn_id());
		edfm.setUser_id(request.getUser_id());
		edfm.setToken(request.getToken());

		edfm.setMerchantId_TBE(request.getMerchant_id());
		edfm.setAadhaar_no(rec.getRegistration_no());
		edfm.setUser_id_TBE(rec.getRegistration_no());
		edfm.setMobileNo_TBE(rec.getMobile_no());
		/*String def_pass =  "111111";
		try{
				byte byt[] = def_pass.getBytes();
	            MessageDigest mdigest;
				mdigest = MessageDigest.getInstance("SHA-1");
				for (int i = 0; i < 3; i++) {
		             byt = mdigest.digest(byt);
				}
		        String str = CommonUtil.bytesToHexString(byt);
		        edfm.setPassword_TBE(str);
		}catch(Exception e ){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			edfm.setPassword_TBE(def_pass);
		}*/
		if(CommonUtil.isSet(rec.getName())){
			edfm.setName_TBE(rec.getName());;
		}
		if(CommonUtil.isSet(rec.getDistrict_name())){
			edfm.setDistrict_name_TBE(rec.getDistrict_name());;
		}
		if(CommonUtil.isSet(rec.getBlock_name())){
			edfm.setBlock_name_TBE(rec.getBlock_name());
		}
		edfm.setUser_category(Constants.FERT_MERCHANT_USER_CATEGORY);
		edfm.setUser_category_desc(Constants.FERT_MERCHANT_CATEGORY_DESCRIPTION);
		edfm.setAddWallet_TBE(Constants.YES);
		edfm.setRole_TBE(Constants.CONSUMER_ROLE);
		log.debug("creating user for data "+edfm.toString());
		try{
			aatmaUtil.editUserForMerch(portalSession, edfm);
			if(edfm.getRespCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
				try {
					JSONArray notifCoordinates = new JSONArray();

					if(CommonUtil.isSet(edfm.getEmail_TBE())){
						NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
						coordinate1.setType("E");
						coordinate1.setId_1(edfm.getEmail_TBE());
						notifCoordinates.add(coordinate1);
					}
					if(CommonUtil.isSet(edfm.getMobileNo_TBE())){
						NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
						coordinate1.setType("M");
						coordinate1.setId_1(edfm.getMobileNo_TBE());
						notifCoordinates.add(coordinate1);
					}
					CommonUtil.asyncSendToNotificationServer(CommonUtil.createJsonObjFromObj(edfm)
							, notifCoordinates, Constants.FARMER_EDIT_NOTIF, request.getMerchant_id());

				} catch (Exception e) {
					log.error(LoggerUtil.getStackTrace(e, portalSession));
				}
				return;
			}else {
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
		}catch (PortalException e){
			throw e;
		}catch(Exception e ){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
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
		batchProcessMetaVo.setMessageClass(FarmerCreationDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setResultSetClass(FarmerData.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		return batchProcessMetaVo;
	}

	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
					throws PortalException {
		return ((FarmerCreationDTO)batchIOMsg).getMerchant_id();
	}

}
