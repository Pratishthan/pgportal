package com.fonepaisa.fpportal.handler;


import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BeneCreateDTO;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.fpportal.service.UIService;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.MerchantBeneTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("CreateBeneIDHandler")
public class CreateBeneIDHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	@Autowired
	private AsyncCallerService asyncCallerService;
	
	static Logger log = Logger.getLogger(CreateBeneIDHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("add bene Id : Create Auth Object");
		BeneCreateDTO beneCreateDTO=(BeneCreateDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		/*
		 * Signature inputs. 
		 * id|merchant_id|bene_id|
		 * */
		
		if(beneCreateDTO.getSign_msg() == null ||beneCreateDTO.getSign_msg().trim().isEmpty() ){
			authorizeMessageVO.setInstnId(beneCreateDTO.getMerchant_id());
			authorizeMessageVO.setUserId(beneCreateDTO.getUser_id());
			authorizeMessageVO.setToken(beneCreateDTO.getToken());
			authorizeMessageVO.setDeviceId(beneCreateDTO.getDevice_id());
		}else{
			authorizeMessageVO.setInstnId(beneCreateDTO.getId());
			String hashInput=beneCreateDTO.getId()+Constants.HASH_DELIMITER;
			hashInput+=beneCreateDTO.getMerchant_id()+Constants.HASH_DELIMITER;
			hashInput+=beneCreateDTO.getBene_id()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setMsgHash(beneCreateDTO.getSign_msg());
			authorizeMessageVO.setHashInput(hashInput);
		}
		log.info("add bene Id : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("add bene Id : start validation");
		BeneCreateDTO beneCreateDTO=(BeneCreateDTO)ioMessage;
		
		if (beneCreateDTO.getMerchant_id() == null || beneCreateDTO.getMerchant_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (beneCreateDTO.getMerchant_id().length()>TypeConstants.INSTITUTION_LENGTH||CommonUtil.regexValidation(beneCreateDTO.getMerchant_id(),Constants.INVALID_ALPHA_NUMERIC)){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (beneCreateDTO.getToken()== null || beneCreateDTO.getToken().trim().isEmpty()){
			if (beneCreateDTO.getSign_msg()== null || beneCreateDTO.getSign_msg().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (beneCreateDTO.getSign_msg().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			if (beneCreateDTO.getId() == null || beneCreateDTO.getId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (beneCreateDTO.getId().length()>TypeConstants.INSTITUTION_LENGTH ||CommonUtil.regexValidation(beneCreateDTO.getId(),Constants.INVALID_ALPHA_NUMERIC)){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
		}else{
			//user validation checks need to be added
			if(beneCreateDTO.getMerchant_id() == null || ! CommonUtil.validateInput(beneCreateDTO.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH )){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if(beneCreateDTO.getUser_id() == null || ! CommonUtil.validateInput(beneCreateDTO.getUser_id(),TypeConstants.USER_ID_LENGTH )){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if( beneCreateDTO.getFmt_user_id() == null || ! CommonUtil.validateInput(beneCreateDTO.getFmt_user_id(),TypeConstants.USER_ID_LENGTH )){
				throw new PortalException(PortalException.FMT_ID_MANDATORY);
			}
			if(beneCreateDTO.getToken() == null ||   beneCreateDTO.getToken().length() != TypeConstants.TOKEN_LENGTH ){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
		}
		if(beneCreateDTO.getBene_id() == null ||beneCreateDTO.getBene_id().trim().isEmpty()){
			throw new PortalException(PortalException.BENE_ID_MANDATORY);
		}
		if (beneCreateDTO.getBene_id().length()>TypeConstants.BENE_ID_LENGTH ||CommonUtil.regexValidation(beneCreateDTO.getBene_id(),Constants.INVALID_ALPHA_NUMERIC)){
			throw new PortalException(PortalException.BENE_ID_INVALID);
		}
		if(beneCreateDTO.getBene_id().equals(beneCreateDTO.getMerchant_id())){
			throw new PortalException(PortalException.BENE_ID_INVALID);
		}
		if(beneCreateDTO.getAccount_name() == null ||beneCreateDTO.getAccount_name().trim().isEmpty()){
			throw new PortalException(PortalException.ACC_NAME_MANDATORY);
		}
		if (beneCreateDTO.getAccount_name().length()>TypeConstants.ACC_NAME_LENGTH ||CommonUtil.regexValidation(beneCreateDTO.getAccount_name(),Constants.INVALID_ACC_NAME)){
			throw new PortalException(PortalException.ACC_NAME_INVALID);
		}
		if(beneCreateDTO.getAccount_no() == null ||beneCreateDTO.getAccount_no().trim().isEmpty()){
			throw new PortalException(PortalException.ACC_NO_MANDATORY);
		}
		if (beneCreateDTO.getAccount_no().length()>TypeConstants.ACC_NO_LENGTH ||CommonUtil.regexValidation(beneCreateDTO.getAccount_no(),Constants.INVALID_ALPHA_NUMERIC)){
			throw new PortalException(PortalException.ACC_NO_INVALID);
		}
		if(beneCreateDTO.getIfsc_code() == null ||beneCreateDTO.getIfsc_code().trim().isEmpty()){
			throw new PortalException(PortalException.IFSC_CODE_MANDATORY);
		}
		if (beneCreateDTO.getIfsc_code().length()!=TypeConstants.IFSC_ID_LENGTH ||CommonUtil.regexValidation(beneCreateDTO.getIfsc_code(),Constants.INVALID_ALPHA_NUMERIC)){
			throw new PortalException(PortalException.IFSC_CODE_INVALID);
		}
		
		if(beneCreateDTO.getPin_code()!= null && !beneCreateDTO.getPin_code().trim().isEmpty()){
			if (beneCreateDTO.getPin_code().length()>TypeConstants.PINCODE_MAX_LENGTH ||CommonUtil.regexValidation(beneCreateDTO.getPin_code(),Constants.INVALID_NUMBER_REGEX)){
				throw new PortalException(PortalException.PIN_CODE_INVALID);
			}
		}else{
			beneCreateDTO.setPin_code(null);
		}
		if(beneCreateDTO.getGstin() != null && !beneCreateDTO.getGstin().trim().isEmpty()){
			if (beneCreateDTO.getGstin().length()>TypeConstants.GSTIN_MAX_LENGTH ||CommonUtil.regexValidation(beneCreateDTO.getGstin(),Constants.INVALID_ALPHA_NUMERIC)){
				throw new PortalException(PortalException.GSTIN_INVALID);
			}
		}else{
			beneCreateDTO.setGstin(null);
		}
		if(beneCreateDTO.getBene_email() != null && !beneCreateDTO.getBene_email().trim().isEmpty()){
			if (beneCreateDTO.getBene_email().length()>TypeConstants.EMAIL_LENGTH || !CommonUtil.regexValidation(beneCreateDTO.getBene_email(),Constants.EMAIL_REGEX)){
				throw new PortalException(PortalException.BENE_EMAIL_INVLAID);
			}
		}else{
			beneCreateDTO.setBene_email(null);
		}
		if(beneCreateDTO.getBene_address1() != null && !beneCreateDTO.getBene_address1().trim().isEmpty()){
			if (beneCreateDTO.getBene_address1().length()>TypeConstants.ADDRESS_MAX_LENGTH ||CommonUtil.regexValidation(beneCreateDTO.getBene_address1(),Constants.INVALID_TEXT_REGEX)){
				throw new PortalException(PortalException.BENE_ADDR1_INVLAID);
			}
		}else{
			beneCreateDTO.setBene_address1(null);
		}
		if(beneCreateDTO.getBene_address2() != null && !beneCreateDTO.getBene_address2().trim().isEmpty()){
			if (beneCreateDTO.getBene_address2().length()>TypeConstants.ADDRESS_MAX_LENGTH ||CommonUtil.regexValidation(beneCreateDTO.getBene_address2(),Constants.INVALID_TEXT_REGEX)){
				throw new PortalException(PortalException.BENE_ADDR2_INVLAID);
			}
		}else{
			beneCreateDTO.setBene_address2(null);
		}
		if(beneCreateDTO.getPan_no() != null && !beneCreateDTO.getPan_no().trim().isEmpty()){
			if (beneCreateDTO.getPan_no().length()>TypeConstants.PAN_NO_MAX_LENGTH ||CommonUtil.regexValidation(beneCreateDTO.getPan_no(),Constants.INVALID_ALPHA_NUMERIC)){
				throw new PortalException(PortalException.PAN_NO_INVALID);
			}
		}else{
			beneCreateDTO.setPan_no(null);
		}
		if(beneCreateDTO.getBene_city() != null && !beneCreateDTO.getBene_city().trim().isEmpty()){
			if (beneCreateDTO.getBene_city().length()>TypeConstants.CITY_MAX_LENGTH ||CommonUtil.regexValidation(beneCreateDTO.getBene_city(),Constants.INVALID_ALPHA_NUMERIC_WITH_SPACE)){
				throw new PortalException(PortalException.BENE_CITY_INVLAID);
			}
		}else{
			beneCreateDTO.setBene_city(null);
		}
		if(beneCreateDTO.getBene_state() != null && !beneCreateDTO.getBene_state().trim().isEmpty()){
			if (beneCreateDTO.getBene_state().length()>TypeConstants.STATE_MAX_LENGTH ||CommonUtil.regexValidation(beneCreateDTO.getBene_state(),Constants.INVALID_ALPHA_NUMERIC_WITH_SPACE)){
				throw new PortalException(PortalException.BENE_STATE_INVLAID);
			}if((CommonUtil.getStateCodes(beneCreateDTO.getBene_state())).isEmpty()){
				throw new PortalException(PortalException.BENE_INVLAID_STATE);
			}
		}else{
			beneCreateDTO.setBene_state(null);
		}
		if(beneCreateDTO.getBene_country() != null && !beneCreateDTO.getBene_country().trim().isEmpty()){
			if (beneCreateDTO.getBene_country().length()>TypeConstants.COUNTRY_MAX_LENGTH ||CommonUtil.regexValidation(beneCreateDTO.getBene_country(),Constants.INVALID_ALPHA_NUMERIC_WITH_SPACE)){
				throw new PortalException(PortalException.BENE_COUNTRY_INVLAID);
			}
		}else{
			beneCreateDTO.setBene_country(null);
		}
		log.info("add bene Id : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("add bene Id: start process");
		BeneCreateDTO beneCreateDTO=(BeneCreateDTO)ioMessage;
		if(beneCreateDTO.getId()!=null && beneCreateDTO.getId().trim().isEmpty()){
			if(!beneCreateDTO.getId().equals(beneCreateDTO.getMerchant_id())){
				if(!uautDAO.checkMerchantBelongsToAgg(beneCreateDTO.getId(), beneCreateDTO.getMerchant_id())){
					throw new PortalException(PortalException.MERCH_AND_AGG_DONT_MATCH);
				}
			}
		}
		if(uautDAO.check_allowed_split_payment(beneCreateDTO.getMerchant_id())){
			String updId = beneCreateDTO.getMerchant_id();
			if(beneCreateDTO.getUser_id() !=null){
				updId += "__"+beneCreateDTO.getUser_id();
			}
			Date date = new Date();
		    long t = date.getTime();
			java.sql.Date sqldate = new java.sql.Date(t);
			MerchantBeneTable benEntry  = new MerchantBeneTable();
			benEntry.setBene_id(beneCreateDTO.getBene_id());
			benEntry.setTransfer_type(AATMAConstants.TRANSFER_TYPE_NEFT);
			benEntry.setAccount_name(beneCreateDTO.getAccount_name());
			
			if(beneCreateDTO.getBene_name() == null || beneCreateDTO.getBene_name().trim().isEmpty()){
				if(beneCreateDTO.getAccount_name().length()>16){
					benEntry.setBene_name(beneCreateDTO.getAccount_name().substring(0,15));
				}else{
					benEntry.setBene_name(beneCreateDTO.getAccount_name());
				}
			}else{
				if(beneCreateDTO.getBene_name().length()>16){
					benEntry.setBene_name(beneCreateDTO.getBene_name().substring(0,15));
				}else{
					benEntry.setBene_name(beneCreateDTO.getBene_name());
				}
				
			}
			benEntry.setAccount_no(beneCreateDTO.getAccount_no());
			if(beneCreateDTO.getBank_rtgs_code() != null){
				benEntry.setBank_rtgs_code(beneCreateDTO.getBank_rtgs_code());	
			}
			if(beneCreateDTO.getPin_code()!=null){
				benEntry.setPin(beneCreateDTO.getPin_code());
			}
			if(beneCreateDTO.getGstin()!=null){
				benEntry.setGstin(beneCreateDTO.getGstin());
			}
			if(beneCreateDTO.getBene_email()!=null){
				benEntry.setBene_email(beneCreateDTO.getBene_email());
			}
			if(beneCreateDTO.getBene_address1()!=null){
				benEntry.setBene_address1(beneCreateDTO.getBene_address1());
			}
			if(beneCreateDTO.getBene_address2()!=null){
				benEntry.setBene_address2(beneCreateDTO.getBene_address2());
			}
			if(beneCreateDTO.getPan_no()!=null){
				benEntry.setPan_no(beneCreateDTO.getPan_no());
			}
			if(beneCreateDTO.getBene_city()!=null){
				benEntry.setBene_city(beneCreateDTO.getBene_city());
			}
			if(beneCreateDTO.getBene_state()!=null){
				benEntry.setBene_state(beneCreateDTO.getBene_state());
			}
			if(beneCreateDTO.getBene_country()!=null){
				benEntry.setBene_country(beneCreateDTO.getBene_country());
			}

			benEntry.setBene_code(beneCreateDTO.getMerchant_id() + Constants.BENE_ID_SEPERATOR_CHAR + beneCreateDTO.getBene_id());
			benEntry.setMerchant_id(beneCreateDTO.getMerchant_id());
			benEntry.setIfsc_code(beneCreateDTO.getIfsc_code());
			benEntry.setBank_id(benEntry.getBank_id());
			benEntry.setKyc_done(Constants.KYC_NOT_DONE.charAt(0));
			benEntry.setMod_count(Constants.MOD_START_COUNT);
			benEntry.setTransfer_type('N');
			benEntry.setCreated_at(sqldate);
			benEntry.setCreated_by(updId);
			try{
				uautDAO.insertOrUpdateRecord(benEntry,"I");
				beneCreateDTO.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
				beneCreateDTO.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
				asyncCallerService.notifyOnMBTChange(benEntry, Constants.BENE_ADDED);
			}catch(Exception e ){
				e.printStackTrace();
				throw new PortalException(PortalException.BEN_ID_ALREADY_EXISTS);
			}
		}else{
			throw new PortalException(PortalException.SPLIT_NOT_ALLOWED);
		}
		return beneCreateDTO;
		
	}

}
