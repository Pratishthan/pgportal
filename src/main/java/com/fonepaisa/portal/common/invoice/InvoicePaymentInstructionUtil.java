package com.fonepaisa.portal.common.invoice;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.simple.JSONObject;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.EntityAccessConstants;
import com.fonepaisa.portal.common.EntityAccessUtil;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.invoice.InvoiceInstructionHeaderTable;
import com.fonepaisa.portal.db.core.invoice.InvoicePaymentInstructionTable;
import com.fonepaisa.portal.db.core.EntityAccessTable;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoicePymtInstructionListDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoicePymtInstructionListVO;
import com.fonepaisa.portal.dto.process.CapturePayData;
import com.fonepaisa.portal.dto.process.CollectPayData;
import com.fonepaisa.portal.dto.process.ProcessAcctHoldDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstrAndPymtCreateProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoicePaymentInstructionDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoicePaymentInstructionReviewDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoicePaymentInstructionVO;
import com.fonepaisa.portal.exception.PortalException;

public class InvoicePaymentInstructionUtil {
	private static Logger log = Logger.getLogger(InvoicePaymentInstructionUtil.class.getName());

	public static final String INSTR_STATUS_ALL = "all";
	public static final String INSTR_STATUS_INITIATED = "initiated";
	public static final String INSTR_STATUS_APPROVED = "approved";
	public static final String INSTR_STATUS_REJECTED = "rejected";
	public static final String INSTR_STATUS_EXECUTED = "executed";
	public static final String INSTR_STATUS_SUBMITTED = "submitted";
	public static String WALLET_DATA = "WALLET_DATA";
	public static JSONObject instrStatusMap = new JSONObject();
	static {
		instrStatusMap.put(INSTR_STATUS_ALL, "");
		instrStatusMap.put(INSTR_STATUS_INITIATED, InvoiceConstants.PYMT_INSTR_STATUS_INITIATED_CODE);
		instrStatusMap.put(INSTR_STATUS_APPROVED, InvoiceConstants.PYMT_INSTR_STATUS_APPROVED_CODE);
		instrStatusMap.put(INSTR_STATUS_REJECTED, InvoiceConstants.PYMT_INSTR_STATUS_REJECTED_CODE);
		instrStatusMap.put(INSTR_STATUS_EXECUTED, InvoiceConstants.PYMT_INSTR_STATUS_EXECUTED_CODE);
		instrStatusMap.put(INSTR_STATUS_SUBMITTED, InvoiceConstants.PYMT_INSTR_STATUS_SUBMITTED_CODE);
	}

	private static String genInvPymtInstrReferenceId(PortalSession portalSession) {
		String seq = DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,
				InvoiceConstants.INV_PYMT_INSTR_ID_SEQ).toString();
		String seqStr = InvoiceConstants.PYMT_INSTR_PREFIX + StringUtils.reverse(
				CommonUtil.strLeftPad(seq, InvoiceConstants.APPEND_ZERO, TypeConstants.INV_PYMT_INSTR_ID_MAX_LENGTH - 1));
		return seqStr;
	}
	
	private static boolean isValidInstrType(String instrType) throws PortalException {
		if (InvoiceConstants.PYMT_INSTR_TYPE_OSS.equals(instrType) 
				|| InvoiceConstants.PYMT_INSTR_TYPE_TPF.equals(instrType)
				|| InvoiceConstants.PYMT_INSTR_TYPE_FP.equals(instrType)) {
			return true;
		}

		throw new PortalException(PortalException.INVALID_INV_PYMT_INSTR_TYPE);
	}

	private static boolean isValidPymtMode(String instrType, String pymtMode) throws PortalException {
		if (InvoiceConstants.PYMT_INSTR_TYPE_OSS.equals(instrType)) {
			if (InvoiceConstants.PYMT_MODE_OSS_CASH.equals(pymtMode) 
					|| InvoiceConstants.PYMT_MODE_OSS_CHEQUE.equals(pymtMode)
					|| InvoiceConstants.PYMT_MODE_OSS_AC_TRFR.equals(pymtMode)) {
				return true;
			}
		} else if (InvoiceConstants.PYMT_INSTR_TYPE_TPF.equals(instrType)) {
			if (InvoiceConstants.PYMT_MODE_TPF_LENDING.equals(pymtMode)) {
				return true;
			}
		} else if (InvoiceConstants.PYMT_INSTR_TYPE_FP.equals(instrType)) {
			if (InvoiceConstants.PYMT_MODE_OSS_PG.equals(pymtMode) 
					|| InvoiceConstants.PYMT_MODE_OSS_VIRTUAL_AC.equals(pymtMode)
					|| InvoiceConstants.PYMT_MODE_FP_WALLET.equals(pymtMode)) {
				return true;
			}
		}

		throw new PortalException(PortalException.INVALID_INV_PYMT_MODE);
	}

	private static boolean isPymtThroughWallet(String instrType, String pymtMode) throws PortalException {
		if (InvoiceConstants.PYMT_INSTR_TYPE_FP.equals(instrType)
					&& InvoiceConstants.PYMT_MODE_FP_WALLET.equals(pymtMode)) {
				return true;
		}
		return false;
	}
	
	public static void validateInvPymtInstrCreateData(PortalSession portalSession, 
			InvoicePaymentInstructionDTO req,CommonRequestDTO authObj)
			throws PortalException {
		log.info("In validateInvPymtInstrCreateData, req : " + CommonUtil.createJsonStrFromObj(req)
		 +" authObj "+ CommonUtil.createJsonStrFromObj(authObj));
		
		JSONObject json = InvoiceUtil.validateReqInstnDetails(portalSession, authObj, req.getSeller_instn_id(),
				req.getBuyer_instn_id(), null, null, null, false);
		if (!CommonUtil.isSet(req.getBuyer_instn_id())) {
			req.setBuyer_instn_id((String) json.get(InvoiceConstants.BUYER_INSTN_ID));
		}
		if (!CommonUtil.isSet(req.getSeller_instn_id())) {
			req.setSeller_instn_id((String) json.get(InvoiceConstants.SELLER_INSTN_ID));
		}
		
		InvoicePaymentInstructionVO pymtInstrData = req.getPymt_instr_data();
		if (null == pymtInstrData) {
			throw new PortalException(PortalException.INVALID_INV_PYMT_INSTR_DATA);
		}

		// Mandatory fields
		String instrId = pymtInstrData.getInstr_id();
		if (CommonUtil.isSet(instrId)) {
			CommonUtil.validateMandatoryInput(instrId, TypeConstants.INV_PYMT_INSTR_ID_MAX_LENGTH,
					PortalException.INVALID_INV_PYMT_INSTR_ID);
		}

		if (null == pymtInstrData.getInstr_date()) {
			throw new PortalException(PortalException.INVALID_INSTR_DATE);
		}
		Date pymtInstrDate = CommonUtil.validateDateFormat(pymtInstrData.getInstr_date(), Constants.DATE_REQ_FORMAT,
				PortalException.INVALID_INSTR_DATE);
		Date today = new Date();
		if (pymtInstrDate.compareTo(today) > 0) {
			throw new PortalException(PortalException.PYMT_INSTR_DATE_GREATER_THAN_TODAY);
		}

		BigDecimal instrAmt = pymtInstrData.getInstr_amt();
		if (null == instrAmt) {
			throw new PortalException(PortalException.INVOICE_PYMT_INSTR_AMT_MANDATORY);
		}
		
		if (instrAmt.compareTo(CommonUtil.initAmount()) <= 0) {
			throw new PortalException(PortalException.INVALID_INVOICE_PYMT_INSTR_AMT);
		}
		if (instrAmt.compareTo(CommonUtil.maxAmount()) > 0) {
			throw new PortalException(PortalException.INVALID_INVOICE_PYMT_INSTR_AMT);
		}
		
		String instrType = pymtInstrData.getInstr_type();
		if (null == instrType) {
			throw new PortalException(PortalException.INVALID_INV_PYMT_INSTR_TYPE);
		}
		
		String pymtMode = pymtInstrData.getPymt_mode();
		if (null == pymtMode) {
			throw new PortalException(PortalException.INVALID_INV_PYMT_INSTR_PYMT_MODE);
		}
		
		CommonUtil.validateMandatoryInput(instrType, TypeConstants.INV_PYMT_INSTR_TYPE_MAX_LENGTH,
				PortalException.INVALID_INV_PYMT_INSTR_TYPE);
		isValidInstrType(instrType);
			
		CommonUtil.validateMandatoryInput(pymtMode, TypeConstants.INV_PYMT_INSTR_PYMT_MODE_MAX_LENGTH,
				PortalException.INVALID_INV_PYMT_INSTR_PYMT_MODE);
		isValidPymtMode(instrType, pymtMode);
		
		if (InvoiceConstants.PYMT_INSTR_TYPE_OSS.equals(instrType) && InvoiceConstants.PYMT_MODE_OSS_CHEQUE.equals(pymtMode)) {
			CommonUtil.validateMandatoryInput(pymtInstrData.getExt_instr_ref(),
				TypeConstants.INV_PYMT_INSTR_EXT_REF_REMARKS_MAX_LENGTH, PortalException.INVALID_EXT_PYMT_REMARKS);
		} else {
			CommonUtil.validateNonMandatoryInput(pymtInstrData.getExt_instr_ref(),
					TypeConstants.INV_PYMT_INSTR_EXT_REF_REMARKS_MAX_LENGTH, PortalException.INVALID_EXT_PYMT_REMARKS);
		}

		BigDecimal walletAmt = pymtInstrData.getWallet_amt();
		if (walletAmt ==null) {
			pymtInstrData.setWallet_amt(CommonUtil.initAmount());
		}
		
		if(isPymtThroughWallet(instrType, pymtMode) && walletAmt.compareTo(CommonUtil.initAmount()) > 0) {
			throw new PortalException(PortalException.INVALID_WALLET_PYMT_INSTR_AMT);
		}
		String agentId = pymtInstrData.getAgent_id();
		
		if (InvoiceConstants.PYMT_INSTR_TYPE_OSS.equals(instrType)) {
			CommonUtil.validateMandatoryInput(agentId, TypeConstants.USER_ID_LENGTH, PortalException.INVALID_AGENT_ID);
		} else {
			CommonUtil.validateNonMandatoryInput(agentId, TypeConstants.USER_ID_LENGTH, PortalException.INVALID_AGENT_ID);
		}
		
		if (CommonUtil.isSet(agentId)) {
			Uaut_Table userRec = null;
			try {
				userRec = UserUtil.getUserDetailsOnFMTID(portalSession, req.getSeller_instn_id(), agentId);
			} catch (PortalException e) {
				if (PortalException.USER_ID_INVALID.equals(e.getMessage())) {
					throw new PortalException(PortalException.INVALID_AGENT_ID);
				} else {
					throw e;
				}
			}
			if (null == userRec) {
			throw new PortalException(PortalException.INVALID_AGENT_ID);
		}
		
		String buyerPartyId = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, req.getBuyer_instn_id()).getParty_id();
		EntityAccessTable entityData = EntityAccessUtil.checkEntityAccess(portalSession, userRec.getUser_instn_Id(), userRec.getUser_Id(), 
				req.getBuyer_instn_id(), buyerPartyId, EntityAccessConstants.RES_TYPE_INVOICE, EntityAccessConstants.ACCESS_LVL_ALL);
		if (null == entityData) {
			throw new PortalException(PortalException.AGENT_NOT_AUTHORIZED_FOR_BUYER);
			}
		}
		
		/*As part of the current design, instruction ID will always be available. 
		 * But the in case later we go back to the original design where payment instruction is 
		 * independent of invoice and instruction information, then code need not be changed
		 * 
		 * Also, at this point of time, 1 invoice instruction can be mapped to only 1 payment instruction. 
		 * */ 
		String invInstrId = pymtInstrData.getInv_instr_id();
		if (CommonUtil.isSet(invInstrId)) {
			CommonUtil.validateMandatoryInput(invInstrId, TypeConstants.INV_INSTR_ID_MAX_LENGTH,
					PortalException.INVALID_INSTR_ID);
			InvoiceInstructionHeaderTable instrHdrTbl = InvoiceInstructionUtil.fetchInstrHdrByInstrId(portalSession,
					req.getSeller_instn_id(), req.getBuyer_instn_id(), invInstrId, false);
			if (null == instrHdrTbl) {
				throw new PortalException(PortalException.INVALID_INSTR_ID);
			}
			
			InvoicePaymentInstructionTable pymtInstrTblData = fetchInvPymtInstrByInvInstrId(portalSession, invInstrId);
			if (null != pymtInstrTblData) {
				//A payment instruction already exists against the instruction. Hence throw an Exception.
				throw new PortalException(PortalException.INVOICE_PYMT_INSTR_ALREADY_MAPPED_TO_INVOICE_INSTR_ID);
			}
		}
		
		// Non-mandatory fields
		CommonUtil.validateNonMandatoryInput(pymtInstrData.getRemarks(),
				TypeConstants.INV_PYMT_INSTR_REMARKS_MAX_LENGTH, PortalException.INVALID_PYMT_INSTR_REMARKS);

		pymtInstrData.setInstr_exp_date("");
		log.info("validateInvPymtInstrCreateData, validation is successful");
	}

	public static void createPymtInstruction(PortalSession portalSession, 
			InvoicePaymentInstructionDTO req,CommonRequestDTO authObj,
			AATMAUtil aatmaUtil) throws PortalException {
		log.info("In createPymtInstruction, req : " + CommonUtil.createJsonStrFromObj(req)
		  + " authObj "+CommonUtil.createJsonStrFromObj(authObj));

		String sellerInstnId = req.getSeller_instn_id();
		PartyMaster sellerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, sellerInstnId);
		String sellerPartyId = sellerPartyMaster.getParty_id();

		String buyerInstnId = req.getBuyer_instn_id();
		PartyMaster buyerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, buyerInstnId);
		String buyerPartyId = buyerPartyMaster.getParty_id();

		InvoicePaymentInstructionVO pymtInstrData = req.getPymt_instr_data();
		String instrType = pymtInstrData.getInstr_type();
		InvoicePaymentInstructionTable invPymtTableData = new InvoicePaymentInstructionTable();
		String pymtInstrId = genInvPymtInstrReferenceId(portalSession);
		log.debug("createPymtInstruction, pymtInstrId : " + pymtInstrId);
		invPymtTableData.setInstr_id(pymtInstrId);
		invPymtTableData.setInstr_date(CommonUtil.getSqlDateObjFromString(pymtInstrData.getInstr_date(), PortalException.INVALID_INSTR_DATE));
		invPymtTableData.setOrig_instr_amt(pymtInstrData.getInstr_amt());
		invPymtTableData.setInstr_amt(pymtInstrData.getInstr_amt());
		invPymtTableData.setDr_cr_ind(String.valueOf(Constants.CR_IND));
		invPymtTableData.setInstr_type(instrType);
		invPymtTableData.setPymt_mode(pymtInstrData.getPymt_mode());
		if (CommonUtil.isSet(pymtInstrData.getExt_instr_ref())) {
			invPymtTableData.setExt_instr_ref(pymtInstrData.getExt_instr_ref());
		}
		invPymtTableData.setStatus_flg(InvoiceConstants.PYMT_INSTR_STATUS_INITIATED_CODE);	
		
		if (CommonUtil.isSet(pymtInstrData.getRemarks())) {
			invPymtTableData.setRemarks(pymtInstrData.getRemarks());
		}
		invPymtTableData.setSeller_party_id(sellerPartyId);
		invPymtTableData.setBuyer_party_id(buyerPartyId);
		
		if (CommonUtil.isSet(pymtInstrData.getAgent_id())) {
			Uaut_Table userRec = UserUtil.getUserDetailsOnFMTID(portalSession, req.getSeller_instn_id(),
					pymtInstrData.getAgent_id());
			invPymtTableData.setAgent_id(sellerInstnId + Constants.HYPHEN + userRec.getUser_Id());
			invPymtTableData.setAgent_instn_id(sellerInstnId);
			invPymtTableData.setAgent_user_id(userRec.getUser_Id());
		}
		
		String invInstrId = pymtInstrData.getInv_instr_id();
		invPymtTableData.setInv_instr_id(invInstrId);
		
		if (InvoiceConstants.PYMT_INSTR_TYPE_FP.equals(invPymtTableData.getInstr_type()) 
				&& InvoiceConstants.PYMT_MODE_OSS_VIRTUAL_AC.equals(invPymtTableData.getPymt_mode())) {
			CollectPayData collectPayData = new CollectPayData();
			collectPayData.setAmount(invPymtTableData.getInstr_amt().doubleValue());
			collectPayData.setConsumer_reference(buyerPartyMaster.getExt_id());
			collectPayData.setInvoice_id(invPymtTableData.getInstr_id());
			aatmaUtil.collectPayment(portalSession, collectPayData, authObj);
			
			String pymtRef = collectPayData.getPayment_reference();
			invPymtTableData.setPayment_reference(pymtRef);
			try {
				//Set expiry date in Payment Instruction Table
				java.sql.Date expDate = CommonUtil.getCustomSqlDate(Constants.DB_DATE_FORMAT, collectPayData.getExpiry_date());
				invPymtTableData.setInstr_exp_date(expDate);
				
				//Set expiry date in Invoice Instruction Table				
				InvoiceInstructionHeaderTable instrHdrTbl = InvoiceInstructionUtil.fetchInstrHdrByInstrId(portalSession,
						req.getSeller_instn_id(), req.getBuyer_instn_id(), invInstrId, false);
				instrHdrTbl.setInstr_exp_date(expDate);
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, instrHdrTbl, Constants.MODIFY);
			} catch (ParseException e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
			}
		}
		
		if(CommonUtil.isSet(pymtInstrData.getWallet_hold_id())) {
			invPymtTableData.setHold_id(pymtInstrData.getWallet_hold_id());
		}
		if(pymtInstrData.getWallet_amt().compareTo(CommonUtil.initAmount())>0) {
			invPymtTableData.setWallet_amt(pymtInstrData.getWallet_amt());
		}
		if (InvoiceConstants.PYMT_INSTR_TYPE_OSS.equals(instrType)) {
			invPymtTableData.setColl_status_flg(InvoiceConstants.COLL_STATUS_INITIATED);
		}
		invPymtTableData.setAddnl_info(pymtInstrData.getAddnl_info());
		invPymtTableData.setMod_count(0);
		invPymtTableData.setCreated_by(CommonUtil.getCurrentUser(authObj));
		invPymtTableData.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
		invPymtTableData.setLast_edited_by(CommonUtil.getCurrentUser(authObj));
		invPymtTableData.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));

		pymtInstrData.setInstr_id(pymtInstrId);

		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, invPymtTableData,
				Constants.INSERT);
		JSONObject jsonData = CommonUtil.createJsonObjFromObj(mapTblToVO(portalSession, invPymtTableData, Constants.DATE_RESP_FORMAT));
		if (InvoiceConstants.PYMT_INSTR_TYPE_OSS.equals(instrType)) {
			InvoiceUtil.sendNotification(jsonData, InvoiceConstants.NOTIF_INV_PYMT_INSTR_CREATED, 
					req.getBuyer_instn_id(), req.getSeller_instn_id(), authObj.getInstn_id(), portalSession);
		} else if (InvoiceConstants.PYMT_INSTR_TYPE_TPF.equals(instrType)) {
			CommonUtil.sendOperationsEmail(jsonData, InvoiceConstants.PYMT_INSTR_TPF_REQUESTED);
		}
		log.info("createPymtInstruction, pymtInstrId : " + pymtInstrId + ", payment instruction created successfully");
	}

	public static void validateFetchReq(PortalSession portalSession, InvoicePymtInstructionListDTO req)
			throws PortalException {
		log.info("In validateFetchReq, req : " + CommonUtil.createJsonStrFromObj(req));
		
		JSONObject json = InvoiceUtil.validateReqInstnAndAgentDetails(portalSession, req,
				req.getSeller_instn_id(), req.getBuyer_instn_id(), req.getAgent_id());
		if (!CommonUtil.isSet(req.getBuyer_instn_id())) {
			req.setBuyer_instn_id((String) json.get(InvoiceConstants.BUYER_INSTN_ID));
		}
		if (!CommonUtil.isSet(req.getSeller_instn_id())) {
			req.setSeller_instn_id((String) json.get(InvoiceConstants.SELLER_INSTN_ID));
		}
		
		Date fromDate = CommonUtil.validateDateFormat(req.getInstr_from_date(), Constants.DATE_REQ_FORMAT, PortalException.FROM_DATE_INVALID);
		Date endDate = CommonUtil.validateDateFormat(req.getInstr_end_date(), Constants.DATE_REQ_FORMAT, PortalException.END_DATE_INVALID);
		if (endDate.compareTo(fromDate) < 0) {
			throw new PortalException(PortalException.FROM_DATE_GREATER_THAN_TO_DATE);
		}
		
		String reqInstrStatus = req.getInstr_status();
		if (CommonUtil.isSet(reqInstrStatus)) {
			if (instrStatusMap.containsKey(reqInstrStatus) == false) {
				throw new PortalException(PortalException.INVALID_INVOICE_STATE);
			}
		} else {
			req.setInstr_status(INSTR_STATUS_ALL);
		}

		InvoiceUtil.validateLastIndex(portalSession, req.getLast_index());

		CommonUtil.validateNonMandatoryInput(req.getInstr_id(), TypeConstants.INV_PYMT_INSTR_ID_MAX_LENGTH,
				PortalException.INVALID_INV_PYMT_INSTR_ID);
		
		//instrType is mandatory to be provided for payment mode
		String instrType = req.getInstr_type();
		String pymtMode = req.getPymt_mode();
		
		CommonUtil.validateNonMandatoryInput(instrType, TypeConstants.INV_PYMT_INSTR_TYPE_MAX_LENGTH,
				PortalException.INVALID_INV_PYMT_INSTR_TYPE);
		if (CommonUtil.isSet(instrType)) {
			isValidInstrType(instrType);
			
			CommonUtil.validateNonMandatoryInput(pymtMode, TypeConstants.INV_PYMT_INSTR_PYMT_MODE_MAX_LENGTH,
					PortalException.INVALID_INV_PYMT_INSTR_PYMT_MODE);
			if (CommonUtil.isSet(pymtMode)) {
				isValidPymtMode(instrType, pymtMode);
			}
		} else {
			if (CommonUtil.isSet(pymtMode)) {
				throw new PortalException(PortalException.INVALID_INV_PYMT_INSTR_TYPE);
			}
		}
		
		String agentId = req.getAgent_id();
		if (CommonUtil.isSet(agentId)) {
			CommonUtil.validateNonMandatoryInput(agentId, TypeConstants.USER_ID_LENGTH, PortalException.INVALID_AGENT_ID);
			
			Uaut_Table userRec = UserUtil.getUserDetailsOnFMTID(portalSession, req.getSeller_instn_id(), agentId);
			if (null == userRec) {
				throw new PortalException(PortalException.INVALID_AGENT_ID);
			}
		}
	}

	public static ArrayList<InvoicePaymentInstructionTable> fetchInvPymtInstrList(PortalSession portalSession,
			InvoicePymtInstructionListDTO req, Integer max_records) throws PortalException {
		log.info("In fetchInvPymtInstrList, req : " + CommonUtil.createJsonStrFromObj(req));
		
		String buyer_party_id  = "";
		String seller_party_id  = "";
		if(CommonUtil.isSet(req.getBuyer_instn_id())) {
			buyer_party_id = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, req.getBuyer_instn_id()).getParty_id();
		}
		if(CommonUtil.isSet(req.getSeller_instn_id())) {
			seller_party_id = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, req.getSeller_instn_id()).getParty_id(); 
		}
		Integer start_index = InvoiceUtil.validateLastIndex(portalSession, req.getLast_index());
		String instr_status = req.getInstr_status();
		String instr_from_date = req.getInstr_from_date();
		String instr_end_date = req.getInstr_end_date();
		String instr_id = req.getInstr_id();
		String instr_type = req.getInstr_type();
		String pymt_mode = req.getPymt_mode();
		
		String agent_id = null;
		if (CommonUtil.isSet(req.getAgent_id())) {
			Uaut_Table userRec = UserUtil.getUserDetailsOnFMTID(portalSession, req.getSeller_instn_id(), req.getAgent_id());
			agent_id = req.getSeller_instn_id() + Constants.HYPHEN + userRec.getUser_Id();
		}
		
		StringBuffer hbmQuery = new StringBuffer();
		String status_list = (String) instrStatusMap.get(instr_status);
		hbmQuery.append(" 1=1 ");

		if (CommonUtil.isSet(buyer_party_id)) {
			hbmQuery.append(" and buyer_party_id = :buyer_party_id ");
		}
		if (CommonUtil.isSet(seller_party_id)) {
			hbmQuery.append(" and seller_party_id = :seller_party_id ");
		}
		if (CommonUtil.isSet(status_list)) {
			hbmQuery.append(" and status_flg in (:status_flg) ");
		}
		if (CommonUtil.isSet(instr_type)) {
			hbmQuery.append(" and instr_type in (:instr_type) ");
		}
		if (CommonUtil.isSet(pymt_mode)) {
			hbmQuery.append(" and pymt_mode in (:pymt_mode) ");
		}
		if (CommonUtil.isSet(agent_id)) {
			hbmQuery.append(" and agent_id in (:agent_id) ");
		}
		if (CommonUtil.isSet(instr_id)) {
			hbmQuery.append(" and instr_id = :instr_id ");
		} else {
			if (CommonUtil.isSet(instr_from_date)) {
				hbmQuery.append(" and instr_date >= TO_DATE(:instr_from_date,'YYYY-MM-DD') ");
			}
			if (CommonUtil.isSet(instr_end_date)) {
				hbmQuery.append(" and instr_date <= TO_DATE(:instr_end_date,'YYYY-MM-DD') ");
			}
		}
		log.debug("fetchInvPymtInstrList, hbmQuery :" + hbmQuery.toString());
		
		Query query = portalSession.getCoreSession()
				.createQuery(" from InvoicePaymentInstructionTable where " + hbmQuery + " order by instr_date desc");
		if (CommonUtil.isSet(buyer_party_id)) {
			query.setParameter("buyer_party_id", buyer_party_id);
		}
		if (CommonUtil.isSet(seller_party_id)) {
			query.setParameter("seller_party_id", seller_party_id);
		}
		if (CommonUtil.isSet(status_list)) {
			String[] statusStrArr = status_list.split(Pattern.quote(","));
			query.setParameterList("status_flg", statusStrArr);
		}
		if (CommonUtil.isSet(instr_type)) {
			query.setParameter("instr_type", instr_type);
		}
		if (CommonUtil.isSet(pymt_mode)) {
			query.setParameter("pymt_mode", pymt_mode);
		}
		if (CommonUtil.isSet(agent_id)) {
			query.setParameter("agent_id", agent_id);
		}
		if (CommonUtil.isSet(instr_id)) {
			query.setParameter("instr_id", instr_id);
		} else {
			if (CommonUtil.isSet(instr_from_date)) {
				query.setParameter("instr_from_date", instr_from_date);
			}
			if (CommonUtil.isSet(instr_end_date)) {
				query.setParameter("instr_end_date", instr_end_date);
			}
		}
		if (start_index != null) {
			query.setFirstResult(start_index);
		}
		if (max_records != null) {
			query.setMaxResults(max_records + 1);
		}
		@SuppressWarnings("unchecked")
		ArrayList<InvoicePaymentInstructionTable> resultList = (ArrayList<InvoicePaymentInstructionTable>) query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		} else {
			if (max_records != null) {
				if (resultList.size() == (max_records + 1)) {
					portalSession.storeObject(InquireConstants.MORE_EXISTS_FLAG, Constants.YES);
					log.debug("max records " + max_records);
					log.debug("records start " + resultList.size());
					resultList.remove(resultList.size() - 1);
					log.debug("records end " + resultList.size());
				} else {
					portalSession.storeObject(InquireConstants.MORE_EXISTS_FLAG, Constants.NO);
				}
			} else {
				portalSession.storeObject(InquireConstants.MORE_EXISTS_FLAG, Constants.NO);
			}
			if (start_index != null) {
				portalSession.storeObject(InquireConstants.LAST_INDEX, start_index + resultList.size());
			} else {
				portalSession.storeObject(InquireConstants.LAST_INDEX, resultList.size());
			}
			return resultList;
		}
	}

	public static ArrayList<InvoicePymtInstructionListVO> mapInvPymtInstrTblArrayToInvPymtInstrVOArray(
			PortalSession portalSession, ArrayList<InvoicePaymentInstructionTable> invoicePymtInstrTableArr,
			String dateFormat) throws PortalException {
		log.info("In mapInvPymtInstrTblArrayToInvPymtInstrVOArray, invoicePymtInstrTableArr : "
				+ CommonUtil.createJsonStrFromObj(invoicePymtInstrTableArr));
		Iterator<InvoicePaymentInstructionTable> itr = invoicePymtInstrTableArr.iterator();
		ArrayList<InvoicePymtInstructionListVO> invPymtInstrVOArr = new ArrayList<InvoicePymtInstructionListVO>();
		while (itr.hasNext()) {
			InvoicePymtInstructionListVO invData = mapTblToVO(portalSession, itr.next(), dateFormat);
			log.info("mapInvPymtInstrTblArrayToInvPymtInstrVOArray, invData : "
					+ CommonUtil.createJsonStrFromObj(invData));
			invPymtInstrVOArr.add(invData);
		}
		return invPymtInstrVOArr;
	}

	private static InvoicePymtInstructionListVO mapTblToVO(PortalSession portalSession,
			InvoicePaymentInstructionTable invPymtInstrTbl, String dateFormat) throws PortalException {
		SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
		InvoicePymtInstructionListVO invPymtInstrVO = new InvoicePymtInstructionListVO();
		invPymtInstrVO.setInstr_id(invPymtInstrTbl.getInstr_id());
		invPymtInstrVO.setInstr_date(sdf.format(invPymtInstrTbl.getInstr_date()));
		invPymtInstrVO.setOrig_instr_amt(invPymtInstrTbl.getOrig_instr_amt());
		invPymtInstrVO.setInstr_amt(invPymtInstrTbl.getInstr_amt());
		invPymtInstrVO.setDr_cr_ind(invPymtInstrTbl.getDr_cr_ind());
		invPymtInstrVO.setPymt_mode(invPymtInstrTbl.getPymt_mode());
		invPymtInstrVO.setExt_instr_ref(invPymtInstrTbl.getExt_instr_ref());
		invPymtInstrVO.setStatus_flg(invPymtInstrTbl.getStatus_flg());
		invPymtInstrVO.setSeller_party_id(invPymtInstrTbl.getSeller_party_id());
		invPymtInstrVO.setBuyer_party_id(invPymtInstrTbl.getBuyer_party_id());
		PartyMaster buyerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, invPymtInstrTbl.getBuyer_party_id());
		invPymtInstrVO.setBuyer_name(buyerPartyMaster.getName());
		invPymtInstrVO.setBuyer_instn_id(buyerPartyMaster.getParty_instn_id());
		invPymtInstrVO.setSeller_instn_id(buyerPartyMaster.getReln_merchant_id());
		
		invPymtInstrVO.setInv_instr_id(invPymtInstrTbl.getInv_instr_id());
		
		if (null != invPymtInstrTbl.getInstr_exp_date()) {
			invPymtInstrVO.setInstr_exp_date(sdf.format(invPymtInstrTbl.getInstr_exp_date()));
		}
		
		if (CommonUtil.isSet(invPymtInstrTbl.getAgent_id())) {
			String agentId = invPymtInstrTbl.getAgent_id();
			String[] agentIdArr = agentId.split(Constants.HYPHEN);
			invPymtInstrVO.setAgent_id(UserUtil.getFmtUserId(portalSession, agentIdArr[0], agentIdArr[1]));
		}

		if (CommonUtil.isSet(invPymtInstrTbl.getRemarks())) {
			invPymtInstrVO.setRemarks(invPymtInstrTbl.getRemarks());
		}

		if (null != invPymtInstrTbl.getVerified_date()) {
			invPymtInstrVO.setVerified_date(sdf.format(invPymtInstrTbl.getVerified_date()));
		}

		if (CommonUtil.isSet(invPymtInstrTbl.getVerified_by())) {
			invPymtInstrVO.setVerified_by(invPymtInstrTbl.getVerified_by());
		}
		
		if (CommonUtil.isSet(invPymtInstrTbl.getVerification_remarks())) {
			invPymtInstrVO.setVerification_remarks(invPymtInstrTbl.getVerification_remarks());
		}
		return invPymtInstrVO;
	}

	public static InvoicePaymentInstructionTable fetchInvPymtInstrByInstrId(PortalSession portalSession, String instrId) throws PortalException {
		Query query = portalSession.getCoreSession().createQuery(
				" from InvoicePaymentInstructionTable where instr_id = :instr_id");
		query.setParameter("instr_id", instrId);
		List<InvoicePaymentInstructionTable> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return null;
		} else {
			return resultList.get(0);
		}
	}
	
	public static InvoicePaymentInstructionTable fetchInvPymtInstrByInvInstrId(PortalSession portalSession, String invInstrId) throws PortalException {
		Query query = portalSession.getCoreSession().createQuery(
				" from InvoicePaymentInstructionTable where inv_instr_id = :inv_instr_id");
		query.setParameter("inv_instr_id", invInstrId);
		List<InvoicePaymentInstructionTable> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return null;
		} else {
			return resultList.get(0);
		}
	}

	public static void validateInvPymtInstrReviewReq(PortalSession portalSession,
			InvoicePaymentInstructionReviewDTO req,CommonRequestDTO authObj) throws PortalException {
		log.info("In validateInvPymtInstrReviewReq, req : " + CommonUtil.createJsonStrFromObj(req)
		+" auth obj "+CommonUtil.createJsonStrFromObj(authObj));
		
		JSONObject json = InvoiceUtil.validateReqInstnDetails(portalSession, authObj, req.getSeller_instn_id(),
				req.getBuyer_instn_id(), null, null, null, false);
		if (!CommonUtil.isSet(req.getBuyer_instn_id())) {
			req.setBuyer_instn_id((String) json.get(InvoiceConstants.BUYER_INSTN_ID));
		}
		if (!CommonUtil.isSet(req.getSeller_instn_id())) {
			req.setSeller_instn_id((String) json.get(InvoiceConstants.SELLER_INSTN_ID));
		}
		
		String instrId = req.getInstr_id();
		CommonUtil.validateMandatoryInput(instrId, TypeConstants.INV_PYMT_INSTR_ID_MAX_LENGTH,
				PortalException.INVALID_INV_PYMT_INSTR_ID);
		
		InvoicePaymentInstructionTable invPymtTableData = InvoicePaymentInstructionUtil.fetchInvPymtInstrByInstrId(portalSession, instrId);
		if (null == invPymtTableData) {
			throw new PortalException(PortalException.INVALID_INV_PYMT_INSTR_ID);
		}
		
		if (InvoiceConstants.PYMT_INSTR_TYPE_OSS.equals(invPymtTableData.getInstr_type()) == false) {
			throw new PortalException(PortalException.INVALID_INV_PYMT_INSTR_TYPE);
		}
		
		String sellerInstnId = req.getSeller_instn_id();
		PartyMaster sellerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, sellerInstnId);
		String sellerPartyId = sellerPartyMaster.getParty_id();

		String buyerInstnId = req.getBuyer_instn_id();
		PartyMaster buyerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, buyerInstnId);
		String buyerPartyId = buyerPartyMaster.getParty_id();
				
		if (invPymtTableData.getSeller_party_id().equals(sellerPartyId) == false) {
			throw new PortalException(PortalException.INVALID_SELLER_INSTN_ID);
		}
		
		if (invPymtTableData.getBuyer_party_id().equals(buyerPartyId) == false) {
			throw new PortalException(PortalException.INVALID_BUYER_INSTN_ID);
		}
		
		String action = req.getAction();
		BigDecimal instrAmt = req.getInstr_amt();
		if (instrAmt.compareTo(CommonUtil.initAmount()) <= 0 || instrAmt.compareTo(CommonUtil.maxAmount()) > 0) {
			throw new PortalException(PortalException.INVOICE_PYMT_INSTR_AMT_MANDATORY);
		}
		if (InvoiceConstants.PYMT_INSTR_REQ_ACTION_APPROVE.equals(action)) {
			if (InvoiceConstants.PYMT_INSTR_TYPE_OSS.equals(invPymtTableData.getInstr_type())) {
				//Validate amount against original instruction amount only if it is cash payment
				BigDecimal origInstrAmt = invPymtTableData.getOrig_instr_amt();
				if (InvoiceConstants.PYMT_MODE_OSS_CASH.equals(invPymtTableData.getPymt_mode())) {
					if (instrAmt.compareTo(origInstrAmt) > 0) {
						throw new PortalException(PortalException.INVOICE_PYMT_INSTR_AMT_CANNOT_BE_MORE_THAN_ORIG_AMT);
					}
				} else {
					if (instrAmt.compareTo(origInstrAmt) != 0) {
						throw new PortalException(PortalException.INVOICE_PYMT_INSTR_AMT_CANNOT_BE_DIFFERENT_THAN_ORIG_AMT);
					}
				}
			} else {
				//If any other type of instruction comes, then throw an error
				throw new PortalException(PortalException.INVALID_INV_PYMT_INSTR_TYPE);
			}
		} else {
			if (InvoiceConstants.PYMT_INSTR_TYPE_OSS.equals(invPymtTableData.getInstr_type())) {
				req.setInstr_amt(invPymtTableData.getOrig_instr_amt());
				log.info("validateInvPymtInstrReviewReq, instr_amt field is ignored for Reject flow");
			} else {
				throw new PortalException(PortalException.INVALID_INV_PYMT_INSTR_TYPE);
			}
		}
		
		String status = invPymtTableData.getStatus_flg();
		if (InvoiceConstants.PYMT_INSTR_REQ_ACTION_APPROVE.equals(action) && InvoiceConstants.PYMT_INSTR_STATUS_APPROVED_CODE.equals(status)) {
			throw new PortalException(PortalException.PYMT_INSTR_ALREADY_APPROVED);
		} else if (InvoiceConstants.PYMT_INSTR_REQ_ACTION_REJECT.equals(action) && InvoiceConstants.PYMT_INSTR_STATUS_REJECTED_CODE.equals(status)) {
			throw new PortalException(PortalException.PYMT_INSTR_ALREADY_REJECTED);
		}
		
		if (InvoiceConstants.PYMT_INSTR_STATUS_INITIATED_CODE.equals(status) == false
				&& InvoiceConstants.PYMT_INSTR_STATUS_SUBMITTED_CODE.equals(status) == false) {
			throw new PortalException(PortalException.INVALID_INV_PYMT_STATUS);
		}
		
		// Non-mandatory fields
		CommonUtil.validateNonMandatoryInput(req.getRemarks(), 
				TypeConstants.INV_PYMT_INSTR_REMARKS_MAX_LENGTH, PortalException.INVALID_PYMT_INSTR_REMARKS);
	}
	
	public static void reviewPymtInstruction(PortalSession portalSession,
			InvoicePaymentInstructionReviewDTO req, AATMAUtil aatmaUtil,CommonRequestDTO authObj) throws PortalException {
		log.info("In reviewPymtInstruction, req : " + CommonUtil.createJsonStrFromObj(req)
		+" auth Obj "+CommonUtil.createJsonStrFromObj(authObj));
		String pymtInstrId = req.getInstr_id();
		InvoicePaymentInstructionTable invPymtTableData = InvoicePaymentInstructionUtil.fetchInvPymtInstrByInstrId(portalSession, pymtInstrId);
		PartyMaster buyerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, invPymtTableData.getBuyer_party_id());
		
		invPymtTableData.setInstr_amt(req.getInstr_amt());
		
		String action = req.getAction();
		String invInstrId = invPymtTableData.getInv_instr_id();
		if (InvoiceConstants.PYMT_INSTR_REQ_ACTION_APPROVE.equals(action)) {
			log.debug("reviewPymtInstruction, before sending collect request ");
			CollectPayData collectPayData = new CollectPayData();
			collectPayData.setAmount(invPymtTableData.getInstr_amt().doubleValue());
			collectPayData.setConsumer_reference(buyerPartyMaster.getExt_id());
			collectPayData.setInvoice_id(invPymtTableData.getInstr_id());
			aatmaUtil.collectPayment(portalSession, collectPayData, authObj);
			String pymtRef = collectPayData.getPayment_reference();
			log.debug("reviewPymtInstruction, after sending collect request, pymtRef : " + pymtRef);
			
			CapturePayData capturePayData = new CapturePayData();
			capturePayData.setInvoice_id(invPymtTableData.getInstr_id());
			capturePayData.setPymt_mode(invPymtTableData.getPymt_mode());
			capturePayData.setPymt_addnl_info(invPymtTableData.getExt_instr_ref());
			capturePayData.setAmount(invPymtTableData.getInstr_amt().doubleValue());
			capturePayData.setConsumer_reference(buyerPartyMaster.getExt_id());
			capturePayData.setPayment_reference(pymtRef);
			
			PartyMaster sellerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, invPymtTableData.getSeller_party_id());
			capturePayData.setInstn_id(sellerPartyMaster.getParty_instn_id());
			aatmaUtil.capturePayment(portalSession, capturePayData, authObj);
			log.debug("reviewPymtInstruction, after sending capture request, pymtRef : " + pymtRef);
			
			invPymtTableData.setPayment_reference(pymtRef);
			invPymtTableData.setStatus_flg(InvoiceConstants.PYMT_INSTR_STATUS_APPROVED_CODE);
		} else if (InvoiceConstants.PYMT_INSTR_REQ_ACTION_REJECT.equals(action)) {
			invPymtTableData.setStatus_flg(InvoiceConstants.PYMT_INSTR_STATUS_REJECTED_CODE);
			
			//Mark the instruction as cancelled
			log.debug("reviewPymtInstruction, before cancelling instruction id : " + invInstrId);
			InvoiceInstructionUtil.cancelInstruction(portalSession, authObj, req.getSeller_instn_id(), req.getBuyer_instn_id(), invInstrId, false);
			log.debug("reviewPymtInstruction, after cancelling instruction id : " + invInstrId);
		}
		
		invPymtTableData.setVerified_by(CommonUtil.getCurrentUser(authObj));
		invPymtTableData.setVer_by_instn_id(authObj.getInstn_id());
		invPymtTableData.setVer_by_user_id(authObj.getUser_id());
		invPymtTableData.setVerified_date(new java.sql.Date(System.currentTimeMillis()));
		if (CommonUtil.isSet(req.getRemarks())) {
			invPymtTableData.setVerification_remarks(req.getRemarks());
		}
		invPymtTableData.setLast_edited_by(CommonUtil.getCurrentUser(authObj));
		invPymtTableData.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, invPymtTableData,
				Constants.MODIFY);
		
		log.debug("reviewPymtInstruction, going to send notification");
		JSONObject jsonData = CommonUtil.createJsonObjFromObj(mapTblToVO(portalSession, invPymtTableData, Constants.DATE_RESP_FORMAT));
		String eventId = InvoiceConstants.PYMT_INSTR_REQ_ACTION_APPROVE.equals(action) ? 
				InvoiceConstants.NOTIF_INV_PYMT_INSTR_APPROVED : InvoiceConstants.NOTIF_INV_PYMT_INSTR_REJECTED;
		String instrType = invPymtTableData.getInstr_type();
		if (InvoiceConstants.PYMT_INSTR_TYPE_OSS.equals(instrType)) {
			InvoiceUtil.sendNotification(jsonData, eventId, req.getBuyer_instn_id(), req.getSeller_instn_id(),
					authObj.getInstn_id(), portalSession);
		}/* else if (InvoiceConstants.PYMT_INSTR_TYPE_TPF.equals(instrType)) {
			CommonUtil.sendOperationsEmail(jsonData, InvoiceConstants.PYMT_INSTR_TPF_REVIEWED);
		}*/
		
		log.info("reviewPymtInstruction, pymtInstrId : " + pymtInstrId + ", payment instruction reviewed successfully for action : " + action);
	}
	public static void markPymtInstrExecuted(PortalSession portalSession, CommonRequestDTO req, 
			String invInstrId, AATMAUtil aatmaUtil) throws PortalException {
		/*log.info("In markPymtInstrExecuted, req : " + CommonUtil.createJsonStrFromObj(req) + ", invInstrId : " + invInstrId);
		
		InvoicePaymentInstructionTable invPymtInstrTblData = InvoicePaymentInstructionUtil.fetchInvPymtInstrByInvInstrId(portalSession, invInstrId);
		if (null == invPymtInstrTblData) {
			log.debug("markPymtInstrExecuted, No record matching to the Invoice Instruction found. Invoice Instruction ID : " + invInstrId);
			return;
		}
		
		String pymtInstrType = invPymtInstrTblData.getInstr_type();
		log.debug("markPymtInstrExecuted, pymtInstrType : " + pymtInstrType);
		
		String pymtInstrPaymentMode = invPymtInstrTblData.getPymt_mode();
		log.debug("markPymtInstrExecuted, pymtInstrPaymentMode : " + pymtInstrPaymentMode);
		 
		if (InvoiceConstants.PYMT_INSTR_TYPE_FP.equals(pymtInstrType)) {
			if (InvoiceConstants.PYMT_MODE_OSS_PG.equals(pymtInstrPaymentMode) 
					|| InvoiceConstants.PYMT_MODE_OSS_VIRTUAL_AC.equals(pymtInstrPaymentMode)) {
				log.debug("markPymtInstrExecuted, going to update payment instruction as executed. "
						+ "Payment Instruction ID : " + invPymtInstrTblData.getInstr_id());
				
				invPymtInstrTblData.setStatus_flg(InvoiceConstants.PYMT_INSTR_STATUS_EXECUTED_CODE);
				
				invPymtInstrTblData.setLast_edited_by(CommonUtil.getCurrentUser(req));
				invPymtInstrTblData.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
				
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, invPymtInstrTblData, Constants.MODIFY);
			}
		} else {
			//Do nothing. No status change happens for other type of payment instructions.
			log.debug("markPymtInstrExecuted, no status change will be done for payment instruction. "
					+ "Payment Instruction ID : " + invPymtInstrTblData.getInstr_id());
		}*/
		
		updatePymtInstrStatus(portalSession, req, invInstrId, InvoiceConstants.PYMT_INSTR_STATUS_EXECUTED_CODE, aatmaUtil);
	}
	
	public static void markPymtInstrFailed(PortalSession portalSession, CommonRequestDTO req, 
			String invInstrId, AATMAUtil aatmaUtil) throws PortalException {
		updatePymtInstrStatus(portalSession, req, invInstrId, InvoiceConstants.PYMT_INSTR_STATUS_FAILED_CODE, aatmaUtil);
	}
	
	public static void markPymtInstrCancelled(PortalSession portalSession, CommonRequestDTO req, 
			String invInstrId, AATMAUtil aatmaUtil) throws PortalException {
		updatePymtInstrStatus(portalSession, req, invInstrId, InvoiceConstants.PYMT_INSTR_STATUS_CANCELLED_CODE, aatmaUtil);
	}
	
	private static void updatePymtInstrStatus(PortalSession portalSession, CommonRequestDTO req, 
			String invInstrId, String status, AATMAUtil aatmaUtil) throws PortalException {
		log.info("In updatePymtInstrStatus, req : " + CommonUtil.createJsonStrFromObj(req) + ", invInstrId : " + invInstrId);
		
		InvoicePaymentInstructionTable invPymtInstrTblData = InvoicePaymentInstructionUtil.fetchInvPymtInstrByInvInstrId(portalSession, invInstrId);
		if (null == invPymtInstrTblData) {
			log.debug("updatePymtInstrStatus, No record matching to the Invoice Instruction found. Invoice Instruction ID : " + invInstrId);
			return;
		}
		if(status.equals(InvoiceConstants.PYMT_INSTR_STATUS_FAILED_CODE)
				|| status.equals(InvoiceConstants.PYMT_INSTR_STATUS_FAILED_CODE)) {
			try{
				String buyerInstnId = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, invPymtInstrTblData.getBuyer_party_id()).getParty_instn_id(); 
				String sellerInstnId = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, invPymtInstrTblData.getSeller_party_id()).getParty_instn_id(); 
				InvoicePaymentInstructionUtil.releaseHoldBalanceIfExists(invPymtInstrTblData.getHold_id(),
						req, portalSession, aatmaUtil, buyerInstnId, sellerInstnId, 
						invInstrId, CommonUtil.createJsonObjFromObj(req),invPymtInstrTblData.getWallet_amt().doubleValue());
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
			}
		}
		String pymtInstrType = invPymtInstrTblData.getInstr_type();
		log.debug("updatePymtInstrStatus, pymtInstrType : " + pymtInstrType);
		
		String pymtInstrPaymentMode = invPymtInstrTblData.getPymt_mode();
		log.debug("updatePymtInstrStatus, pymtInstrPaymentMode : " + pymtInstrPaymentMode);
		 
		if (InvoiceConstants.PYMT_INSTR_TYPE_FP.equals(pymtInstrType)) {
			if (InvoiceConstants.PYMT_MODE_OSS_PG.equals(pymtInstrPaymentMode) 
					|| InvoiceConstants.PYMT_MODE_OSS_VIRTUAL_AC.equals(pymtInstrPaymentMode)
					|| InvoiceConstants.PYMT_MODE_FP_WALLET.equals(pymtInstrPaymentMode)) {
				log.debug("updatePymtInstrStatus, going to update payment instruction as executed. "
						+ "Payment Instruction ID : " + invPymtInstrTblData.getInstr_id());
				
				invPymtInstrTblData.setStatus_flg(status);
				invPymtInstrTblData.setColl_status_flg(InvoiceConstants.COLL_STATUS_INITIATED);
				invPymtInstrTblData.setLast_edited_by(CommonUtil.getCurrentUser(req));
				invPymtInstrTblData.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
				
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, invPymtInstrTblData, Constants.MODIFY);
			}
		} else {
			//Do nothing. No status change happens for other type of payment instructions.
			log.debug("updatePymtInstrStatus, no status change will be done for payment instruction. "
					+ "Payment Instruction ID : " + invPymtInstrTblData.getInstr_id());
		}
	}
	public static void holdWalletBalanceIfReqd(PortalSession portalSession, InvoiceInstrAndPymtCreateProcessDTO req
			,AATMAUtil aatmaUtil) throws PortalException {
		if(req.getPymt_instr_data().getInstr_type().equals(InvoiceConstants.PYMT_INSTR_TYPE_OSS)) {
			log.debug(" outside settelment so check if wallet balance exists to hold");
			req.setInstr_id(InvoiceInstructionUtil.genInvInstrReferenceId(portalSession));
			if(req.getPymt_instr_data().getWallet_amt().compareTo(CommonUtil.initAmount()) > 0) {
				PartyMaster pym = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, 
						req.getBuyer_instn_id());
				wallet_account_master wam = WalletUtil.fetchWallet(portalSession, 
						pym.getReln_merchant_id(), pym.getParty_instn_id());
				portalSession.storeObject(WALLET_DATA, wam);
				log.debug(" hold amount "+req.getPymt_instr_data().getWallet_amt());
				try{
					ProcessAcctHoldDTO walletHold = WalletUtil.holdReleaseWalletBalance(portalSession, 
						wam.getWallet_fmt_id(), req.getPymt_instr_data().getWallet_amt(), wam.getInstn_id(),
						InvoiceConstants.HOLD_BALANCE_MSG+req.getInstr_id(), "", Constants.HOLD_BAL,
						Constants.E_WALLET, aatmaUtil);
					if(walletHold.getResponse_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
						log.debug(" holded amount with ref "+walletHold.getHold_id());
						req.getPymt_instr_data().setWallet_hold_id(walletHold.getHold_id());
					}else {
						throw new PortalException(PortalException.FAILED_TO_HOLD_BALANCE);
					}
				}catch(PortalException e) {
					throw e;
				}
			}
		}		
	}

	public static void releaseHoldBalanceIfExists(String hold_id, CommonRequestDTO authObj, PortalSession portalSession,
			AATMAUtil aatmaUtil, String buyer_instn_id, String seller_instn_id,String instr_id,JSONObject dataJson
			,Double hold_amt) {
		if(CommonUtil.isSet(hold_id)) {
			log.debug("trying to release "+hold_id);
			try {
				wallet_account_master wam ;
				if(portalSession.hasObject(WALLET_DATA)) {
					wam = (wallet_account_master) portalSession.getObject(WALLET_DATA);
				}else {
					PartyMaster pym = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, buyer_instn_id);
					wam = WalletUtil.fetchWallet(portalSession, 
							pym.getReln_merchant_id(), pym.getParty_instn_id());
				}
				ProcessAcctHoldDTO walletHold = WalletUtil.holdReleaseWalletBalance(portalSession, 
					wam.getWallet_fmt_id(), CommonUtil.initAmount(), wam.getInstn_id(),
					InvoiceConstants.RELEASE_BALANCE_MSG+instr_id, hold_id, Constants.RELEASE_BAL,
					Constants.E_WALLET, aatmaUtil);
				if(walletHold.getResponse_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
					log.debug("successfully released the hold");
					return;
				}else {
					ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.INV_INSTRUCTION_CREATE_AND_PYMNT_CREATE,
							"", dataJson, "release hold failed with "+walletHold.getResponse_display_message(),
							walletHold.getResponse_code(), "",
							hold_id , "", hold_amt,
							CommonUtil.getCurrentUser(authObj), Constants.MAX_SEVERITY, 
							Constants.OPERATIONS_CATEGORY, "", portalSession);
				}
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
				ExceptionHandlerTableUtil.createExceptionRequest("invoice instr match",
						"", CommonUtil.createJsonObjFromObj(authObj), "release hold failed with "+e.getMessage(),
						e.getMessage(), "",hold_id , "", hold_amt,CommonUtil.getCurrentUser(authObj), 
						Constants.MAX_SEVERITY, Constants.OPERATIONS_CATEGORY, "", portalSession);
			}
		}else {
			log.debug("no hold to release");
		}		
	}

	public static ArrayList<InvoicePaymentInstructionTable> fetchPymtInstructions(PortalSession portalSession, 
			ArrayList<String> pmt_instr_list,
			String instn_id, String user_id, Character coll_status_flg,String coll_ref) {
		
		StringBuffer strBuf = new StringBuffer();
		strBuf.append(" 1=1 ");
		
		if(pmt_instr_list !=null && !pmt_instr_list.isEmpty()) {
			strBuf.append(" and instr_id in (:pmt_instr_list) ");
		}
		if(CommonUtil.isSet(instn_id)) {
			strBuf.append(" and agent_instn_id = :instn_id ");
		}
		if(CommonUtil.isSet(user_id)) {
			strBuf.append(" and agent_user_id = :user_id ");
		}
		if(CommonUtil.isSet(coll_ref)) {
			strBuf.append(" and coll_ref = :coll_ref ");
		}
		if(coll_status_flg!=null) {
			strBuf.append(" and coll_status_flg = :coll_status_flg ");
		}
		
		Query qry = portalSession.getCoreSession().createQuery(" from InvoicePaymentInstructionTable "
				+ "where "+strBuf.toString());
		if(pmt_instr_list !=null && !pmt_instr_list.isEmpty()) {
			qry.setParameterList("pmt_instr_list", pmt_instr_list);
		}
		if(CommonUtil.isSet(instn_id)) {
			qry.setParameter("instn_id",instn_id);
		}
		if(CommonUtil.isSet(user_id)) {
			qry.setParameter("user_id",user_id);
		}
		if(CommonUtil.isSet(coll_ref)) {
			qry.setParameter("coll_ref",coll_ref);
		}
		if(coll_status_flg!=null) {
			qry.setParameter("coll_status_flg",coll_status_flg);
		}
		List<InvoicePaymentInstructionTable>  resList = qry.list();
		if(resList ==  null || resList.isEmpty()) {
			return null;
		}else {
			return (ArrayList<InvoicePaymentInstructionTable>) resList;
		}
	}
	
	public static void updateCollRefForPymtInstructions(PortalSession portalSession,ArrayList<String> pymt_instr_list
			,String coll_ref,CommonRequestDTO req) {
		Iterator<String> itr = pymt_instr_list.iterator();
		while(itr.hasNext()) {
			String pymt_instr_id =  itr.next();
			try {
				InvoicePaymentInstructionTable pymtInstr = fetchInvPymtInstrByInstrId(portalSession, pymt_instr_id);
				pymtInstr.setColl_status_flg(InvoiceConstants.COLL_STATUS_SUBMITTED);
				pymtInstr.setColl_ref(coll_ref);
				pymtInstr.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
				pymtInstr.setLast_edited_by(CommonUtil.getCurrentUser(req));
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, pymtInstr, Constants.MODIFY);
			} catch (PortalException e) {
				log.error(LoggerUtil.getStackTrace(e));
			}
		}
	}
	
	public static void approvePymtInstructionsOnCollAppr(PortalSession portalSession,String coll_ref,
			CommonRequestDTO req, AATMAUtil aatmaUtil) throws PortalException {
		ArrayList<InvoicePaymentInstructionTable> pymtList = fetchPymtInstructions(portalSession, null, null, null, null, coll_ref);
		if(pymtList == null || pymtList.isEmpty()) {
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		Iterator<InvoicePaymentInstructionTable> itr       = pymtList.iterator();
		while(itr.hasNext()) {
			InvoicePaymentInstructionTable pymtInstr =  itr.next();
			
			if (InvoiceConstants.PYMT_INSTR_TYPE_OSS.equals(pymtInstr.getInstr_type())) {
				//Validate amount against original instruction amount only if it is cash payment
				BigDecimal origInstrAmt = pymtInstr.getOrig_instr_amt();
				if (InvoiceConstants.PYMT_MODE_OSS_CASH.equals(pymtInstr.getPymt_mode())) {
					try {
						PartyMaster sellerDetails = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, pymtInstr.getSeller_party_id());
						PartyMaster buyerDetails = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, pymtInstr.getBuyer_party_id());
						InvoicePaymentInstructionReviewDTO request =  new InvoicePaymentInstructionReviewDTO();
						request.setInstr_id(pymtInstr.getInstr_id());
						request.setInstr_amt(pymtInstr.getOrig_instr_amt());
						request.setAction(InvoiceConstants.PYMT_INSTR_REQ_ACTION_APPROVE);
						request.setSeller_instn_id(sellerDetails.getParty_instn_id());
						request.setBuyer_instn_id(buyerDetails.getParty_instn_id());
						validateInvPymtInstrReviewReq(portalSession, request, req);
						reviewPymtInstruction(portalSession, request, aatmaUtil,req);
					}catch(Exception e) {
						log.error(LoggerUtil.getStackTrace(e));
						ExceptionHandlerTableUtil.createExceptionRequest("InvCollAppr", "", CommonUtil.createJsonObjFromObj(pymtInstr),
								"Accepted Collection form but failed to approve cash req", e.getMessage(), 
								"", coll_ref, "", pymtInstr.getOrig_instr_amt().doubleValue(), 
								CommonUtil.getCurrentUser(req), Constants.MAX_SEVERITY,Constants.DEVELOPER_CATEGORY, "",
								portalSession);
					}
				}else if (InvoiceConstants.PYMT_MODE_OSS_CHEQUE.equals(pymtInstr.getPymt_mode())) {
					pymtInstr.setStatus_flg(InvoiceConstants.PYMT_INSTR_STATUS_SUBMITTED_CODE);
				}
			}
			pymtInstr.setColl_status_flg(InvoiceConstants.COLL_STATUS_APPROVED);
			pymtInstr.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
			pymtInstr.setLast_edited_by(CommonUtil.getCurrentUser(req));

			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, pymtInstr, Constants.MODIFY);
		}
	}
}
