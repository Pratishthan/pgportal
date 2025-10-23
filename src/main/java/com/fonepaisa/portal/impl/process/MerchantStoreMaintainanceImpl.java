package com.fonepaisa.portal.impl.process;


import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Merchant_Store_Table;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.process.MerchantStoreMaintainanceDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class MerchantStoreMaintainanceImpl extends FileMaintenanceImpl implements FileMaintenanceInterface{
	private static final Logger log = Logger.getLogger(MerchantStoreMaintainanceImpl.class);
	
	@Override
	public String getType() {
		return FileMaintenanceConstants.MERCHANT_STORE;
	}
	public String getHash(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		MerchantStoreMaintainanceDTO request =  (MerchantStoreMaintainanceDTO) ioMsg;
		return 	 request.getId()+Constants.HASH_DELIMITER
				+request.getInstn_id()+Constants.HASH_DELIMITER
				+request.getMerchant_id()+Constants.HASH_DELIMITER
				+request.getStore_id()+Constants.HASH_DELIMITER;
	}
	private void validate(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		MerchantStoreMaintainanceDTO request = (MerchantStoreMaintainanceDTO)ioMsg;
		CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.SPECIAL_MERCHID);
		CommonUtil.validateMandatoryInput(request.getStore_id(), TypeConstants.STORE_ID_LENGTH,PortalException.SPECIAL_STOREID);
		
		CommonUtil.validateMandatoryInput(request.getStore_name(), TypeConstants.STORE_NAME_LENGTH,PortalException.INVALID_STORE_NAME);
		CommonUtil.validateNonMandatoryInputLength(request.getStore_addr_line1(), TypeConstants.ADDRESS_LINE_LENGTH,PortalException.INVALID_ADDRESS_LINE_1_LENGTH);
		
		
		if(CommonUtil.isSet(request.getStore_email()) && CommonUtil.validateEmail(request.getStore_email(), TypeConstants.EMAIL_LENGTH) == false) {
			throw new PortalException(PortalException.INVALID_EMAIL_ID);
		}
		if(!CommonUtil.validateMobile(request.getStore_mobile())) {
			throw new PortalException(PortalException.INVALID_MOBILE_NUMBER);
		}
		CommonUtil.validateNonMandatoryInputLength(request.getStore_contact_name(), TypeConstants.CONTACT_NAME_LENGTH,PortalException.CONTACT_PERSONNAME_INVALID);
		CommonUtil.validateMandatoryInput(request.getStore_city(), TypeConstants.STORE_CITY_LENGTH,PortalException.INVALID_STORE_CITY);
		CommonUtil.validateMandatoryInput(request.getCountry_code(), TypeConstants.COUNTRY_CODE_LENGTH,PortalException.INVALID_COUNTRY_CODE);
		CommonUtil.validateMandatoryInput(request.getState_code(), TypeConstants.STATE_CODE_LENGTH,PortalException.INVALID_STATE_CODE);
		CommonUtil.validateNonMandatoryInputLength(request.getSecondary_contact_name(), TypeConstants.CONTACT_NAME_LENGTH,PortalException.INVALID_STORE_SECONDARY_CONTACT_NAME);
		CommonUtil.validateNonMandatoryInputLength(request.getSecondary_contact_mobile(), TypeConstants.MOBILE_NO_LENGTH,PortalException.INVALID_STORE_SECONDARY_CONTACT_NUMBER);
		CommonUtil.validateNonMandatoryInputLength(request.getStore_pin(), TypeConstants.PINCODE_LENGTH,PortalException.INVALID_PINCODE);
		CommonUtil.validateNonMandatoryInputLength(request.getStore_phone(), TypeConstants.MOBILE_NO_LENGTH,PortalException.INVALID_STORE_PHONE);
		CommonUtil.validateNonMandatoryInputLength(request.getGstin(), TypeConstants.GSTIN_MAX_LENGTH,PortalException.INVALID_GSTIN_NUMBER);
		AuthUtil.authorizeInstn(portalSession,request.getMerchant_id(),request.getId(),request.getInstn_id());
		
		String country_name = CommonUtil.get_country_name(portalSession,request.getCountry_code());
		if(CommonUtil.isSet(country_name)) {
			request.setStore_country_name(country_name);
		} else {
			throw new PortalException(PortalException.INVALID_COUNTRY_CODE);
		}
		String state_name 	= CommonUtil.get_state_name(portalSession,request.getCountry_code(),request.getState_code());
		if(CommonUtil.isSet(state_name)) {
			request.setStore_state_name(state_name);
		} else {
			throw new PortalException(PortalException.INVALID_STATE_CODE);
		}
		if(CommonUtil.isSet(request.getStore_addr_line2()) == false || request.getStore_addr_line2().length() > TypeConstants.ADDRESS_LINE_LENGTH) {
			throw new PortalException(PortalException.INVALID_ADDRESS_LINE_2_LENGTH);
		}
	}

	@Override
	public void validateForModify(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		MerchantStoreMaintainanceDTO request = (MerchantStoreMaintainanceDTO)ioMsg;
		this.validate(portalSession, ioMsg);
		MerchantUtil.validateAndFetchStoreId(portalSession, request.getMerchant_id(), request.getStore_id());
		return;
	}

	@Override
	public void validateForAdd(PortalSession portalSession,FileMaintenanceDTO ioMsg) throws PortalException {
		MerchantStoreMaintainanceDTO request = (MerchantStoreMaintainanceDTO)ioMsg;
		this.validate(portalSession, ioMsg);
		if(MerchantUtil.getStoreName(portalSession, request.getMerchant_id(), request.getStore_id()) != null) {
			throw new PortalException(PortalException.DUPLICATE_STORE_ID);
		}
		return;
	}

	@Override
	public void validateForFetch(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		MerchantStoreMaintainanceDTO request = (MerchantStoreMaintainanceDTO)ioMsg;
		CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.SPECIAL_MERCHID);
		CommonUtil.validateMandatoryInput(request.getStore_id(), TypeConstants.STORE_ID_LENGTH,PortalException.STORE_ID_MANDATORY);
		MerchantUtil.validateMerchantId(portalSession, request.getMerchant_id());
		MerchantUtil.validateAndFetchStoreId(portalSession, request.getMerchant_id(), request.getStore_id());
	}

	

	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		MerchantStoreMaintainanceDTO request = (MerchantStoreMaintainanceDTO)ioMsg;
		MerchantUtil.processMerchantStoreMaintainance(portalSession, request, Constants.INSERT);

		return;
	}

	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		MerchantStoreMaintainanceDTO request = (MerchantStoreMaintainanceDTO)ioMsg;
		MerchantUtil.processMerchantStoreMaintainance(portalSession, request, Constants.UPDATE_TYPE);
	}

	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		MerchantStoreMaintainanceDTO request = (MerchantStoreMaintainanceDTO)ioMsg;
		Merchant_Store_Table merchant_store_table = MerchantUtil.validateAndFetchStoreId(portalSession, request.getMerchant_id(), request.getStore_id());
		request.setStore_name(merchant_store_table.getStore_name());
		request.setStore_addr_line1(merchant_store_table.getStore_addr_line1());
		request.setStore_addr_line2(merchant_store_table.getStore_addr_line2());
		request.setStore_pin(merchant_store_table.getStore_pin());
		request.setStore_phone(merchant_store_table.getStore_phone());
		request.setStore_mobile(merchant_store_table.getStore_mobile());
		request.setStore_email(merchant_store_table.getStore_email());
		request.setStore_city(merchant_store_table.getStore_city());
		request.setStore_state_name(merchant_store_table.getStore_state());
		request.setStore_country_name(merchant_store_table.getStore_country());
		request.setStore_contact_name(merchant_store_table.getStore_contact_name());
		request.setSecondary_contact_mobile(merchant_store_table.getSecondary_contact_mobile());
		request.setSecondary_contact_name(merchant_store_table.getSecondary_contact_name());
		request.setGstin(merchant_store_table.getGstin());
		request.setState_code(merchant_store_table.getState_code());
		request.setCountry_code(merchant_store_table.getCountry_code());
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		entityKeys.add("store_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(MerchantStoreMaintainanceDTO.class);
		return processMetaVO;
	}

}
