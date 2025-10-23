package com.fonepaisa.portal.common.invoice;

import java.math.BigDecimal;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.hibernate.LockMode;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.type.StandardBasicTypes;
import org.json.simple.JSONObject;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.InvoiceTable;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.db.core.invoice.InvoiceInstructionHeaderTable;
import com.fonepaisa.portal.db.core.invoice.InvoiceInstructionTable;
import com.fonepaisa.portal.dto.common.InvoiceTableData;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.batch.invoice.InvoiceMatchDTO;
import com.fonepaisa.portal.dto.batch.invoice.InvoiceMatchRecordVO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoiceInstructionListDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoiceInstructionListVO;
import com.fonepaisa.portal.dto.process.ProcessAcctHoldDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstrAndPymtCreateProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionCreateProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionDeleteProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionMatchProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionVO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.inquiry.invoice.InvoiceListImpl;

@SuppressWarnings("unchecked")
public class InvoiceInstructionUtil {
	private static Logger log = Logger.getLogger(InvoiceInstructionUtil.class.getName());

	private static final String SELLER_PARTY_ID = "sellerPartyId";
	private static final String BUYER_PARTY_ID = "buyerPartyId";

	public static final String TRAN_DATE = "tranDate";
	public static final String TRAN_ID = "tranId";
	public static final String PART_TRAN_ID = "partTranId";

	private static final String EVENT_ID_MATCH = "MATCH";
	private static final String EVENT_ID_UN_MATCH = "UNMAT";

	public static final String EXECUTE_FLG = "executeFlg";
	public static final String TOT_INSTR_AMT = "totInstrAmt";

	public static JSONObject instrStatusMap = new JSONObject();
	static {
		instrStatusMap.put(InvoiceConstants.INV_INSTR_STATUS_ALL_DESC, "");
		instrStatusMap.put(InvoiceConstants.INV_INSTR_STATUS_INITIATED_DESC,
				InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE);
		instrStatusMap.put(InvoiceConstants.INV_INSTR_STATUS_EXECUTED_DESC,
				InvoiceConstants.INV_INSTR_STATUS_EXECUTED_CODE);
		instrStatusMap.put(InvoiceConstants.INV_INSTR_STATUS_CANCELLED_DESC,
				InvoiceConstants.INV_INSTR_STATUS_CANCELLED_CODE);
		instrStatusMap.put(InvoiceConstants.INV_INSTR_STATUS_FORCE_CANCELLED_DESC,
				InvoiceConstants.INV_INSTR_STATUS_FORCE_CANCELLED_CODE);
	}

	public static boolean isValidEventId(String status) {
		if (EVENT_ID_MATCH.equals(status) || EVENT_ID_UN_MATCH.equals(status)) {
			return true;
		}

		return false;
	}

	public static boolean isValidInstrStatus(String status) {
		if (instrStatusMap.containsKey(status)) {
			return true;
		}
		return false;
	}
	
	public static String getInvInstrSrlNum(int srlNo) {
		return CommonUtil.strLeftPad(Integer.toString(srlNo), InvoiceConstants.APPEND_ZERO,
				TypeConstants.INV_INSTR_SRL_NUM_MAX_LENGTH);
	}

	private static InvoiceInstructionTable mapInvInstrVOToEntity(PortalSession portalSession,
			InvoiceInstructionCreateProcessDTO req, InvoiceInstructionVO reqInstrData, int srlNum,
			CommonRequestDTO authObj)
			throws PortalException {
		log.info("in mapInvInstrVOToEntity, reqInstrData : " + CommonUtil.createJsonStrFromObj(reqInstrData)
				+ ", srlNum : " + srlNum);
		InvoiceInstructionTable instrTblData = new InvoiceInstructionTable();

		String invoiceId = reqInstrData.getInvoice_id();
		BigDecimal instrAmt = reqInstrData.getInstr_amt();
		InvoiceTable invoice = InvoiceTableUtil.fetchInvoice(portalSession, invoiceId, req.getSeller_instn_id());

		instrTblData.setInstr_id(req.getInstr_id());
		instrTblData.setInstr_srl_num(getInvInstrSrlNum(srlNum));
		instrTblData.setInstr_date(new Date(System.currentTimeMillis()));
		instrTblData.setInv_reference(invoice.getInv_reference());
		instrTblData.setInstr_amt(instrAmt.doubleValue());
		instrTblData.setDr_cr_ind(Constants.CR_IND.toString());
		instrTblData.setStatus_flg(InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE);
		// instrTblData.setIs_final_payment(reqInstrData.getIs_final_pymt());
		if (CommonUtil.isSet(reqInstrData.getRemarks())) {
			instrTblData.setRemarks(reqInstrData.getRemarks());
		}
		instrTblData.setSeller_party_id((String) portalSession.getObject(SELLER_PARTY_ID));
		instrTblData.setBuyer_party_id((String) portalSession.getObject(BUYER_PARTY_ID));

		instrTblData.setTax_amt1(0.0);
		instrTblData.setTax_amt2(0.0);
		instrTblData.setTds_amt(0.0);

		instrTblData.setCreated_by(CommonUtil.getCurrentUser(authObj));
		instrTblData.setCreated_at(new Date(System.currentTimeMillis()));
		instrTblData.setLast_edited_by(CommonUtil.getCurrentUser(authObj));
		instrTblData.setLast_edited_at(new Date(System.currentTimeMillis()));

		return instrTblData;
	}

	public static void mapInvInstrHdrVOToEntity(PortalSession portalSession,
			InvoiceInstructionCreateProcessDTO req,CommonRequestDTO authObj)
			throws PortalException {
		log.info("in mapInvInstrHdrVOToEntity, req : " + CommonUtil.createJsonStrFromObj(req));
		String buyerInstnId = req.getBuyer_instn_id();
		PartyMaster buyerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, buyerInstnId);
		String buyerPartyId = buyerPartyMaster.getParty_id();

		String sellerInstnId = req.getSeller_instn_id();
		PartyMaster sellerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, sellerInstnId);
		String sellerPartyId = sellerPartyMaster.getParty_id();

		portalSession.storeObject(SELLER_PARTY_ID, sellerPartyId);
		portalSession.storeObject(BUYER_PARTY_ID, buyerPartyId);

		BigDecimal totalInstrAmt = new BigDecimal(0);
		BigDecimal totalTaxAmt1 = new BigDecimal(0);
		BigDecimal totalTaxAmt2 = new BigDecimal(0);
		BigDecimal totalTdsAmt = new BigDecimal(0);

		ArrayList<InvoiceInstructionVO> reqInstrDataList = req.getInstr_data();
		for (int instrDataIdx = 0; instrDataIdx < reqInstrDataList.size(); instrDataIdx++) {
			InvoiceInstructionVO reqInstrData = reqInstrDataList.get(instrDataIdx);
			InvoiceInstructionTable instrTblData = mapInvInstrVOToEntity(portalSession, req, reqInstrData,
					instrDataIdx + 1,authObj);

			totalInstrAmt = totalInstrAmt.add(reqInstrData.getInstr_amt());
			totalTaxAmt1 = totalTaxAmt1.add(BigDecimal.valueOf(0.0));
			totalTaxAmt2 = totalTaxAmt2.add(BigDecimal.valueOf(0.0));
			totalTdsAmt = totalTdsAmt.add(BigDecimal.valueOf(0.0));

			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, instrTblData,
					Constants.INSERT);
		}

		InvoiceInstructionHeaderTable invInstrHdr = new InvoiceInstructionHeaderTable();
		invInstrHdr.setInstr_id(req.getInstr_id());
		invInstrHdr.setInstr_date(new Date(System.currentTimeMillis()));

		invInstrHdr.setStatus_flg(InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE);
		if (CommonUtil.isSet(req.getRemarks())) {
			invInstrHdr.setRemarks(req.getRemarks());
		}
		invInstrHdr.setSeller_party_id(sellerPartyId);
		invInstrHdr.setBuyer_party_id(buyerPartyId);
		invInstrHdr.setDr_cr_ind(String.valueOf(Constants.CR_IND));

		invInstrHdr.setTotal_instr_amt(totalInstrAmt.doubleValue());
		invInstrHdr.setTotal_tax_amt1(totalTaxAmt1.doubleValue());
		invInstrHdr.setTotal_tax_amt2(totalTaxAmt2.doubleValue());
		invInstrHdr.setTotal_tds_amt(totalTdsAmt.doubleValue());

		invInstrHdr.setCreated_by(CommonUtil.getCurrentUser(authObj));
		invInstrHdr.setCreated_at(new Date(System.currentTimeMillis()));
		invInstrHdr.setLast_edited_by(CommonUtil.getCurrentUser(authObj));
		invInstrHdr.setLast_edited_at(new Date(System.currentTimeMillis()));

		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, invInstrHdr,
				Constants.INSERT);
	}

	public static void createInstruction(PortalSession portalSession, InvoiceInstructionCreateProcessDTO req,
			CommonRequestDTO authObj)
			throws PortalException {
		log.info("in createInstruction, req : " + CommonUtil.createJsonStrFromObj(req)+
				" auth obj "+ CommonUtil.createJsonStrFromObj(authObj));
		if(!CommonUtil.isSet(req.getInstr_id())) {
			req.setInstr_id(genInvInstrReferenceId(portalSession));
		}
		mapInvInstrHdrVOToEntity(portalSession, req,authObj);
	}

	public static String genInvInstrReferenceId(PortalSession portalSession) {
		String seq = DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,
				InvoiceConstants.INV_INSTR_ID_SEQ).toString();
		String seqStr = InvoiceConstants.INV_INSTR_ID_PREFIX + StringUtils.reverse(
				CommonUtil.strLeftPad(seq, InvoiceConstants.APPEND_ZERO, TypeConstants.INV_INSTR_ID_MAX_LENGTH - 1));
		return seqStr;
	}

	public static void validateInvInstrCreateData(PortalSession portalSession,
			InvoiceInstructionCreateProcessDTO req, CommonRequestDTO authObj)
			throws PortalException {
		log.info("In validateInvInstrCreateData, req : " + CommonUtil.createJsonStrFromObj(req)
				+ " authObj "+CommonUtil.createJsonStrFromObj(authObj));
		
		JSONObject json = InvoiceUtil.validateReqInstnDetails(portalSession, authObj, req.getSeller_instn_id(),
				req.getBuyer_instn_id(), null, null, null, false);
		if(!CommonUtil.isSet(req.getBuyer_instn_id())) {
			req.setBuyer_instn_id((String) json.get(InvoiceConstants.BUYER_INSTN_ID));
		}
		if(!CommonUtil.isSet(req.getSeller_instn_id())) {
			req.setSeller_instn_id((String) json.get(InvoiceConstants.SELLER_INSTN_ID));
		}
		
		String instrDateStr = req.getInstr_date();
		CommonUtil.validateMandatoryInput(instrDateStr, TypeConstants.DATESIZE_WITHOUT_TIMESTAMP,
				PortalException.INVALID_INSTR_DATE);
		CommonUtil.validateDateFormat(instrDateStr, Constants.DATE_REQ_FORMAT, PortalException.INVALID_INSTR_DATE);
		log.debug("validateInvInstrCreateData, instrDateStr validation done");

		ArrayList<InvoiceInstructionVO> reqInstrDataList = req.getInstr_data();
		if (reqInstrDataList.size() == 0) {
			throw new PortalException(PortalException.INVALID_INV_PYMT_INSTR_DATA);
		}
		for (int instrDataIdx = 0; instrDataIdx < reqInstrDataList.size(); instrDataIdx++) {
			InvoiceInstructionVO reqInstrData = reqInstrDataList.get(instrDataIdx);

			String invoiceId = reqInstrData.getInvoice_id();
			CommonUtil.validateMandatoryInput(invoiceId, TypeConstants.INVOICE_ID_LEN,
					PortalException.INVOICE_ID_INVALID);
			if (CommonUtil.containsProhibitedCharacters(invoiceId)) {
				throw new PortalException(PortalException.INVOICE_ID_INVALID);
			}
			String buyerPartyId = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, 
					req.getBuyer_instn_id()).getParty_id();
			String sellerPartyId = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, 
					req.getSeller_instn_id()).getParty_id();
			InvoiceTableData invoiceTblData = InvoiceTableUtil.fetchInvoiceAndInstrAmt(portalSession,
					invoiceId, buyerPartyId, sellerPartyId, Constants.DATE_REQ_FORMAT); 

			BigDecimal instrAmt = reqInstrData.getInstr_amt();
			if (instrAmt.compareTo(CommonUtil.initAmount()) <= 0) {
				throw new PortalException(PortalException.INVOICE_INST_AMT_MANDATORY);
			}
			//instruction amount cannot be more than pending_amount-already scheduled instruction amount
			if (instrAmt.compareTo(invoiceTblData.getPending_amt().subtract(invoiceTblData.getTot_instr_amt())) > 0) {
				throw new PortalException(PortalException.INVOICE_INSTR_AMT_CANNOT_BE_MORE_THAN_INV_AMT);
			}

			log.debug("validateInvInstrCreateData, invoice validation done for invoiceId : " + invoiceId);
		}
	}
	
	public static InvoiceInstructionHeaderTable fetchInstrHdrByInstrId(PortalSession portalSession, String instrId, boolean lockReqd) throws PortalException {
		log.info("In fetchInstrHdrByInstrId, instrId : " + instrId);

		Query query = portalSession.getCoreSession()
				.createQuery(" from InvoiceInstructionHeaderTable h "
						+ "where instr_id = :instr_id")
				.setParameter("instr_id", instrId);
		if (lockReqd) {
			query.setLockMode("h", LockMode.UPGRADE_NOWAIT);
		}
		@SuppressWarnings("unchecked")
		InvoiceInstructionHeaderTable resultList = (InvoiceInstructionHeaderTable) query.uniqueResult();
		if (resultList == null) {
			return null;
		} else {
			return resultList;
		}
	}
	
	public static InvoiceInstructionHeaderTable fetchInstrHdrByInstrId(PortalSession portalSession, String sellerInstnId, 
			String buyerInstnId, String instrId, boolean lockReqd) throws PortalException {
		log.info("In fetchInstrHdrByInstrId, sellerInstnId : " + sellerInstnId + ", buyerInstnId : " + buyerInstnId
				+ ", instrId : " + instrId);

		PartyMaster sellerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, sellerInstnId);
		PartyMaster buyerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, buyerInstnId);

		Query query = portalSession.getCoreSession()
				.createQuery(" from InvoiceInstructionHeaderTable h "
						+ "where instr_id = :instr_id and seller_party_id = :seller_party_id and buyer_party_id = :buyer_party_id")
				.setParameter("instr_id", instrId)
				.setParameter("seller_party_id", sellerPartyMaster.getParty_id())
				.setParameter("buyer_party_id", buyerPartyMaster.getParty_id());
		if (lockReqd) {
			query.setLockMode("h", LockMode.UPGRADE_NOWAIT);
		}
		@SuppressWarnings("unchecked")
		InvoiceInstructionHeaderTable resultList = (InvoiceInstructionHeaderTable) query.uniqueResult();
		if (resultList == null) {
			return null;
		} else {
			return resultList;
		}
	}

	public static ArrayList<InvoiceInstructionTable> fetchInstrByInstrId(PortalSession portalSession, String instrId)
			throws PortalException {
		log.info("In fetchInstrByInstrId, instrId : " + instrId);
		Query query = portalSession.getCoreSession()
				.createQuery(" from InvoiceInstructionTable where instr_id = :instr_id")
				.setParameter("instr_id", instrId);
		@SuppressWarnings("unchecked")
		ArrayList<InvoiceInstructionTable> resultList = (ArrayList<InvoiceInstructionTable>) query.list();
		if (resultList == null) {
			return null;
		} else {
			return resultList;
		}
	}

	public static ArrayList<InvoiceInstructionTable> fetchInstrByInvReference(PortalSession portalSession,
			String inv_reference) throws PortalException {
		log.info("In fetchInstrByInstrId, inv_reference : " + inv_reference);
		Query query = portalSession.getCoreSession()
				.createQuery(" from InvoiceInstructionTable where inv_reference = :inv_reference")
				.setParameter("inv_reference", inv_reference);
		@SuppressWarnings("unchecked")
		ArrayList<InvoiceInstructionTable> resultList = (ArrayList<InvoiceInstructionTable>) query.list();
		if (resultList == null) {
			return null;
		} else {
			return resultList;
		}
	}

	public static void deleteInstruction(PortalSession portalSession, InvoiceInstructionDeleteProcessDTO req)
			throws PortalException {
		log.info("In deleteInstruction, req : " + CommonUtil.createJsonStrFromObj(req));

		String instrId = req.getInstr_id();
		InvoiceInstructionHeaderTable instrHdrTbl = InvoiceInstructionUtil.fetchInstrHdrByInstrId(portalSession,
				req.getSeller_instn_id(), req.getBuyer_instn_id(), instrId, true);
		ArrayList<InvoiceInstructionTable> instrTblArr = fetchInstrByInstrId(portalSession, instrId);

		Session session = portalSession.getCoreSession();

		for (InvoiceInstructionTable instrTblData : instrTblArr) {
			log.info("deleteInstruction, Deleting instruction : " + instrTblData.getInstr_id() + ", srl num : "
					+ instrTblData.getInstr_srl_num());
			session.delete(instrTblData);
		}

		log.info("deleteInstruction, Deleting instruction Header : " + instrId);
		session.delete(instrHdrTbl);
	}
	public static void cancelInstruction(PortalSession portalSession, CommonRequestDTO req, 
			String sellerInstnId, String buyerInstnId, String instrId, boolean sendNotification) throws PortalException {
		log.info("In cancelInstruction, sellerInstnId : " + sellerInstnId + ", buyerInstnId : " + buyerInstnId + 
				", instrId : " + instrId + ", sendNotification : " + sendNotification);

		InvoiceInstructionHeaderTable instrHdrTbl = InvoiceInstructionUtil.fetchInstrHdrByInstrId(portalSession,
				sellerInstnId, buyerInstnId, instrId, true);
		ArrayList<InvoiceInstructionTable> instrTblArr = fetchInstrByInstrId(portalSession, instrId);

		String currUser = CommonUtil.getCurrentUser(req);
		for (InvoiceInstructionTable instrTblData : instrTblArr) {
			log.info("cancelInstruction, Cancelling instruction : " + instrTblData.getInstr_id() + ", srl num : "
					+ instrTblData.getInstr_srl_num());
			
			instrTblData.setStatus_flg(InvoiceConstants.INV_INSTR_STATUS_CANCELLED_CODE);
			instrTblData.setLast_edited_by(currUser);
			instrTblData.setLast_edited_at(new Date(System.currentTimeMillis()));
			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, instrTblData,
					Constants.MODIFY);
		}

		instrHdrTbl.setStatus_flg(InvoiceConstants.INV_INSTR_STATUS_CANCELLED_CODE);
		instrHdrTbl.setLast_edited_by(currUser);
		instrHdrTbl.setLast_edited_at(new Date(System.currentTimeMillis()));
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, instrHdrTbl,
				Constants.MODIFY);
		log.info("cancelInstruction, Cancelling instruction Header : " + instrId);
		
		if (sendNotification) {
			JSONObject jsonData = CommonUtil.createJsonObjFromObj(instrHdrTbl);
			InvoiceUtil.sendNotification(jsonData, InvoiceConstants.NOTIF_INV_INSTR_CANCELLED, 
					buyerInstnId, sellerInstnId, req.getInstn_id(), portalSession);
		}
	}
	public static void matchInstruction(PortalSession portalSession, InvoiceInstructionMatchProcessDTO req,
			CommonRequestDTO authObj, AATMAUtil aatmaUtil) throws PortalException {
		log.info("In matchInstruction, req : " + CommonUtil.createJsonStrFromObj(req)+" auth obj"
			+CommonUtil.createJsonStrFromObj(authObj));
		String instrId = req.getInstr_id();
		String sellerInstnId = req.getSeller_instn_id();
		String buyerInstnId = req.getBuyer_instn_id();

		InvoiceInstructionHeaderTable invInstrHdr = fetchInstrHdrByInstrId(portalSession, sellerInstnId, buyerInstnId,
				instrId, true);
		ArrayList<InvoiceInstructionTable> instrTblArr = fetchInstrByInstrId(portalSession, instrId);

		// Before debiting the wallet, re-check the invoice status and amount.
		for (InvoiceInstructionTable instrTblData : instrTblArr) {
			InvoiceTable invoice = InvoiceTableUtil.fetchInvoiceByInvReference(portalSession,
					instrTblData.getInv_reference());
			if (InvoiceTableUtil.isInvoiceValidForMatch(invoice.getStatus_flg()) == false) {
				throw new PortalException(PortalException.INVOICE_INSTR_CANNOT_BE_MATCHED_INVALID_INV_STATUS);
			}

			BigDecimal instrAmt = BigDecimal.valueOf(instrTblData.getInstr_amt());
			if (instrAmt.compareTo(invoice.getPending_amt()) > 0) {
				throw new PortalException(PortalException.INVOICE_INSTR_AMT_CANNOT_BE_MORE_THAN_INV_AMT);
			}
		}

		// Debit the wallet
		BigDecimal debitAmt = BigDecimal.valueOf(invInstrHdr.getTotal_instr_amt());
		String remarks = Constants.INV_INSTR_DEBIT_REQUEST_MESSAGE;
		String requestId = instrId;
		String acctsPayableId = req.getSeller_instn_id();
		String hold_id  = req.getHold_id();
		ProcessAcctTxnVo procAcct = InvoiceUtil.debitWallet(portalSession, debitAmt, remarks, buyerInstnId,
				requestId, acctsPayableId, hold_id,aatmaUtil);
		if (procAcct.getResponse_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS) == true) {
			// Update each instruction and its corresponding invoice
			String tranDateStr = procAcct.getTran_date();
			String tranId = procAcct.getTran_id();
			Integer partTranIdStr = Integer.parseInt(String.valueOf(procAcct.getPart_tran_id()));
	
			log.debug("matchInstruction, going to update InvoiceInstructionTable data");
			for (InvoiceInstructionTable instrTblData : instrTblArr) {
				BigDecimal instrAmt = BigDecimal.valueOf(instrTblData.getInstr_amt());
				InvoiceTable invoice = InvoiceTableUtil.fetchInvoiceByInvReference(portalSession,
						instrTblData.getInv_reference());
	
				java.util.Date tranDate = CommonUtil.validateDateFormat(tranDateStr, Constants.DATE_TIME_FORMAT,
						PortalException.INVALID_TRAN_DATE);
				instrTblData.setTran_date(new Date(tranDate.getTime()));
				instrTblData.setTran_id(tranId);
				instrTblData.setPart_tran_id(partTranIdStr);
	
				instrTblData.setEvent_id(EVENT_ID_MATCH);
				instrTblData.setStatus_flg(InvoiceConstants.INV_INSTR_STATUS_EXECUTED_CODE);
				instrTblData.setInstr_execution_date(
						new java.sql.Date(CommonUtil.setDateStart(DBUtil.getDBDate(portalSession)).getTime()));
				instrTblData.setLast_edited_by(CommonUtil.getCurrentUser(authObj));
				instrTblData.setLast_edited_at(new Date(System.currentTimeMillis()));
	
				// Update the pending and paid amount value at the invoice level as well.
				// If the pendingAmt is 0, then the invoice can be marked as completed.
				// If the pendingAmt is not 0 but the instruction is marked as final one, then the invoice should be marked as force closed.
				BigDecimal pendingAmt = invoice.getPending_amt();
				pendingAmt = pendingAmt.subtract(instrAmt);
				log.debug("matchInstruction, pendingAmt : " + pendingAmt);
				
				BigDecimal paidAmt = invoice.getPaid_amt();
				paidAmt = paidAmt.add(instrAmt);
				log.debug("matchInstruction, paidAmt : " + paidAmt);
				
				String inv_status = String.valueOf(invoice.getStatus_flg());
				if(pendingAmt.compareTo(BigDecimal.ZERO) == 0) {
					inv_status = InvoiceListImpl.COMPLETED_STATUSES;
				} else {
					inv_status = InvoiceListImpl.PARTIALLY_PAID_STATUSES;
				}
				
				invoice.setPending_amt(pendingAmt);
				invoice.setPaid_amt(paidAmt);
				invoice.setStatus_flg(inv_status);
				invoice.setLast_status_update_date(new Date(System.currentTimeMillis()));
				invoice.setLast_edited_by(CommonUtil.getCurrentUser(authObj));
				invoice.setLast_edited_at(new Date(System.currentTimeMillis()));
				if (invoice.getAck_flag() == null || invoice.getAck_flag().equals(Constants.N)) {
					invoice.setAck_flag(Constants.Y);
					invoice.setAck_date(new Date(System.currentTimeMillis()));
				}
	
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, invoice,
						Constants.MODIFY);
				JSONObject jsonData = CommonUtil.createJsonObjFromObj(
						InvoiceTableUtil.mapInvData(portalSession, invoice, Constants.DATE_RESP_FORMAT));
				jsonData.put("instr_amt", instrAmt);
				String eventId = "";
				if (InvoiceListImpl.COMPLETED_STATUSES.equals(inv_status)) {
					eventId = InvoiceConstants.NOTIF_INVOICE_COMPLETED;
				} else if (InvoiceListImpl.PARTIALLY_PAID_STATUSES.equals(inv_status)) {
					eventId = InvoiceConstants.NOTIF_INVOICE_PARTIAL_MATCH;
				}
				InvoiceUtil.sendNotification(jsonData, eventId, req.getBuyer_instn_id(), req.getSeller_instn_id(),
						authObj.getInstn_id(), portalSession);
	
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, instrTblData,
						Constants.MODIFY);
			}
	
			log.debug("matchInstruction, going to update InvoiceInstructionHeaderTable data");
			// Update the instruction header
			invInstrHdr.setEvent_id(EVENT_ID_MATCH);
			invInstrHdr.setInstr_execution_date(new Date(System.currentTimeMillis()));
			invInstrHdr.setStatus_flg(InvoiceConstants.INV_INSTR_STATUS_EXECUTED_CODE);
			invInstrHdr.setLast_edited_by(CommonUtil.getCurrentUser(req));
			invInstrHdr.setLast_edited_at(new Date(System.currentTimeMillis()));
			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, invInstrHdr,
						Constants.MODIFY);

			//Payment Instruction status should change to "Executed"
			log.debug("matchInstruction, going to update InvoicePaymentInstructionTable data to executed");
			InvoicePaymentInstructionUtil.markPymtInstrExecuted(portalSession, req, instrId, aatmaUtil);
		} else {			
			//mark the instruction as cancelled
			log.debug("debit failed "+CommonUtil.createJsonStrFromObj(req));
			InvoicePaymentInstructionUtil.releaseHoldBalanceIfExists(hold_id, authObj, portalSession, aatmaUtil, 
					req.getBuyer_instn_id(), req.getSeller_instn_id(), instrId, CommonUtil.createJsonObjFromObj(req)
					,null);
			log.debug("matchInstruction, going to cancel invoice instruction id : " + instrId);
			InvoiceInstructionUtil.cancelInstruction(portalSession, req, req.getSeller_instn_id(), req.getBuyer_instn_id(), instrId, false);
			log.debug("matchInstruction, after cancelling invoice instruction id : " + instrId);
		}	
	}

	public static void validateInvInstrListData(PortalSession portalSession, InvoiceInstructionListDTO req)
			throws PortalException {
		log.info("In validateInvInstrListData, req : " + CommonUtil.createJsonStrFromObj(req));
		String sellerInstnId = req.getSeller_instn_id();
		String buyerInstnId = req.getBuyer_instn_id();
		String invReference = req.getInv_reference();
		String invId = req.getInv_id();

		java.util.Date fromDate = null;
		java.util.Date endDate = null;
		if (CommonUtil.isSet(req.getFrom_date())) {
			fromDate = CommonUtil.validateDateFormat(req.getFrom_date(), Constants.DATE_TIME_FORMAT,
					PortalException.FROM_DATE_INVALID);
		}

		if (CommonUtil.isSet(req.getEnd_date())) {
			endDate = CommonUtil.validateDateFormat(req.getEnd_date(), Constants.DATE_TIME_FORMAT,
					PortalException.INVALID_END_DATE);
		}

		if (null != fromDate && null != endDate && endDate.compareTo(fromDate) < 0) {
			throw new PortalException(PortalException.FROM_DATE_GREATER_THAN_TO_DATE);
		}

		CommonUtil.validateNonMandatoryInput(req.getInstr_id(), TypeConstants.INV_INSTR_ID_MAX_LENGTH,
				PortalException.INVALID_INSTR_ID);
		CommonUtil.validateNonMandatoryInput(invReference, TypeConstants.INVOICE_ID_LEN,
				PortalException.INVALID_INVOICE_REFERENCE);
		CommonUtil.validateNonMandatoryInput(invId, TypeConstants.INVOICE_ID_LEN, 
				PortalException.INVALID_INVOICE);
		CommonUtil.validateNonMandatoryInput(req.getEvent_id(), TypeConstants.EVENT_ID_LENGTH,
				PortalException.EVENT_ID_INVALID);

		if (CommonUtil.isSet(req.getInstr_id())) {
			InvoiceInstructionHeaderTable instrHdrTbl = InvoiceInstructionUtil.fetchInstrHdrByInstrId(portalSession,
					sellerInstnId, buyerInstnId, req.getInstr_id(), false);
			if (null == instrHdrTbl) {
				throw new PortalException(PortalException.INVALID_INSTR_ID);
			}
		}

		if (CommonUtil.isSet(req.getInstr_status())) {
			if (isValidInstrStatus(req.getInstr_status()) == false) {
				throw new PortalException(PortalException.INVALID_INVOICE_INSTR_STATUS);
			}
		} else {
			req.setInstr_status(InvoiceConstants.INV_INSTR_STATUS_ALL_DESC);
		}

		if (CommonUtil.isSet(req.getEvent_id())) {
			if (isValidEventId(req.getEvent_id()) == false) {
				throw new PortalException(PortalException.EVENT_ID_INVALID);
			}
		}

		if (CommonUtil.isSet(invReference)) {
			InvoiceTableUtil.fetchInvoiceByInvReference(portalSession, invReference);
			ArrayList<InvoiceInstructionTable> instrTblArr = InvoiceInstructionUtil
					.fetchInstrByInvReference(portalSession, invReference);
			if (null == instrTblArr) {
				throw new PortalException(PortalException.INVALID_INVOICE_REFERENCE);
			}
		}

		if (CommonUtil.isSet(invId)) {
			InvoiceTableUtil.fetchInvoiceByInvIdAndPartyIds(portalSession, invId, sellerInstnId, buyerInstnId);
		}
	}

	public static ArrayList<InvoiceInstructionListVO> fetchInvInstrList(PortalSession portalSession,
			InvoiceInstructionListDTO req, Integer start_index, Integer max_records, String dateFormat) throws PortalException {
		log.info("In fetchInvInstrList, req : " + CommonUtil.createJsonStrFromObj(req) + ", start_index : "
				+ start_index + ", max_records : " + max_records);
		
		StringBuffer sqlQuery = new StringBuffer();
		sqlQuery.append(" 1=1 ");

		String sellerInstnId = req.getSeller_instn_id();
		String buyerInstnId = req.getBuyer_instn_id();
		String from_date = req.getFrom_date();
		String end_date = req.getEnd_date();
		String instr_id = req.getInstr_id();
		String status_flg = req.getInstr_status();
		String inv_reference = req.getInv_reference();
		String invId = req.getInv_id();
		String event_id = req.getEvent_id();

		String seller_party_id = null;
		String buyer_party_id = null;
		String inv_ref_from_inv_tbl = null;
		String status_flg_code = null;

		if (CommonUtil.isSet(sellerInstnId)) {
			PartyMaster sellerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, sellerInstnId);
			seller_party_id = sellerPartyMaster.getParty_id();

			sqlQuery.append(" and inv_ini.seller_party_id = :seller_party_id ");
		}
		if (CommonUtil.isSet(buyerInstnId)) {
			PartyMaster buyerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, buyerInstnId);
			buyer_party_id = buyerPartyMaster.getParty_id();

			sqlQuery.append(" and inv_ini.buyer_party_id = :buyer_party_id ");
		}
		if (CommonUtil.isSet(status_flg)) {
			status_flg_code = (String) instrStatusMap.get(req.getInstr_status());
			if (CommonUtil.isSet(status_flg_code)) {
				sqlQuery.append(" and inv_ini.status_flg = :status_flg ");
			}
		}
		if (CommonUtil.isSet(event_id)) {
			sqlQuery.append(" and inv_ini.event_id = :event_id ");
		}
		if (CommonUtil.isSet(instr_id)) {
			sqlQuery.append(" and inv_ini.instr_id = :instr_id ");
		}
		if (CommonUtil.isSet(inv_reference)) {
			sqlQuery.append(" and inv_ini.inv_reference = :inv_reference ");
		}
		//TODO re check the code
		if (CommonUtil.isSet(invId)) {
			inv_ref_from_inv_tbl = InvoiceTableUtil
					.fetchInvoiceByInvIdAndPartyIds(portalSession, invId, sellerInstnId, buyerInstnId)
					.getInv_reference();
			sqlQuery.append(" and inv_ini.inv_reference = :inv_ref_from_inv_tbl ");
		}
		if (req.getInstr_status().equals(InvoiceConstants.INV_INSTR_STATUS_INITIATED_DESC)) {
			if (CommonUtil.isSet(from_date)) {
				sqlQuery.append(" and inv_ini.instr_date >= TO_DATE(:from_date,'YYYY-MM-DD hh24:mi:ss') ");
			}
			if (CommonUtil.isSet(end_date)) {
				sqlQuery.append(" and inv_ini.instr_date <= TO_DATE(:end_date,'YYYY-MM-DD hh24:mi:ss') ");
			}
		} else if (req.getInstr_status().equals(InvoiceConstants.INV_INSTR_STATUS_EXECUTED_DESC)) {
			if (CommonUtil.isSet(from_date)) {
				sqlQuery.append(" and inv_ini.instr_execution_date >= TO_DATE(:from_date,'YYYY-MM-DD hh24:mi:ss') ");
			}
			if (CommonUtil.isSet(end_date)) {
				sqlQuery.append(" and inv_ini.instr_execution_date <= TO_DATE(:end_date,'YYYY-MM-DD hh24:mi:ss') ");
			}
		}
		SQLQuery query;
		log.debug("fetchInvInstrList, sqlQuery : " + sqlQuery);
		if (!CommonUtil.isSet(instr_id)) {
			query = (SQLQuery) portalSession.getCoreSession()
					.createSQLQuery("select inv_ini.*,inv_inv.inv_id,inv_inv.inv_amt,inv_inv.inv_date "
							+ "from inv_ini INNER JOIN inv_inv on inv_inv.inv_reference = inv_ini.inv_reference "
							+ "INNER JOIN inv_ipi on inv_ini.instr_id = inv_ipi.inv_instr_id "
							+ "where " + sqlQuery + " order by instr_date desc")
					.addEntity("inv_ini", InvoiceInstructionTable.class).addScalar("inv_id", StandardBasicTypes.STRING)
					.addScalar("inv_amt", StandardBasicTypes.BIG_DECIMAL)
					.addScalar("inv_date", StandardBasicTypes.DATE);
		} else {
			query = (SQLQuery) portalSession.getCoreSession()
					.createSQLQuery("select inv_ini.*,inv_inv.inv_id,inv_inv.inv_amt,inv_inv.inv_date "
							+ "from inv_ini INNER JOIN inv_inv on inv_inv.inv_reference = inv_ini.inv_reference "
							+ "where " + sqlQuery + " order by instr_date desc")
					.addEntity("inv_ini", InvoiceInstructionTable.class).addScalar("inv_id", StandardBasicTypes.STRING)
					.addScalar("inv_amt", StandardBasicTypes.BIG_DECIMAL)
					.addScalar("inv_date", StandardBasicTypes.DATE);
		}
		
		if (CommonUtil.isSet(sellerInstnId)) {
			query.setParameter("seller_party_id", seller_party_id);
		}
		if (CommonUtil.isSet(buyerInstnId)) {
			query.setParameter("buyer_party_id", buyer_party_id);
		}
		if (CommonUtil.isSet(status_flg)) {
			if (CommonUtil.isSet(status_flg_code)) {
				query.setParameter("status_flg", status_flg_code);
			}
		}
		if (CommonUtil.isSet(event_id)) {
			query.setParameter("event_id", event_id);
		}
		if (CommonUtil.isSet(instr_id)) {
			query.setParameter("instr_id", instr_id);
		}
		if (CommonUtil.isSet(inv_reference)) {
			query.setParameter("inv_reference", inv_reference);
		}
		if (CommonUtil.isSet(invId)) {
			query.setParameter("inv_ref_from_inv_tbl", inv_ref_from_inv_tbl);
		}
		if (CommonUtil.isSet(from_date)) {
			query.setParameter("from_date", from_date);
		}
		if (CommonUtil.isSet(end_date)) {
			query.setParameter("end_date", end_date);
		}
		if (start_index != null) {
			query.setFirstResult(start_index);
		}
		if (max_records != null) {
			query.setMaxResults(max_records + 1);
		}
		ArrayList<InvoiceInstructionListVO> resList = new ArrayList<InvoiceInstructionListVO>();
		@SuppressWarnings("unchecked")
		List<Object[]> resultList = query.list();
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
			BigDecimal totalAmt = new BigDecimal(0.0);
			SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
			for (Object column[] : resultList) {
				InvoiceInstructionTable invInstrTable = (InvoiceInstructionTable) column[0];
				totalAmt = totalAmt.add(BigDecimal.valueOf(invInstrTable.getInstr_amt()));
				InvoiceInstructionListVO invInstrVO = mapTblToVO(portalSession, invInstrTable, dateFormat);
				invInstrVO.setInv_id((String) column[1]);
				invInstrVO.setInv_amt((BigDecimal) column[2]);
				invInstrVO.setInv_date(sdf.format((Date) column[3]));
				log.info("fetched data for instr list " + CommonUtil.createJsonStrFromObj(invInstrVO));
				resList.add(invInstrVO);
			}
			portalSession.storeObject(TOT_INSTR_AMT, totalAmt);
			return resList;
		}
	}

	public static InvoiceInstructionListVO mapTblToVO(PortalSession portalSession,
			InvoiceInstructionTable invInstrTbl, String dateFormat) {
		SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
		InvoiceInstructionListVO invInstrVO = new InvoiceInstructionListVO();
		invInstrVO.setInstr_id(invInstrTbl.getInstr_id());
		invInstrVO.setInstr_srl_num(invInstrTbl.getInstr_srl_num());
		invInstrVO.setInstr_date(sdf.format(invInstrTbl.getInstr_date()));
		invInstrVO.setInv_reference(invInstrTbl.getInv_reference());
		invInstrVO.setInstr_amt(BigDecimal.valueOf(invInstrTbl.getInstr_amt()));
		invInstrVO.setDr_cr_ind(invInstrTbl.getDr_cr_ind());
		invInstrVO.setStatus_flg(invInstrTbl.getStatus_flg());
		invInstrVO.setSeller_party_id(invInstrTbl.getSeller_party_id());
		invInstrVO.setBuyer_party_id(invInstrTbl.getBuyer_party_id());

		if (null != invInstrTbl.getTran_date()) {
			invInstrVO.setTran_date(sdf.format(invInstrTbl.getTran_date()));
		}

		if (CommonUtil.isSet(invInstrTbl.getTran_id())) {
			invInstrVO.setTran_id(invInstrTbl.getTran_id());
		}

		if (null != invInstrTbl.getPart_tran_id()) {
			invInstrVO.setPart_tran_id(invInstrTbl.getPart_tran_id());
		}

		if (CommonUtil.isSet(invInstrTbl.getPayout_reference())) {
			invInstrVO.setPayout_reference(invInstrTbl.getPayout_reference());
		}

		if (CommonUtil.isSet(invInstrTbl.getPymt_instr_ref())) {
			invInstrVO.setPymt_instr_ref(invInstrTbl.getPymt_instr_ref());
		}

		if (CommonUtil.isSet(invInstrTbl.getRemarks())) {
			invInstrVO.setRemarks(invInstrTbl.getRemarks());
		}

		if (null != invInstrTbl.getInstr_execution_date()) {
			invInstrVO.setInstr_execution_date(sdf.format(invInstrTbl.getInstr_execution_date()));
		}

		if (CommonUtil.isSet(invInstrTbl.getEvent_id())) {
			invInstrVO.setEvent_id(invInstrTbl.getEvent_id());
		}

		return invInstrVO;
	}
	
	public static ArrayList<InvoiceMatchRecordVO> fetchInvInstrForMatch(PortalSession portalSession, InvoiceMatchDTO req) throws PortalException {
		log.info("In fetchInvInstrForMatch, req : " + CommonUtil.createJsonStrFromObj(req));
		
		ArrayList<InvoiceMatchRecordVO> invoiceMatchRecArrList = new ArrayList<InvoiceMatchRecordVO>();
		
		StringBuffer sbSqlQuery = new StringBuffer();
		//sbSqlQuery.append(" 1=1 ");
		
		String from_date = req.getFrom_date();
		String end_date = req.getEnd_date();
		String sellerInstnId = req.getSeller_instn_id();
		String buyerInstnId = req.getBuyer_instn_id();
		String instr_id = req.getInstr_id();
		
		String status_flg_code = (String) instrStatusMap.get(InvoiceConstants.INV_INSTR_STATUS_INITIATED_DESC);
		
		String seller_party_id = "";
		String buyer_party_id = "";
		
		sbSqlQuery.append(" inv_inih.status_flg = :status_flg ");
		
		if(CommonUtil.isSet(from_date)) {
			sbSqlQuery.append(" and instr_date >= TO_DATE(:from_date,'YYYY-MM-DD') ");
		}
		
		if(CommonUtil.isSet(end_date)) {
			sbSqlQuery.append(" and instr_date <= TO_DATE(:end_date,'YYYY-MM-DD') ");
		}
		
		if (CommonUtil.isSet(sellerInstnId)) {
			PartyMaster sellerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, sellerInstnId);
			seller_party_id = sellerPartyMaster.getParty_id();
			
			sbSqlQuery.append(" and seller_party_id = :seller_party_id ");
		}
		
		if (CommonUtil.isSet(buyerInstnId)) {
			PartyMaster buyerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, buyerInstnId);
			buyer_party_id = buyerPartyMaster.getParty_id();
			
			sbSqlQuery.append(" and buyer_party_id = :buyer_party_id ");
		}
		
		if(CommonUtil.isSet(instr_id)) {
			sbSqlQuery.append(" and instr_id = :instr_id ");
		}
		
		log.debug("fetchInvInstrForMatch, sbSqlQuery : " + sbSqlQuery);
		/*SQLQuery query = (SQLQuery) portalSession.getCoreSession().createSQLQuery(
			"select inv_inih.instr_id,PM1.party_instn_id as seller_instn_id,PM2.party_instn_id as buyer_instr_id " +
			"from inv_inih, inv_prtym PM1, inv_prtym PM2 " + 
			"where " + 
			//"inv_inih.status_flg = 'I' and " + 
			"inv_inih.seller_party_id = PM1.party_id and " + 
			"inv_inih.buyer_party_id = PM2.party_id " +
			"and " + sbSqlQuery + " order by instr_date asc");*/
		
		/*The base SQL query to get the records is:
			select listagg(inv_inih.instr_id, ',') within group (order by inv_inih.instr_date asc) as instr_list,
			PM1.party_instn_id as seller_instn_id, PM2.party_instn_id as buyer_instr_id
			from inv_inih, inv_prtym PM1, inv_prtym PM2 
			where inv_inih.status_flg = 'I' and 
			inv_inih.seller_party_id = PM1.party_id and 
			inv_inih.buyer_party_id = PM2.party_id
			group by PM1.party_instn_id, PM2.party_instn_id
			order by PM1.party_instn_id,PM2.party_instn_id;
		*/
		SQLQuery query = (SQLQuery) portalSession.getCoreSession().createSQLQuery(
				"select listagg(inv_inih.instr_id, ',') within group (order by inv_inih.instr_date asc) as instr_list, " +
				"PM1.party_instn_id as seller_instn_id, PM2.party_instn_id as buyer_instr_id " +
				"from inv_inih, inv_prtym PM1, inv_prtym PM2 " + 
				"where " + 
				//"inv_inih.status_flg = 'I' and " + 
				"inv_inih.seller_party_id = PM1.party_id and " + 
				"inv_inih.buyer_party_id = PM2.party_id " +
				"and " + sbSqlQuery + 
				" group by PM1.party_instn_id, PM2.party_instn_id " + 
				"order by PM1.party_instn_id,PM2.party_instn_id");
		
		query.setParameter("status_flg", status_flg_code);
		
		if(CommonUtil.isSet(from_date)) {
			query.setParameter("from_date", from_date);
		}
		if(CommonUtil.isSet(end_date)) {
			query.setParameter("end_date", end_date);
		}
		if (CommonUtil.isSet(sellerInstnId)) {
			query.setParameter("seller_party_id", seller_party_id);
		}
		if (CommonUtil.isSet(buyerInstnId)) {
			query.setParameter("buyer_party_id", buyer_party_id);
		}
		if(CommonUtil.isSet(instr_id)) {
			query.setParameter("instr_id", instr_id);
		}
		
		log.info("fetchInvInstrForMatch, query : " + query.toString());
		
		@SuppressWarnings("unchecked")
		ArrayList<Object[]> resultList = (ArrayList<Object[]>) query.list();
		if (resultList == null || resultList.isEmpty()) {
			return null;
		} else {
			log.info("fetchInvInstrForMatch, resultList size : " + resultList.size());
			for (Object column[] : resultList) {
				//String respInstrId = (String) column[0];
				String respInstrIdList = (String) column[0];
				String respSellerInstnId = (String) column[1];
				String respBuyerInstnId = (String) column[2];
				
				InvoiceMatchRecordVO invMatchRec = new InvoiceMatchRecordVO();
				//invMatchRec.setInstr_id(respInstrId);
				ArrayList<String> instrIdArr = new ArrayList<String>(Arrays.asList(respInstrIdList.split("\\s*,\\s*")));
				invMatchRec.setInstr_id_arr(instrIdArr);
				invMatchRec.setSeller_instn_id(respSellerInstnId);
				invMatchRec.setBuyer_instn_id(respBuyerInstnId);
				invoiceMatchRecArrList.add(invMatchRec);
				
				log.info("fetchInvInstrForMatch, rec : " + CommonUtil.createJsonStrFromObj(invMatchRec));
			}
		}
		
		return invoiceMatchRecArrList;
	}
	
	public static void matchBatchInstruction(PortalSession portalSession, InvoiceMatchRecordVO invMatchRec, AATMAUtil aatmaUtil) 
			throws PortalException {
		log.info("In matchBatchInstruction, record : " + CommonUtil.createJsonStrFromObj(invMatchRec));
		
		ArrayList<String> instrIdArr = invMatchRec.getInstr_id_arr();
		log.info("matchBatchInstruction, instrIdArr : " + instrIdArr);
		for (String instrId : instrIdArr) {
			InvoiceInstructionMatchProcessDTO req = new InvoiceInstructionMatchProcessDTO();
			req.setSeller_instn_id(invMatchRec.getSeller_instn_id());
			req.setBuyer_instn_id(invMatchRec.getBuyer_instn_id());
			req.setInstr_id(instrId);
			log.info("matchBatchInstruction, req : " + CommonUtil.createJsonStrFromObj(req));
			matchInstruction(portalSession, req, req,aatmaUtil);
			log.info("matchBatchInstruction, after matchInstruction for req : " + CommonUtil.createJsonStrFromObj(req));
		}
	}

	
}
