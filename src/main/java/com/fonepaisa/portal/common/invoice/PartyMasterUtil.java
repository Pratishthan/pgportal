package com.fonepaisa.portal.common.invoice;

import java.sql.Date;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.BERTUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.EntityAccessConstants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.IEMPUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.RMPUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.VirtualAddressMapUtil;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.IEMP;
import com.fonepaisa.portal.db.core.INMT;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.dto.AddWalDTO;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.common.VirtualAddressMapVO;
import com.fonepaisa.portal.dto.process.AddUserVO;
import com.fonepaisa.portal.dto.process.invoice.MerchMaintainanceDTO;
import com.fonepaisa.portal.dto.process.invoice.PartyVO;
import com.fonepaisa.portal.exception.PortalException;

@Component
public class PartyMasterUtil {

	static Logger log = Logger.getLogger(PartyMasterUtil.class.getName());

	public static PartyMaster fetchPartyDetailsOnPartyInstn(PortalSession portalSession, String party_instn_id)
			throws PortalException {
		log.info("fetched details of party");
		Query query = portalSession.getCoreSession()
				.createQuery(" from PartyMaster where party_instn_id = :party_instn_id")
				.setParameter("party_instn_id", party_instn_id);
		@SuppressWarnings("unchecked")
		List<PartyMaster> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return null;
		} else {
			return resultList.get(0);
		}
	}

	public static PartyMaster fetchPartyDetailsOnPartyId(PortalSession portalSession, String party_id)
			throws PortalException {
		Query query = portalSession.getCoreSession().createQuery(" from PartyMaster where party_id = :party_id")
				.setParameter("party_id", party_id);
		@SuppressWarnings("unchecked")
		List<PartyMaster> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return null;
		} else {
			return resultList.get(0);
		}
	}

	public static PartyMaster fetchPartyDetailsOnRelnInstnandExtID(PortalSession portalSession, String party_instn_id,
			String ext_id) throws PortalException {
		Query query = portalSession.getCoreSession()
				.createQuery(" from PartyMaster where" + " reln_merchant_id = :reln_merchant_id and ext_id = :ext_id ")
				.setParameter("reln_merchant_id", party_instn_id).setParameter("ext_id", ext_id);
		@SuppressWarnings("unchecked")
		List<PartyMaster> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return null;
		} else {
			return resultList.get(0);
		}
	}

	public static boolean fetchBamDetailsOnMerchantID(PortalSession portalSession, String merchant_id)
			throws PortalException {
		Query query = portalSession.getCoreSession().createQuery(" from BAM where merchant_id = :merchant_id")
				.setParameter("merchant_id", merchant_id);
		@SuppressWarnings("unchecked")
		List<BAM> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return true;
		} else {
			return false;
		}
	}

	public static AddUserVO getUserData(PortalSession portalSession, String merchantId, String user, String role,
			PartyMaster pym, AATMAUtil aatmaUtil, CommonRequestDTO ioMsg) throws PortalException {
		log.info("start creating user for merchant");
		AddUserVO userdata = new AddUserVO();
		userdata.setId(user);
		userdata.setMobile_no(pym.getMobile_no());
		userdata.setEmail(pym.getEmail());
		userdata.setMerchant_id(pym.getParty_instn_id());
		userdata.setRole(role);
		userdata.setSys_role(RMPUtil.fetchSysRoleFromUdfRole(portalSession, userdata.getRole()));
		return userdata;
	}

	// This function works only if the same party type is being created in bulk
	public static void fetchCreatorAndPartyParams(PortalSession portalSession, String merchantType, String relnType)
			throws PortalException {
		JSONParser jsonParser = new JSONParser();
		if (!portalSession.hasObject(InvoiceConstants.INVOICE_MERCHANT_PARTY_PARAMS)) {
			try {
				String merchantparams = PropertyImpl.fetchProperty(portalSession, merchantType);
				JSONObject json = (JSONObject) jsonParser.parse(merchantparams);
				portalSession.storeObject(InvoiceConstants.INVOICE_MERCHANT_PARTY_PARAMS, json);
				if (json.containsKey(InvoiceConstants.VALID_RELN_TYPES_UNDER_THIS_RELN_TYPE)) {
					String validParties = CommonUtil.getStringValueFromJson(json,
							InvoiceConstants.VALID_RELN_TYPES_UNDER_THIS_RELN_TYPE);
					log.info("string value" + validParties);
					// TODO if new party type is added this method has to be changed.currently it
					// checks only for SELLER and BUYER type
					if (!(CommonUtil.isSet(relnType) && (InvoiceConstants.VALID_RELN_TYPES
							.contains(Constants.PIPE_DELIM + relnType + Constants.PIPE_DELIM)))) {
						throw new PortalException(PortalException.INVALID_PARTY_TYPE);
					}
					if (!validParties.contains(Constants.PIPE_DELIM + relnType + Constants.PIPE_DELIM)) {
						throw new PortalException(PortalException.INCORRECT_PARTY_TYPE);
					}
				} else {
					throw new PortalException(PortalException.INVALID_PARTY_TYPE);
				}
			} catch (PortalException e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				if (e.getMessage().equals(PortalException.NOT_SETUP)) {
					throw new PortalException(PortalException.INVALID_MERCHANT_ID);
				} else {
					throw e;
				}
			} catch (ParseException e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
		}
		if (!portalSession.hasObject(InvoiceConstants.INVOICE_PARTY_PARAMS)) {
			try {
				String creatorParams = PropertyImpl.fetchProperty(portalSession, relnType);
				JSONObject json = (JSONObject) jsonParser.parse(creatorParams);
				portalSession.storeObject(InvoiceConstants.INVOICE_PARTY_PARAMS, json);
			} catch (PortalException e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				if (e.getMessage().equals(PortalException.NOT_SETUP)) {
					throw new PortalException(PortalException.INVALID_MERCHANT_ID);
				}
			} catch (ParseException e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
		}
	}

	public static void validatePartyDetails(PortalSession portalSession, PartyVO partyDtls, String merchantId)
			throws PortalException {
		log.info("validate party details, partyDtls : " + CommonUtil.createJsonStrFromObj(partyDtls) + ", merchantId : "
				+ merchantId);
		PartyMaster partyReqData = fetchPartyDetailsOnPartyInstn(portalSession, merchantId);
		if (partyReqData == null) {
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		if (!partyReqData.getParty_instn_id().equals(partyReqData.getReln_merchant_id())) {
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		log.info("partyDtls.getExt_id()" + partyDtls.getParty_code());
		partyDtls.setType(CommonUtil.validateMandatoryInput(partyDtls.getType(), TypeConstants.PARTY_TYPE_LENGTH,
				PortalException.INVALID_PARTY_TYPE));
		partyDtls.setParty_code(CommonUtil.validateMandatoryInput(partyDtls.getParty_code(),
				TypeConstants.EXT_ID_MAX_LENGTH, PortalException.INVALID_PARTY_CODE));
		if (fetchPartyDetailsOnRelnInstnandExtID(portalSession, merchantId, partyDtls.getParty_code()) != null) {
			throw new PortalException(PortalException.INVALID_PARTY);
		}
		fetchCreatorAndPartyParams(portalSession, partyReqData.getReln_code(), partyDtls.getType());
		// TODO trim functionality is being used on each value and then the value is set
		// but this has to be changed to rTrim.
		partyDtls.setName(CommonUtil.validateMandatoryInput(partyDtls.getName(), TypeConstants.NAME_MAX_LENGTH,
				PortalException.NAME_INVALID));
		partyDtls.setMobile_no(
				CommonUtil.validateMandatoryMobile(partyDtls.getMobile_no(), PortalException.MOBILENUMBER_INVALID));
		partyDtls.setEmail(CommonUtil.validateNonMandatoryEmail(partyDtls.getEmail(), TypeConstants.EMAIL_LENGTH,
				PortalException.INVALID_EMAIL_ID));
		partyDtls.setAddress_line1(CommonUtil.validateNonMandatoryBigString(partyDtls.getAddress_line1(),
				TypeConstants.ADDRESS_LENGTH, PortalException.INVALID_ADDRESS_LINE_1_LENGTH));
		partyDtls.setAddress_line2(CommonUtil.validateNonMandatoryBigString(partyDtls.getAddress_line2(),
				TypeConstants.ADDRESS_LENGTH, PortalException.INVALID_ADDRESS_LINE_2_LENGTH));
		partyDtls.setCity(CommonUtil.validateNonMandatoryAlphaChar(partyDtls.getCity(), TypeConstants.CITY_MAX_LENGTH,
				PortalException.INVALID_CITY));
		partyDtls.setState_code(CommonUtil.validateMandatoryInput(partyDtls.getState_code(),
				TypeConstants.STATE_CODE_LENGTH, PortalException.INVALID_STATE_CODE));
		partyDtls.setPin_code(CommonUtil.validateNonMandatoryNum(partyDtls.getPin_code(),
				TypeConstants.PINCODE_MAX_LENGTH, PortalException.INVALID_PINCODE));
		partyDtls.setCountry_code(CommonUtil.validateMandatoryInput(partyDtls.getCountry_code(),
				TypeConstants.COUNTRY_MAX_LENGTH, PortalException.INVALID_COUNTRY_CODE));
		if (!CommonUtil.isSet(CommonUtil.get_country_name(portalSession, partyDtls.getCountry_code()))) {
			throw new PortalException(PortalException.INVALID_COUNTRY_CODE);
		}
		if (!CommonUtil.isSet(
				CommonUtil.get_state_name(portalSession, partyDtls.getCountry_code(), partyDtls.getState_code()))) {
			throw new PortalException(PortalException.INVALID_STATE_CODE);
		}
		partyDtls.setGst_no(CommonUtil.validateNonMandatoryInput(partyDtls.getGst_no(), TypeConstants.GSTIN_MAX_LENGTH,
				PortalException.GSTIN_INVALID));
		partyDtls.setPan_card(CommonUtil.validateNonMandatoryPanNum(partyDtls.getPan_card(),
				TypeConstants.PAN_NO_MAX_LENGTH, PortalException.PAN_NO_INVALID));
		partyDtls.setVirt_acct_id("");
		partyDtls.setUpi_addr("");
		// checks whether the party bank details are mandatory or not
		if (CommonUtil.checkIfJSONContainsATrueValueForTheKey(
				(JSONObject) portalSession.getObject(InvoiceConstants.INVOICE_PARTY_PARAMS),
				InvoiceConstants.BANK_ACCOUNT_DETAILS_REQUIRED_FLAG)) {
			partyDtls.setAcct_no(CommonUtil.trim(partyDtls.getAcct_no()));
			CommonUtil.validateBankAcctNumber(partyDtls.getAcct_no());
			partyDtls.setIfsc_code(CommonUtil.trim(partyDtls.getIfsc_code()));
			CommonUtil.validateBankIfscCode(partyDtls.getIfsc_code());
			partyDtls.setAcc_name(CommonUtil.validateMandatoryInput(partyDtls.getAcc_name(),
					TypeConstants.ACCOUNT_NAME_LENGTH, PortalException.INVALID_ACCOUNT_NAME));
		} else {
			partyDtls.setIfsc_code("");
			partyDtls.setAcc_name("");
			partyDtls.setAcct_no("");
		}
		log.info("validate party details Completed");
	}

	public static void validateMerchantDetails(PortalSession portalSession, String merchantId) throws PortalException {
		log.info("validate for merchant on boarding");
		Merchant_Master_Table merchant = MerchantUtil.fetchMerchant(portalSession, merchantId);
		if (merchant == null) {
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		INMT inmt = MerchantUtil.fetchInstitution(portalSession, merchantId);
		if (!inmt.getInstn_class().equals(InvoiceConstants.SELLER_INSTN_CLASS)) {
			throw new PortalException(PortalException.INVALID_MERCHANT_TYPE);
		}
		PartyMaster partyReqData = fetchPartyDetailsOnPartyInstn(portalSession, merchantId);
		if (partyReqData != null) {
			throw new PortalException(PortalException.DUPLICATE_MERCHANT_ID);
		}
		log.debug("Checking if the virtual address exists for the merchant : " + merchantId);
		ArrayList<IEMP> iempList = (ArrayList<IEMP>) IEMPUtil.getIEMPByInstnIdAndEventId(portalSession, merchantId,
				AATMAConstants.COLLECT);
		if (null == iempList) {
			throw new PortalException(PortalException.VIRTUAL_ADDRESS_NOT_FOUND);
		}
		log.info("merchant validation completed - valid merchant");
	}

	public static void createParty(PortalSession portalSession, String merchantId, PartyVO party, CommonRequestDTO req,
			AATMAUtil aatmaUtil) throws PortalException {
		Integer dueDateOffset = Integer
				.parseInt((new PropertyUtil()).getProperyValue(InvoiceConstants.PARTY_DUE_DATE_OFFSET_PROP));
		String user = CommonUtil.getCurrentUser(req);
		log.info("inmt record creation started");
		party = MerchantUtil.generateMerchantId(portalSession, party);
		INMT inmt = new INMT();
		if (CommonUtil.isSet(party.getInstn_id())) {
			inmt.setInstitution_id(party.getInstn_id());
		} else {
			throw new PortalException(PortalException.UNABLE_TO_GENERATE_INSTN_ID);
		}
		inmt.setType(InvoiceConstants.INVOICE_TYPE);
		inmt.setName(party.getName());
		inmt.setBusiness_contact_mobile(party.getMobile_no());
		if (CommonUtil.isSet(party.getEmail())) {
			inmt.setBusiness_contact_email(party.getEmail());
		}
		if (CommonUtil.isSet(party.getAddress_line1())) {
			inmt.setRegd_address1(party.getAddress_line1());
		}
		if (CommonUtil.isSet(party.getAddress_line2())) {
			inmt.setRegd_address2(party.getAddress_line2());
		}
		if (CommonUtil.isSet(party.getCity())) {
			inmt.setRegd_city(party.getCity());
		}
		inmt.setRegd_state(CommonUtil.get_state_name(portalSession, party.getCountry_code(), party.getState_code()));
		if (CommonUtil.isSet(party.getPin_code())) {
			inmt.setRegd_pincode(party.getPin_code());
		}
		inmt.setRegd_country(CommonUtil.get_country_name(portalSession, party.getCountry_code()));
		if (CommonUtil.isSet(party.getGst_no())) {
			inmt.setGst_no(party.getGst_no());
		}
		if (CommonUtil.isSet(party.getPan_card())) {
			inmt.setPan_no(party.getPan_card());
		}
		JSONObject json = (JSONObject) portalSession.getObject(InvoiceConstants.INVOICE_PARTY_PARAMS);
		String pic = (String) json.get(InvoiceConstants.PARTY_INSTN_CLASS);
		log.info(pic);
		if (CommonUtil.isSet(pic)) {
			inmt.setInstn_class(pic);
		}
		if (CommonUtil.isSet(user)) {
			inmt.setVerified_by(user);
			inmt.setCreated_by(user);
			inmt.setLast_edited_by(user);
		}
		inmt.setVerified_date(new Date(System.currentTimeMillis()));
		inmt.setMod_count(0);
		inmt.setCreated_at(new Date(System.currentTimeMillis()));
		inmt.setLast_edited_at(new Date(System.currentTimeMillis()));
		log.info("insert for inmt being processed");
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, inmt, Constants.INSERT);
		log.info("inmt record created successfully");

		// insert into pym
		log.info("pym creation started");
		PartyMaster pym = new PartyMaster();
		log.info("merchantId" + merchantId);
		if (CommonUtil.isSet(merchantId)) {
			pym.setReln_merchant_id(merchantId);
		}
		String seq = String.valueOf(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,
				InvoiceConstants.PARTY_ID_SEQ));
		log.info("party id sequence num" + seq);
		String party_id = CommonUtil.strLeftPad(seq, InvoiceConstants.APPEND_ZERO, TypeConstants.PARTY_ID_LEN);
		if (CommonUtil.isSet(party_id)) {
			pym.setParty_id(party_id);
		} else {
			throw new PortalException(PortalException.UNABLE_TO_GENERATE_PARTY_ID);
		}
		pym.setParty_instn_id(party.getInstn_id());
		if (CommonUtil.isSet(party.getType())) {
			pym.setParty_category(party.getType());
			pym.setReln_code(party.getType());
		}

		// TODO-create mbt record and generate bene_id when bank account details are
		// required
		pym.setStatus_flg(InvoiceConstants.ACTIVE);
		pym.setDue_date_offset(dueDateOffset);
		if (CommonUtil.isSet(party.getName())) {
			pym.setName(party.getName());
		}
		if (CommonUtil.isSet(party.getAddress_line1())) {
			pym.setAddress1(party.getAddress_line1());
		}
		if (CommonUtil.isSet(party.getAddress_line2())) {
			pym.setAddress2(party.getAddress_line2());
		}
		if (CommonUtil.isSet(party.getCity())) {
			pym.setCity(party.getCity());
		}
		// as per discussion the latest table will contain code
		pym.setState(party.getState_code());
		pym.setCountry(party.getCountry_code());
		if (CommonUtil.isSet(party.getPin_code())) {
			pym.setPincode(party.getPin_code());
		}
		if (CommonUtil.isSet(party.getMobile_no())) {
			pym.setMobile_no(party.getMobile_no());
		}
		if (CommonUtil.isSet(party.getEmail())) {
			pym.setEmail(party.getEmail());
		}
		pym.setMod_count(0);
		if (CommonUtil.isSet(user)) {
			pym.setCreated_by(user);
			pym.setLast_edited_by(user);
		}
		pym.setCreated_at(new Date(System.currentTimeMillis()));
		pym.setLast_edited_at(new Date(System.currentTimeMillis()));
		log.info("external_id" + party.getParty_code());
		pym.setExt_id(party.getParty_code());
		log.info("insert for party master being processed");
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, pym, Constants.INSERT);
		log.info("party master record created successfully");
		if (CommonUtil.isSet(party_id)) {
			party.setId(party_id);
		}

		// wam record for party
		AddWalDTO addWalDTO = new AddWalDTO();
		addWalDTO.setInstn_id(party.getInstn_id());
		addWalDTO.setWallet_inst_id(merchantId);
		// TODO can be modified later if required
		if (CommonUtil.isSet(party.getInstn_id())) {
			addWalDTO.setWallet_fmt_id(party.getInstn_id());
		} else {
			addWalDTO.setWallet_fmt_id(party.getParty_code());
		}
		log.info("creating wallet record for party");
		try {
			aatmaUtil.addWallet(portalSession, addWalDTO);
		} catch (PortalException e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw e;
		} catch (Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		log.info("response received for wallet creation");
		if (!(addWalDTO.getResp_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS))) {
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}

		// VAM record for party - This is used to map the payments made through Virtual
		// Address to the Buyer External ID
		log.info("creating VAM record for party");
		ArrayList<IEMP> iempList = (ArrayList<IEMP>) IEMPUtil.getIEMPByInstnIdAndEventId(portalSession, merchantId,
				AATMAConstants.COLLECT);
		if (null == iempList) {
			throw new PortalException(PortalException.VIRTUAL_ADDRESS_NOT_FOUND);
		}

		StringBuffer partyVirtualAc = new StringBuffer();
		Iterator<IEMP> iempIter = iempList.iterator();
		while (iempIter.hasNext()) {
			IEMP iemp = iempIter.next();
			log.debug("vam record creation, merchantId : " + merchantId + ", virtualStr :" + iemp.getVirtual_str());

			VirtualAddressMapVO virtualAddrMapVO = new VirtualAddressMapVO();
			virtualAddrMapVO = new VirtualAddressMapVO();
			virtualAddrMapVO.setInstn_id(merchantId);
			virtualAddrMapVO.setVirtual_address(iemp.getVirtual_str() + pym.getParty_id());
			virtualAddrMapVO.setUser_id(pym.getExt_id());
			virtualAddrMapVO.setType(Constants.VAM_TYPE_C);
			virtualAddrMapVO.setCreated_at(new Date(System.currentTimeMillis()));
			virtualAddrMapVO.setCreated_by(user);
			virtualAddrMapVO.setLast_edited_at(new Date(System.currentTimeMillis()));
			virtualAddrMapVO.setLast_edited_by(user);

			VirtualAddressMapUtil.insert(portalSession, virtualAddrMapVO);

			partyVirtualAc.append(virtualAddrMapVO.getVirtual_address() + ",");
		}

		if (partyVirtualAc.length() > 0) {
			party.setVirt_acct_id(partyVirtualAc.toString().substring(0, partyVirtualAc.length() - 1));
		} else {
			party.setVirt_acct_id("");
		}
		log.info("VAM record for party created successfully");
		
	}
	

	public static void createMerchant(PortalSession portalSession, String merchantId, MerchMaintainanceDTO merchDtls,
			AATMAUtil aatmaUtil) throws PortalException {
		String user = CommonUtil.getCurrentUser(merchDtls);
		Integer dueDateOffset = Integer
				.parseInt((new PropertyUtil()).getProperyValue(InvoiceConstants.PARTY_DUE_DATE_OFFSET_PROP));
		log.info("started processing for merchant onboarding");
		INMT inmt = MerchantUtil.fetchInstitution(portalSession, merchantId);
		// insert into pym
		PartyMaster pym = new PartyMaster();
		String seq1 = String.valueOf(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,
				InvoiceConstants.PARTY_ID_SEQ));
		log.info("party id sequence num" + seq1);
		String party_id = CommonUtil.strLeftPad(seq1, InvoiceConstants.APPEND_ZERO, TypeConstants.PARTY_ID_LEN);
		if (CommonUtil.isSet(party_id)) {
			pym.setParty_id(party_id);
		} else {
			throw new PortalException(PortalException.UNABLE_TO_GENERATE_PARTY_ID);
		}
		if (CommonUtil.isSet(inmt.getInstitution_id())) {
			pym.setReln_merchant_id(inmt.getInstitution_id());
			pym.setParty_instn_id(inmt.getInstitution_id());
		}
		String reln_code = PropertyImpl.fetchProperty(portalSession,
				InvoiceConstants.INSTN_CL_PREFIX + inmt.getInstn_class());
		if (CommonUtil.isSet(reln_code)) {
			pym.setParty_category(reln_code);
			pym.setReln_code(reln_code);
		}
		pym.setStatus_flg(InvoiceConstants.ACTIVE);
		pym.setDue_date_offset(dueDateOffset);
		pym.setName(inmt.getName());
		if (CommonUtil.isSet(inmt.getRegd_address1())) {
			pym.setAddress1(inmt.getRegd_address1());
		}
		if (CommonUtil.isSet(inmt.getRegd_address2())) {
			pym.setAddress2(inmt.getRegd_address2());
		}
		if (CommonUtil.isSet(inmt.getRegd_city())) {
			pym.setCity(inmt.getRegd_city());
		}
		pym.setState(inmt.getRegd_state());
		if (CommonUtil.isSet(inmt.getRegd_country())) {
			pym.setCountry(inmt.getRegd_country());
		}
		if (CommonUtil.isSet(inmt.getRegd_pincode())) {
			pym.setPincode(inmt.getRegd_pincode());
		}
		pym.setMobile_no(inmt.getBusiness_contact_mobile());
		if (CommonUtil.isSet(inmt.getBusiness_contact_email())) {
			pym.setEmail(inmt.getBusiness_contact_email());
		}
		pym.setMod_count(0);
		if (CommonUtil.isSet(user)) {
			pym.setCreated_by(user);
			pym.setLast_edited_by(user);
		}
		pym.setCreated_at(new Date(System.currentTimeMillis()));
		pym.setLast_edited_at(new Date(System.currentTimeMillis()));
		log.info("insert party master being processed");
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, pym, Constants.INSERT);
		log.info("party master record created Successfully");

		// bam record for merchant
		log.info("bam record create started");
		BAM bam = new BAM();
		String pmp = PropertyUtil.fetchValueForCorePropertyConfiguration(portalSession,
				InvoiceConstants.FP_INVOICE_BANK_ID);
		log.info("bam bank_id" + pmp);
		bam.setBank_id(pmp);// FPINV from pmp record
		String seq = String.valueOf(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,
				InvoiceConstants.BANK_ACCT_ID_SEQ));
		log.info("bam sequence num" + seq);
		String bank_acct_id = CommonUtil.strLeftPad(seq, InvoiceConstants.APPEND_ZERO, TypeConstants.BANK_ACCT_ID_LEN);
		bam.setBank_acct_id(bank_acct_id);// generated id
		bam.setAcct_name(InvoiceConstants.INVOICE_MERCHANT_WALLET);
		bam.setAcct_type(InvoiceConstants.CONSUMER_WALLET);
		bam.setMerchant_id(merchantId);
		bam.setChk_bal_enabled(InvoiceConstants.ENABLED);
		log.info("insert bam being processed");
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, bam, Constants.INSERT);
		log.info("bam record created Successfully");

	}

	public static void createMerchWAM(PortalSession portalSession, String merchantId, CommonRequestDTO ioMsg,
			AATMAUtil aatmaUtil) throws PortalException {
		AddWalDTO merchWallet = new AddWalDTO();
		merchWallet.setInstn_id(merchantId);
		merchWallet.setWallet_inst_id(merchantId);
		merchWallet.setWallet_fmt_id(merchantId);
		log.info(" creating wallet record for merchant");
		try {
			aatmaUtil.addWallet(portalSession, merchWallet);
		} catch (PortalException e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw e;
		} catch (Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		log.info("response received for merchant wallet");
		if (merchWallet.getResp_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS) == false) {
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}

		AddWalDTO merchSundryWallet = new AddWalDTO();
		merchSundryWallet.setInstn_id(merchantId);
		merchSundryWallet.setWallet_inst_id(merchantId);
		merchSundryWallet.setWallet_fmt_id(InvoiceConstants.SUNDRY_WALLET);
		log.info("Creating sundry wallet record");
		try {
			aatmaUtil.addWallet(portalSession, merchSundryWallet);
		} catch (PortalException e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw e;
		} catch (Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		log.info("Response received for merchant sundry wallet");
		if (merchSundryWallet.getResp_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS) == false) {
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}
	
	public static void createBulkPartyUser(PortalSession portalSession, String merchantId, PartyVO party,
			CommonRequestDTO ioMsg, AATMAUtil aatmaUtil) throws PortalException {
		log.info("bert record creation started");
		PartyMaster pym = fetchPartyDetailsOnRelnInstnandExtID(portalSession, merchantId, party.getParty_code());
		String operatorUser = pym.getParty_instn_id();
		String operatorRole = Constants.BUYER_USER_OPERATOR_ROLE;
		AddUserVO operatorUserData = getUserData(portalSession, merchantId, operatorUser, operatorRole, pym, aatmaUtil,
				ioMsg);
		String messageString = UserUtil.fetchAddUserCStructMessage(portalSession, operatorUserData, ioMsg, aatmaUtil);
		log.info("C message String " + messageString);
		String batchId = (String) portalSession.getObject(Constants.BATCH_ID);
		String srlNum = party.getSrl_num();
		log.info("bert record insertion started");
		BERTUtil.createBERTRec(portalSession, ioMsg, batchId, srlNum, AATMAConstants.ADD_USER, messageString);
		log.info("bert record created successfully");
	}

	public static void createSinglePartyUser(PortalSession portalSession, String merchantId, PartyVO party,
			CommonRequestDTO ioMsg, AATMAUtil aatmaUtil) throws PortalException {
		log.info("Creating user of party");
		PartyMaster pym = fetchPartyDetailsOnRelnInstnandExtID(portalSession, merchantId, party.getParty_code());
		String operatorUser = pym.getParty_instn_id();
		String operatorRole = Constants.BUYER_USER_OPERATOR_ROLE;
		AddUserVO operatorUserData = getUserData(portalSession, merchantId, operatorUser, operatorRole, pym, aatmaUtil,
				ioMsg);
		UserUtil.addUser(portalSession, operatorUserData, ioMsg, aatmaUtil);
	}

	public static void createMerchantUser(PortalSession portalSession, String merchantId, CommonRequestDTO ioMsg,
			AATMAUtil aatmaUtil) throws PortalException {
		log.info("Creating users of merchant");
		PartyMaster pym = fetchPartyDetailsOnPartyInstn(portalSession, merchantId);
		String agentUser = Constants.SELLER_AGENT_USER;
		String agentRole = Constants.SELLER_USER_AGENT_ROLE;
		AddUserVO agentUserData = getUserData(portalSession, merchantId, agentUser, agentRole, pym, aatmaUtil, ioMsg);
		UserUtil.addUser(portalSession, agentUserData, ioMsg, aatmaUtil);

		String financeUser = Constants.SELLER_FINANCE_USER;
		String financeRole = Constants.SELLER_USER_FINANCE_ROLE;
		AddUserVO financeUserData = getUserData(portalSession, merchantId, financeUser, financeRole, pym, aatmaUtil,
				ioMsg);
		UserUtil.addUser(portalSession, financeUserData, ioMsg, aatmaUtil);
		log.info("user for merchant created Successfully");
	}

	public static ArrayList<PartyMaster> fetchSubParties(PortalSession portalSession, String merchant_id,
			CommonRequestDTO req, String process_type, String for_mapping) throws PortalException {
		if (!CommonUtil.isSet(for_mapping) && !for_mapping.equals(Constants.YES)) {
			if (InvoiceUtil.checkIfEntityAccessCheckRequired(portalSession, req)) {
				String[] accessType = { EntityAccessConstants.ACCESS_LVL_ALL };
				if (CommonUtil.isSet(process_type)) {
					accessType[1] = process_type;
				}
				StringBuffer strBuff = new StringBuffer();
				strBuff.append("select pym.*  ");
				strBuff.append("from ");
				strBuff.append(" INVOICE_PARTY_MASTER as pym ");
				strBuff.append(" inner join ");
				strBuff.append(" ENTITY_ACCESS_TABLE as eat ");
				strBuff.append(" on ( pym.party_id = eat.to_entity_id  or  eat.to_entity_id = :all_entity_id ) ");
				strBuff.append(" WHERE ");
				strBuff.append(" pym.reln_merchant_id !=pym.party_instn_id ");
				strBuff.append(" AND pym.reln_merchant_id = :merch_id ");
				strBuff.append(" AND eat.from_instn_id = :merch_id ");
				strBuff.append(" AND eat.from_entity_id = :user_id");
				strBuff.append(" AND eat.disable_flg = :act_flag");
				strBuff.append(" AND eat.Access_level IN (:access_list)");
				SQLQuery query = (SQLQuery) portalSession.getCoreSession().createSQLQuery(strBuff.toString())
						.addEntity("pym", PartyMaster.class).setParameter("merch_id", merchant_id)
						.setParameter("all_entity_id", EntityAccessConstants.TO_ALL_ENTITY_ACCESS)
						.setParameter("user_id", req.getUser_id())
						.setParameter("act_flag", EntityAccessConstants.ACTIVE_FLAG.charAt(0))
						.setParameterList("access_list", accessType);
				@SuppressWarnings("unchecked")
				List<PartyMaster> resList = query.list();
				if (resList != null && resList.isEmpty()) {
					return null;
				} else {
					return (ArrayList<PartyMaster>) resList;
				}
			}
		}
		// if it doesnt go into the inner query it would fall in this default query
		Query query = portalSession.getCoreSession()
				.createQuery(" from PartyMaster where"
						+ " reln_merchant_id != party_instn_id and  reln_merchant_id = :reln_merchant_id")
				.setParameter("reln_merchant_id", merchant_id);
		@SuppressWarnings("unchecked")
		List<PartyMaster> resultList = query.list();
		if (resultList != null && resultList.isEmpty()) {
			return null;
		} else {
			return (ArrayList<PartyMaster>) resultList;
		}
	}

	public static ArrayList<PartyDetailsVO> mapPartyDetails(PortalSession portalSession,
			ArrayList<PartyMaster> resList) {
		Iterator<PartyMaster> itr = resList.iterator();
		ArrayList<PartyDetailsVO> mappedList = new ArrayList<PartyDetailsVO>();
		while (itr.hasNext()) {
			PartyMaster req = itr.next();
			mappedList.add(mapPartyData(portalSession, req));
		}
		return mappedList;
	}
	
	public static PartyDetailsVO mapPartyData(PortalSession portalSession,
			PartyMaster req) {
		PartyDetailsVO partyData = new PartyDetailsVO();
		partyData.setParty_id(req.getParty_id());
		partyData.setExt_id(req.getExt_id());
		partyData.setParty_instn_id(req.getParty_instn_id());
		partyData.setParty_name(req.getName());
		partyData.setDue_date_offset(req.getDue_date_offset());
		partyData.setReln_merchant_id(req.getReln_merchant_id());
		return partyData;
	}


}
