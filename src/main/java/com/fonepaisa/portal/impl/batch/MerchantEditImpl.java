package com.fonepaisa.portal.impl.batch;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.aatma.vo.ActivateUserVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.CreateMerchantDTO;
import com.fonepaisa.fpportal.dto.FetchAutoSuggestDTO;
import com.fonepaisa.fpportal.dto.GenerateMerchIdDTO;
import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.fpportal.dto.NotifyNewMerchantDTO;
import com.fonepaisa.fpportal.dto.UpsertFormDTO;
import com.fonepaisa.fpportal.entity.EDT;
import com.fonepaisa.fpportal.entity.Intimation_Event_Mapper;
import com.fonepaisa.fpportal.entity.Mof;
import com.fonepaisa.fpportal.handler.ActivateUserHandler;
import com.fonepaisa.fpportal.handler.CreateMerchantHandler;
import com.fonepaisa.fpportal.handler.FetchAutoSuggestHandler;
import com.fonepaisa.fpportal.handler.GenerateMerchId;
import com.fonepaisa.fpportal.handler.NotifyNewMerchHandler;
import com.fonepaisa.fpportal.handler.UpsertFormHandler;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.common.UploadUtil;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.BRL;
import com.fonepaisa.portal.db.core.IMT;
import com.fonepaisa.portal.db.core.INMT;
import com.fonepaisa.portal.db.core.LEMT;
import com.fonepaisa.portal.db.core.MPT;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.Merchant_Store_Table;
import com.fonepaisa.portal.db.core.PG_MPT;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.CreateSingleUserForMerchDTO;
import com.fonepaisa.portal.dto.process.FarmerCreationDTO;
import com.fonepaisa.portal.dto.process.FarmerData;
import com.fonepaisa.portal.dto.process.MerchantCreationDTO;
import com.fonepaisa.portal.dto.process.MerchantData;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

@Component
public class MerchantEditImpl extends BaseBatchProcessImpl implements BatchProcessRequestInterface{

	@Autowired
	AATMAUtil aatmaUtil;
	@Autowired
	GenerateMerchId generateMerchId;
	@Autowired
	CreateMerchantHandler createMerchantHandler;
	@Autowired
	UpsertFormHandler upsertFormHandler;
	@Autowired
	NotifyNewMerchHandler notifyNewMerchHandler;
	@Autowired
	ActivateUserHandler activateUserHandler;
	@Autowired
	FetchAutoSuggestHandler fetchAutoSuggestHandler;
	@Autowired
	UautDAO uautDAO;
	
	private static Logger log = Logger.getLogger(MerchantEditImpl.class);
	
	static JSONObject mer_d;
	static int mCount;
	static String fId="";
	static String comp_reg_num="";
	
	@Override
	public String getType() {
		return BatchConstants.MERCHANT_EDIT;
	}

	@Override
	public String getHash(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		return null;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		MerchantCreationDTO request=(MerchantCreationDTO)ioMsg;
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
		MerchantCreationDTO reqMsg=(MerchantCreationDTO)ioMsg;
		ArrayList<MerchantData> requests = (ArrayList<MerchantData>) CommonUtil.generateArrayListFromJsonArray(requestsArray,MerchantData.class, portalSession);
		reqMsg.setRequests(requests);
		return;
	}

    
    public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
            PortalSession portalSession, BatchProcessDTO ioMsg){
    	MerchantCreationDTO reqMsg=(MerchantCreationDTO)ioMsg;
        return reqMsg.getRequests();
    }

	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		
		log.info("inside validateForAdd");
		MerchantData rec= (MerchantData) ioMsg;
		MerchantCreationDTO request=(MerchantCreationDTO) portalSession.getMesgData();
		
		rec= trimFileData(rec);
		log.info("sr_no:"+rec.getSr_no());
		log.info("legal_entity_name:"+rec.getLegal_entity_name());
		log.info("mcc_code:"+rec.getMcc_code());
		log.info("mobile:"+rec.getMobile());
		log.info("state:"+rec.getState());
		log.info("company_reg_num:"+rec.getCompany_reg_num());
		log.info("bank_name:"+rec.getBank_name());
		log.info("acct_number:"+rec.getAcct_number());
		log.info("ifsc:"+rec.getIfsc());
		log.info("settlement_freq:"+rec.getSettlement_freq());
		log.info("settlement_type:"+rec.getSettlement_type());
		log.info("settlement_offset:"+rec.getSettlement_offset());
		log.info("settlement_term:"+rec.getSettlement_term()); 
	    
		boolean isExistingMerchant= uautDAO.isMerchantExisting(rec.getCompany_reg_num());
		log.info("merchant flag::"+isExistingMerchant);
		if(isExistingMerchant) {
			log.info("This merchant already exists");
			throw new PortalException(PortalException.EXISTING_MERCH_ID);
		}  
		
		CommonUtil.validateMandatoryInput(rec.getCompany_reg_num(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_COMPANY_REG_NUM);
		CommonUtil.validateMandatoryInput(rec.getLegal_entity_name(), TypeConstants.ADDRESS_MAX_LENGTH, PortalException.INVALID_LEGAL_ENTITY_NAME);
		CommonUtil.validateMandatoryInput(rec.getMcc_code(),TypeConstants.MCC_CODE_MAX_LENGTH, PortalException.INVALID_MCC_CODE);
		CommonUtil.validateMandatoryInput(rec.getMobile(), TypeConstants.MOBILE_NO_LENGTH, PortalException.MOBILENUMBER_INVALID);
		CommonUtil.validateMandatoryInput(rec.getState(), TypeConstants.STATE_MAX_LENGTH, PortalException.INVALID_STATE);
	     
		CommonUtil.validateMandatoryInput(rec.getAcct_number(), TypeConstants.ACC_NO_LENGTH, PortalException.INVALID_ACCT_NUMBER);

		CommonUtil.validateMandatoryInput(rec.getIfsc(), TypeConstants.IFSC_LENGTH, PortalException.INVALID_IFSC);
		CommonUtil.validateMandatoryInput(rec.getSettlement_freq(), TypeConstants.MSG_TYPE_LENGTH, PortalException.INVALID_SETTLEMENT_FREQ);
		CommonUtil.validateMandatoryInput(rec.getSettlement_type(), TypeConstants.MSG_TYPE_LENGTH, PortalException.INVALID_SETTLEMENT_TYPE);
		CommonUtil.validateMandatoryInput(rec.getSettlement_offset(), TypeConstants.TIME_LENGTH, PortalException.INVALID_SETTLEMENT_OFFSET);
		CommonUtil.validateMandatoryInput(rec.getSettlement_term(), TypeConstants.MSG_TYPE_LENGTH, PortalException.INVALID_SETTLEMENT_TERM);
		CommonUtil.validateMandatoryInput(rec.getBank_name(), TypeConstants.LOCATION_LENGTH, PortalException.INVALID_BANK_NAME);
        
		log.info("Basic validation passed");
		
		 if(CommonUtil.isSet(rec.getLegal_entity_name())){
			if(!CommonUtil.regexValidation(rec.getLegal_entity_name(),Constants.VALID_LEGAL_ENTITY_NAME) ){
				throw new PortalException(PortalException.INVALID_LEGAL_ENTITY_NAME);
			}
		} 
	 
	    if(CommonUtil.isSet(rec.getMobile())){
	    	if(CommonUtil.regexValidation(rec.getMobile(), Constants.INVALID_NUMBER_REGEX) || rec.getMobile().length()!=TypeConstants.MOBILE_NO_LENGTH){
	    		throw new PortalException(PortalException.MOBILENUMBER_INVALID);
	    	}
	    		
	    }
	    if(CommonUtil.isSet(rec.getAcct_number())){
	    	if(!CommonUtil.regexValidation(rec.getAcct_number(), Constants.ACCT_NUMBER) ){
	    		throw new PortalException(PortalException.INVALID_ACCT_NUMBER);
	    	}
	    }
	    
	    Boolean isIFSCValid= checkIFSCCode(portalSession,rec.getIfsc());
	    log.info("isIFSCValid:"+isIFSCValid);
	    if(isIFSCValid == false)
	    throw new PortalException(PortalException.INVALID_IFSC);	
	   
		log.debug("validate record add done "+rec.toString());
		return;
	}

	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		return;
	}

	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		MerchantCreationDTO request1=(MerchantCreationDTO) portalSession.getMesgData();
		for(int i=0;i<request1.getRequests().size();i++){
			
		    log.info("users::"+request1.getRequests().get(i).getUsers());
			ActivateUserVO activate = new ActivateUserVO();
			activate.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
			activate.setInstnId(request1.getInstn_id());
			activate.setMessageOrig(AATMAConstants.PORTAL_MSG_ORIG);
			activate.setUserId(request1.getUser_id());
			activate.setActInstnId(request1.getRequests().get(i).getMerch_id());
			activate.setDeviceId(AATMAConstants.PORTAL_DEVICE_TYPE);
			activate.setActFmtUserIds(request1.getRequests().get(i).getUsers());
			activate.setToken(request1.getToken());
			activateUserHandler.process(activate);
			
			
		    log.info(i+" merch:"+request1.getRequests().get(i).getMerch_id());
           	if(!CommonUtil.hasError(request1.getRequests().get(i))){
           		log.info("inside send notif");
			    try{
			    	log.info("sending niotification to: "+request1.getRequests().get(i).getMerch_id());
					NotifyNewMerchantDTO notifMessage = new NotifyNewMerchantDTO();
					notifMessage.setMerchantId(request1.getRequests().get(i).getMerch_id());
				    notifyNewMerchHandler.process(notifMessage);
				    }
				    catch(Exception e){
				    	log.info("exception occured");
				    	e.printStackTrace();
			    }
		    
           	} 
           	
           	
		}
   
   
		return;
		
	}
	@Override
	
	public void addRecord(PortalSession portalSession,
		BatchProcessRecordDTO ioMsg) throws PortalException {
		
		log.info("inside add record");
		String instn_id="";
		MerchantData rec= (MerchantData) ioMsg;
		MerchantCreationDTO request=(MerchantCreationDTO) portalSession.getMesgData();
		boolean isExistingMerchant= uautDAO.isMerchantExisting(rec.getCompany_reg_num());
		log.info("merchant flag::"+isExistingMerchant);
		if(isExistingMerchant) {
			log.info("This merchant already exists");
			throw new PortalException(PortalException.EXISTING_MERCH_ID);
		} 
		comp_reg_num= rec.getCompany_reg_num();
		log.info("start insertion");
		if(!CommonUtil.isSet(rec.getCompany_reg_num())){
			log.info("Registration number is null. Creating system generated Mid");
		    GenerateMerchIdDTO genMerch= new GenerateMerchIdDTO();
			generateMerchId.process(genMerch);
			instn_id=genMerch.getMerch_id(); 
		}else{
			log.info("Registration number will be mid");
			instn_id = rec.getCompany_reg_num();
		}
		instn_id=instn_id.trim();
		log.info("instnID:"+instn_id); 
	    log.info("data:"+request.getRequests().toString());
	    
	    
	    CommonUtil ob= new CommonUtil();
	    String def_charges=ob.getResourceContentData("default_charges_data.json");
	    log.info("charges::"+def_charges.toString());
	    
		JSONObject merchant_data = new JSONObject();
		JSONObject charges_data = new JSONObject();

		merchant_data.put("entered_by" ,request.getUser_id() );
		merchant_data.put("instn_class" ,"12");
		merchant_data.put("pg_instn_class" ,"02");
		merchant_data.put("use_older_le" ,false);
		merchant_data.put("disableGenMerchId" ,true);
		merchant_data.put("showVerifyButton" ,false);
		merchant_data.put("hideCheckAvail" ,false);
		merchant_data.put("merchantAvailable" ,true);
		merchant_data.put("claim_required" ,false);
		merchant_data.put("emi_subvent" ,false);
		merchant_data.put("split_payout" ,false);
		merchant_data.put("auto_reverse" ,false);
		merchant_data.put("accts_pay_wallet" ,false);
		merchant_data.put("apply_conv_fee" ,false);
		merchant_data.put("bc_gender_options" ,"Mr.");
		merchant_data.put("dir_gender_options" ,"Mr.");
		merchant_data.put("dir_country" ,"INDIA");
		merchant_data.put("le_country" ,"INDIA");
		merchant_data.put("settlement_freq" ,rec.getSettlement_freq());
		merchant_data.put("settlement_term" ,rec.getSettlement_term());
		merchant_data.put("settlement_type" ,rec.getSettlement_type());
		merchant_data.put("offset" ,rec.getSettlement_offset());
		merchant_data.put("instn_id" ,instn_id.trim());
		merchant_data.put("app_number" ,instn_id.trim());
		merchant_data.put("legal_entity_name" ,rec.getLegal_entity_name());
		merchant_data.put("trading_name" ,rec.getLegal_entity_name());
    	merchant_data.put("merchant_class" ,rec.getMcc_code());
		merchant_data.put("bc_mobile_number" ,rec.getMobile());
		merchant_data.put("le_state_val" ,rec.getState());
		
		merchant_data.put("kyc_crn", rec.getCompany_reg_num());
		merchant_data.put("bd_ian" ,rec.getAcct_number());
		merchant_data.put("bd_ifsc" ,rec.getIfsc());
		merchant_data.put("bd_ban", rec.getLegal_entity_name());
		JSONObject bankName = new JSONObject();
		bankName.put("Name", rec.getBank_name());
		merchant_data.put("bank_names", bankName);
		JSONArray store =new JSONArray();
		JSONObject storeData = new JSONObject();
		storeData.put("store_id", "ST001");
		storeData.put("store_name", "Store1");
		storeData.put("store_mobile", rec.getMobile());
		storeData.put("store_country", "INDIA");
		store.add(storeData);
		merchant_data.put("store_details", store);

		JSONObject userRole2	 = new JSONObject();
		userRole2.put("Name", "SUPERVISOR");
		userRole2.put("ID", "002");

		JSONObject user2	 = new JSONObject();

		user2.put("user_id",instn_id );
		user2.put("user_role", userRole2);
		
		JSONArray tmp = new JSONArray();
		tmp.add(user2);
		merchant_data.put("Users",tmp );
		 
		log.info("merchant data::"+merchant_data.toString());
		
		BRL brlData=WalletUtil.fetchBRLData(portalSession ,request.getRequest_id());
		
		String makerUser= brlData.getUser_id();
		log.info("makerUser:"+makerUser);
		String makerInstn= brlData.getInstn_id();
		log.info("makerInstn:"+makerInstn);
		
		String form_id_merchant=CommonUtil.getSaltString();
		String form_id_charges=CommonUtil.getSaltString();
		log.info("formId_merchant"+form_id_merchant);
		log.info("formId_charges"+form_id_charges);
        
		Date dd=new Date(System.currentTimeMillis());
		long mills = dd.getTime();
		UpsertFormDTO upsertMerchantData= new UpsertFormDTO();
        upsertMerchantData.setUser_id(makerUser);
		upsertMerchantData.setInstn_id(makerInstn);
		upsertMerchantData.setForm_id(form_id_merchant);
		upsertMerchantData.setMain_object(merchant_data.toString());
		upsertMerchantData.setCreated_for(instn_id);
		upsertMerchantData.setMod_count(1);
		upsertMerchantData.setCreated_for_name(rec.getLegal_entity_name());
		upsertMerchantData.setForm_type("REGULAR");
		upsertMerchantData.setAction("insert");
		upsertMerchantData.setVerified_flag("S");
		upsertMerchantData.setChk_form_id('N');
		upsertMerchantData.setLast_edited_at(mills);
		log.info("merchant upsert data:"+upsertMerchantData.toString());
        upsertFormHandler.process(upsertMerchantData);
		
		
		UpsertFormDTO upsertMerchantData1= new UpsertFormDTO();
	    upsertMerchantData1.setUser_id(makerUser);
		upsertMerchantData1.setInstn_id(makerInstn);
		upsertMerchantData1.setForm_id(form_id_charges);
		upsertMerchantData1.setMain_object(def_charges);
		upsertMerchantData1.setCreated_for(instn_id);
		upsertMerchantData1.setMod_count(1);
		upsertMerchantData1.setCreated_for_name(rec.getLegal_entity_name());
		upsertMerchantData1.setForm_type("CHARGES");
		upsertMerchantData1.setAction("insert");
		upsertMerchantData1.setVerified_flag("S");
		upsertMerchantData1.setChk_form_id('N');
	
		
      	upsertMerchantData1.setLast_edited_at(mills);
		log.info("charges upsert data:"+upsertMerchantData1.toString());

		upsertFormHandler.process(upsertMerchantData1);
	 
	    JSONParser parser = new JSONParser();
	    JSONObject ch_data = null;
		try {
			ch_data = (JSONObject) parser.parse(def_charges);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		JSONObject x=(JSONObject) ch_data.get("AP");
		JSONObject xx=(JSONObject) x.get("TDR");
	    xx.put("instn_id",instn_id );
	    x.put("TDR", xx);
	    ch_data.put("AP", x);
	     
	    log.info("final charges data:"+ch_data.toString());
        
	    String user_to_activate= "ADMIN"+","+instn_id;
	    CreateMerchantDTO createMerch = new CreateMerchantDTO();
	    createMerch.setUser_id(request.getUser_id());
	    createMerch.setInstn_id(request.getInstn_id());
	    createMerch.setToken(request.getToken());
	    createMerch.setMain_object(merchant_data);
	    createMerch.setMain_object_c(ch_data);
	    createMerch.setForm_id(form_id_merchant);
	    createMerch.setForm_id_c(form_id_charges);
	    createMerch.setMod_count(0);
	    createMerch.setForm_type("REGULAR");
	    createMerch.setOperation("insert");
	    createMerch.setOperation_c("insert");
	    createMerch.setNotify_flag(Constants.NO);
	    createMerch.setActivate_user_flg(Constants.NO);
	    createMerchantHandler.process(createMerch); 
	    
	    if(createMerch.getRespCode().equals(Constants.SUCCESS_CODE)){
	    rec.setMerch_id(instn_id);
	    rec.setUsers(user_to_activate);
	    }
	    
	    log.info("insert done"); 

		log.debug("add record reached");		
		return;
	}


	@Override
	public void validateRecordForModify(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		
		log.info("inside validateForModify");
		MerchantData rec= (MerchantData) ioMsg;
		MerchantCreationDTO request=(MerchantCreationDTO) portalSession.getMesgData();
		
		rec= trimFileData(rec);
		log.info("sr_no:"+rec.getSr_no());
		log.info("legal_entity_name:"+rec.getLegal_entity_name());
		log.info("mcc_code:"+rec.getMcc_code());
		log.info("mobile:"+rec.getMobile());
		log.info("state:"+rec.getState());
		log.info("company_reg_num:"+rec.getCompany_reg_num());
		log.info("bank_name:"+rec.getBank_name());
		log.info("acct_number:"+rec.getAcct_number());
		log.info("ifsc:"+rec.getIfsc());
		log.info("settlement_freq:"+rec.getSettlement_freq());
		log.info("settlement_type:"+rec.getSettlement_type());
		log.info("settlement_offset:"+rec.getSettlement_offset());
		log.info("settlement_term:"+rec.getSettlement_term()); 
	    
		/*boolean isExistingMerchant= uautDAO.isMerchantExisting(rec.getCompany_reg_num());
		log.info("merchant flag::"+isExistingMerchant);
		if(isExistingMerchant) {
			log.info("This merchant already exists");
			throw new PortalException(PortalException.EXISTING_MERCH_ID);
		}   */
		
		boolean isExistingMerchant= uautDAO.isMerchantExisting(rec.getCompany_reg_num());
		log.info("merchant flag::"+isExistingMerchant);
		if(!isExistingMerchant) {
			log.info("This merchant does not exists.Can not be updated");
			throw new PortalException(PortalException.NON_EXISTING_MERCHANT);
		}

	
		CommonUtil.validateMandatoryInput(rec.getCompany_reg_num(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_COMPANY_REG_NUM);
		CommonUtil.validateMandatoryInput(rec.getLegal_entity_name(), TypeConstants.ADDRESS_MAX_LENGTH, PortalException.INVALID_LEGAL_ENTITY_NAME);
		CommonUtil.validateMandatoryInput(rec.getMcc_code(),TypeConstants.MCC_CODE_MAX_LENGTH, PortalException.INVALID_MCC_CODE);
		CommonUtil.validateMandatoryInput(rec.getMobile(), TypeConstants.MOBILE_NO_LENGTH, PortalException.MOBILENUMBER_INVALID);
		CommonUtil.validateMandatoryInput(rec.getState(), TypeConstants.STATE_MAX_LENGTH, PortalException.INVALID_STATE);
	     
		CommonUtil.validateMandatoryInput(rec.getAcct_number(), TypeConstants.ACC_NO_LENGTH, PortalException.INVALID_ACCT_NUMBER);

		CommonUtil.validateMandatoryInput(rec.getIfsc(), TypeConstants.IFSC_LENGTH, PortalException.INVALID_IFSC);
		CommonUtil.validateMandatoryInput(rec.getSettlement_freq(), TypeConstants.MSG_TYPE_LENGTH, PortalException.INVALID_SETTLEMENT_FREQ);
		CommonUtil.validateMandatoryInput(rec.getSettlement_type(), TypeConstants.MSG_TYPE_LENGTH, PortalException.INVALID_SETTLEMENT_TYPE);
		CommonUtil.validateMandatoryInput(rec.getSettlement_offset(), TypeConstants.TIME_LENGTH, PortalException.INVALID_SETTLEMENT_OFFSET);
		CommonUtil.validateMandatoryInput(rec.getSettlement_term(), TypeConstants.MSG_TYPE_LENGTH, PortalException.INVALID_SETTLEMENT_TERM);
		CommonUtil.validateMandatoryInput(rec.getBank_name(), TypeConstants.LOCATION_LENGTH, PortalException.INVALID_BANK_NAME);
        
		log.info("Basic validation passed");
		
		 if(CommonUtil.isSet(rec.getLegal_entity_name())){
			if(!CommonUtil.regexValidation(rec.getLegal_entity_name(),Constants.VALID_LEGAL_ENTITY_NAME) ){
				throw new PortalException(PortalException.INVALID_LEGAL_ENTITY_NAME);
			}
		} 
	 
	    if(CommonUtil.isSet(rec.getMobile())){
	    	if(CommonUtil.regexValidation(rec.getMobile(), Constants.INVALID_NUMBER_REGEX) || rec.getMobile().length()!=TypeConstants.MOBILE_NO_LENGTH){
	    		throw new PortalException(PortalException.MOBILENUMBER_INVALID);
	    	}
	    		
	    }
	    if(CommonUtil.isSet(rec.getAcct_number())){
	    	if(!CommonUtil.regexValidation(rec.getAcct_number(), Constants.ACCT_NUMBER) ){
	    		throw new PortalException(PortalException.INVALID_ACCT_NUMBER);
	    	}
	    }
	    
	    Boolean isIFSCValid= checkIFSCCode(portalSession,rec.getIfsc());
	    log.info("isIFSCValid:"+isIFSCValid);
	    if(isIFSCValid == false)
	    throw new PortalException(PortalException.INVALID_IFSC);	
	   
		log.debug("validate record modify done "+rec.toString());
		return;
	}

	@Override
	public void validateRequestForModify(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		
		//throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		

		MerchantCreationDTO request=(MerchantCreationDTO)ioMsg;
		log.info("Validate Request for Modify");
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
		log.info("Validate Request for Modify completed");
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
	//	throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		
	}

	@Override
	public void postModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		//throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		MerchantCreationDTO request1=(MerchantCreationDTO) portalSession.getMesgData();

    	
        
	    
	    
		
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

	@Override
	public void modifyRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		
		log.info("inside Modify record");
		MerchantData rec= (MerchantData) ioMsg;
		MerchantCreationDTO request=(MerchantCreationDTO) portalSession.getMesgData();
		comp_reg_num= rec.getCompany_reg_num();
		
		boolean isExistingMerchant= uautDAO.isMerchantExisting(rec.getCompany_reg_num());
		log.info("merchant flag::"+isExistingMerchant);
		if(!isExistingMerchant) {
			log.info("This merchant does not exists.Can not be updated");
			throw new PortalException(PortalException.NON_EXISTING_MERCHANT);
		}
		
		log.info("start updation");
		String merFormId;
		int modCount;
	
		JSONObject merchant_data = new JSONObject();

		merchant_data.put("entered_by" ,request.getUser_id() );
		merchant_data.put("instn_class" ,"12");
		merchant_data.put("pg_instn_class" ,"02");
		merchant_data.put("use_older_le" ,false);
		merchant_data.put("disableGenMerchId" ,true);
		merchant_data.put("showVerifyButton" ,false);
		merchant_data.put("hideCheckAvail" ,false);
		merchant_data.put("merchantAvailable" ,true);
		merchant_data.put("claim_required" ,false);
		merchant_data.put("emi_subvent" ,false);
		merchant_data.put("split_payout" ,false);
		merchant_data.put("auto_reverse" ,false);
		merchant_data.put("accts_pay_wallet" ,false);
		merchant_data.put("apply_conv_fee" ,false);
		merchant_data.put("bc_gender_options" ,"Mr.");
		merchant_data.put("dir_gender_options" ,"Mr.");
		merchant_data.put("dir_country" ,"INDIA");
		merchant_data.put("le_country" ,"INDIA");
		merchant_data.put("settlement_freq" ,rec.getSettlement_freq());
		merchant_data.put("settlement_term" ,rec.getSettlement_term());
		merchant_data.put("settlement_type" ,rec.getSettlement_type());
		merchant_data.put("offset" ,rec.getSettlement_offset());
		merchant_data.put("instn_id" ,rec.getCompany_reg_num());
		merchant_data.put("app_number" ,rec.getCompany_reg_num());
		merchant_data.put("legal_entity_name" ,rec.getLegal_entity_name());
		merchant_data.put("trading_name" ,rec.getLegal_entity_name());
       
		
		merchant_data.put("merchant_class" ,rec.getMcc_code());
		merchant_data.put("bc_mobile_number" ,rec.getMobile());
		merchant_data.put("le_state_val" ,rec.getState());
		
		merchant_data.put("kyc_crn", rec.getCompany_reg_num());
		merchant_data.put("bd_ian" ,rec.getAcct_number());
		merchant_data.put("bd_ifsc" ,rec.getIfsc());
		merchant_data.put("bd_ban", rec.getLegal_entity_name());
		
		JSONObject bankName = new JSONObject();
		bankName.put("Name", rec.getBank_name());
		merchant_data.put("bank_names", bankName);

		log.info("merchant data::"+merchant_data.toString()); 
		mer_d= merchant_data;
		
		List<Mof> mofData =fetchMofDataForMerchant(portalSession,rec.getCompany_reg_num());
		modCount= mofData.get(0).getMod_count();
		merFormId= mofData.get(0).getForm_id();
		log.info("modCount::"+modCount);
		log.info("merFormId::"+merFormId);
		mCount= modCount;
		fId= merFormId;
		Date dd=new Date(System.currentTimeMillis());
		long mills = dd.getTime();
		UpsertFormDTO upsertMerchantData= new UpsertFormDTO();
        upsertMerchantData.setUser_id(request.getUser_id());
		upsertMerchantData.setInstn_id(request.getInstn_id());
		upsertMerchantData.setForm_id(merFormId);
		upsertMerchantData.setMain_object(merchant_data.toString());
		upsertMerchantData.setCreated_for(rec.getCompany_reg_num());
		upsertMerchantData.setMod_count(modCount);
		upsertMerchantData.setCreated_for_name(rec.getLegal_entity_name());
		upsertMerchantData.setForm_type("REGULAR");
		upsertMerchantData.setAction("update");
		upsertMerchantData.setVerified_flag("S");
		upsertMerchantData.setChk_form_id('N');
		upsertMerchantData.setLast_edited_at(mills);
		log.info("merchant update upsert data:"+upsertMerchantData.toString());
        upsertFormHandler.process(upsertMerchantData);

        int modCountFetched;
        String merFormIdFetched="";
        List<Mof> mofDataFetched =fetchMofDataForMerchant(portalSession,rec.getCompany_reg_num());
        modCountFetched= mofDataFetched.get(0).getMod_count();
        merFormIdFetched= mofDataFetched.get(0).getForm_id();
        log.info("merFormId:"+merFormIdFetched);
        log.info("modCount:"+modCountFetched);
        log.info("mer_d:"+merchant_data);
        log.info("comp_reg_num:"+rec.getCompany_reg_num());
     log.info("calling edit merchant");
     CreateMerchantDTO createMerch = new CreateMerchantDTO();
	    createMerch.setUser_id(request.getUser_id());
	    createMerch.setInstn_id(request.getInstn_id());
	    createMerch.setToken(request.getToken());
	    createMerch.setMain_object(merchant_data);
	    createMerch.setForm_id(merFormIdFetched);
	    createMerch.setMod_count(modCountFetched);
	    createMerch.setForm_type("REGULAR");
	    createMerch.setOperation("update");
	    createMerch.setNotify_flag(Constants.NO);
	    createMerch.setActivate_user_flg(Constants.NO);
	    createMerchantHandler.process(createMerch); 
	    if(createMerch.getRespCode().equals(Constants.SUCCESS_CODE)){
		       log.info("update done.inside postModify Request"); 
	    }

		log.debug("Modify record reached");		
		return;
	
		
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
	
   public static MerchantData trimFileData(MerchantData obj){
	   obj.setSr_no(obj.getSr_no().trim());
	   obj.setCompany_reg_num(obj.getCompany_reg_num().trim());
	   obj.setLegal_entity_name(obj.getLegal_entity_name().trim());
	   obj.setMcc_code(obj.getMcc_code().trim());
	   obj.setMobile(obj.getMobile().trim());
	   obj.setState(obj.getState().trim());
	   obj.setLegal_entity_name(obj.getLegal_entity_name().trim());
	   obj.setBank_name(obj.getBank_name().trim());
       obj.setAcct_number(obj.getAcct_number().trim());
       obj.setIfsc(obj.getIfsc().trim());
       obj.setSettlement_freq(obj.getSettlement_freq().trim());
       obj.setSettlement_type(obj.getSettlement_type().trim());
       obj.setSettlement_offset(obj.getSettlement_offset().trim());
       obj.setSettlement_term(obj.getSettlement_term().trim());
      return obj;
   }
   
    public static List<Mof> fetchMofDataForMerchant(PortalSession portalSession,String merch_id){
    	Query query1 = portalSession.getCoreSession().createQuery("from Mof where created_for = :instn_id and form_type = :formType")
    			.setParameter("instn_id", merch_id)
    			.setParameter("formType", "REGULAR");
      	List<Mof> mofList= query1.list();
	   
	   return mofList;
	}
    
    public static Boolean checkIFSCCode(PortalSession portalSession,String ifscCode){
    	Boolean ifscFlag;
    	Query query1 = portalSession.getCoreSession().createQuery("select 1 from IMT where ifsc= :ifscCode")
    			.setParameter("ifscCode", ifscCode);
      	List<IMT> IMTList= query1.list();
	     if(IMTList.size()>0)
	    	 ifscFlag=true;
	     else
	    	 ifscFlag=false;
	   return ifscFlag;
	}
    
    public static String fetchMerchantData(PortalSession portalSession,String merch_id){
		org.json.simple.JSONObject jobj = new org.json.simple.JSONObject();
          
		Query query1 = portalSession.getCoreSession().createQuery("from INMT where institution_id = :created_for")
    			.setParameter("created_for", merch_id);
    	try {
    		List<INMT> res1 = query1.list();
    		jobj.put("INMT", res1);
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    	Query query2 = portalSession.getCoreSession().createQuery("from Merchant_Master_Table where merchant_id = :created_for")
    			.setParameter("created_for", merch_id);
    	try {
    		List<Merchant_Master_Table> res2 = query2.list();
    		jobj.put("MEMT", res2);
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    	Query query3 = portalSession.getCoreSession().createQuery("from LEMT where legal_entity_id = :created_for")
    			.setParameter("created_for", merch_id);
    	try {
    		List<LEMT> res3 = query3.list();
    		jobj.put("LEMT", res3);
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    	Query query4 = portalSession.getCoreSession().createQuery("from Merchant_Store_Table where merc_id = :created_for")
    			.setParameter("created_for", merch_id);
    	try {
    		List<Merchant_Store_Table> res4 = query4.list();
    		jobj.put("MEST", res4);
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    	Query query5 = portalSession.getCoreSession().createQuery("from Uaut_Table where user_instn_Id = :created_for")
    			.setParameter("created_for", merch_id);
    	try {
    		List<Uaut_Table> res5 = query5.list();
    		jobj.put("UAUT", res5);
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    	
        Query query7 = portalSession.getCoreSession().createQuery("from Intimation_Event_Mapper where instn_id= :created_for")
    			.setParameter("created_for", merch_id);
    	try {
    		List<Intimation_Event_Mapper> res7 = query7.list();
    		jobj.put("IEMP", res7);
    	} catch(Exception e) {
    		e.printStackTrace();
    	} 
    	Query query8 = portalSession.getCoreSession().createQuery("from MPT  where MERCHANT_ID= :created_for")
    			.setParameter("created_for", merch_id);
    	try{
    		List<MPT> res8 = query8.list();
    		jobj.put("MPT",res8);
    	}catch(Exception e){
    		e.printStackTrace();
    	}
    	Query query9 = portalSession.getCoreSession().createQuery("from PG_MPT  where id= :created_for")
    			.setParameter("created_for", merch_id);
    	try{
    		List<PG_MPT> res9 = query9.list();
    		jobj.put("PG_MPT",res9);
    	}catch(Exception e){
    		e.printStackTrace();
    	}
    	log.info("json data:"+jobj.toString());
    	Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").create();
    	String main_obj = gson.toJson(jobj);
		return main_obj;
    }
    @Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		
		BatchProcessMetaVO batchProcessMetaVo=new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(MerchantCreationDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setResultSetClass(MerchantData.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		batchProcessMetaVo.setSequential(true);
		return batchProcessMetaVo;
	}

	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
			throws PortalException {
		return ((MerchantCreationDTO)batchIOMsg).getMerchant_id();
	}

}
