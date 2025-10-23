package com.fonepaisa.portal.common.invoice;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.type.StandardBasicTypes;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.EntityAccessConstants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.db.core.INMT;
import com.fonepaisa.portal.db.core.InvoiceTable;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.batch.invoice.InvoiceAcknowledgeVO;
import com.fonepaisa.portal.dto.common.InvoiceTableData;
import com.fonepaisa.portal.dto.inquiry.invoice.PartyInvDetail;
import com.fonepaisa.portal.dto.process.invoice.InvoiceVO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.inquiry.invoice.InvoiceListImpl;

public class InvoiceTableUtil {
	private static Logger log = Logger.getLogger(InvoiceTableUtil.class.getName());
	public static InvoiceTable populateChargeData(PortalSession portalSession, InvoiceTable invTable) {
		invTable.setChrg_amt(new BigDecimal(0.0));
		invTable.setChrg_date(new java.sql.Date(CommonUtil.setDateStart(DBUtil.getDBDate(portalSession)).getTime()));
		return invTable;
	}

	public static String getInvStatusFlag(PortalSession portalSession, String instn_id) {
		if(checkIfTheInstnIsNonApprovedState(portalSession, instn_id)){
			return InvoiceConstants.APPROVAL_PENDING_INVOICE;
		}else {
			return InvoiceConstants.APPROVED_INVOICE;
		}
	}
	
	public static Boolean checkIfTheInstnIsNonApprovedState(PortalSession portalSession, String instn_id) {
		INMT inmt = MerchantUtil.fetchInstitution(portalSession, instn_id);
		if(inmt.getInstn_class().equals(InvoiceConstants.BUYERS_SELLER_INSTN_CLASS)) {
			log.debug("Non approved instn ");
			return true;
		}else {
			log.debug("approved instn ");
			return false;
		}
	}

	public static String genInvReferenceId(PortalSession portalSession) {
		String seq = DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, InvoiceConstants.BILL_ID_SEQ).toString();
		return StringUtils.reverse(CommonUtil.strLeftPad(seq, InvoiceConstants.APPEND_STR_FOR_BILL_ID, TypeConstants.INVOICE_ID_LEN));
	}

	
	public static InvoiceTableData fetchInvoiceAndInstrAmt(PortalSession portalSession, String invoice_id,
			String buyer_party_id, String seller_party_id, String dateFormat) throws PortalException {
		log.debug("fetching invoice details");
		Query query = (SQLQuery) portalSession.getCoreSession().createSQLQuery("select inv.*, inv_a.sum_instr_amt as tot_instr_amt "
				+ "from ( "
				+ "select inv.inv_reference, "
				+ "inv.buyer_party_id, "
				+ "SUM(case when inv_ipi.inv_instr_id is not null then inv_ini.instr_amt else 0 end) as sum_instr_amt "
				+ "from inv_inv inv "
				+ "LEFT OUTER JOIN inv_ini "
				+ "on inv_ini.inv_reference = inv.inv_reference "
				+ "  and inv_ini.status_flg = :inv_ini.status_flg "
				+ "LEFT OUTER JOIN inv_ipi "
				+ "on inv_ini.instr_id = inv_ipi.inv_instr_id "
				+ "GROUP BY inv.inv_reference, "
				+ "inv.buyer_party_id) inv_a "
				+ "INNER JOIN inv_inv inv "
				+ "on inv.inv_reference = inv_a.inv_reference "
				+ "  and inv.buyer_party_id = inv_a.buyer_party_id "
				+ "where inv.inv_id = :inv_id "
				+ "  and inv.seller_party_id = :seller_party_id "
				+ "  and inv.buyer_party_id = :buyer_party_id ")
				.addEntity("inv_inv", InvoiceTable.class)
				.addScalar("tot_instr_amt", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("inv_ini.status_flg", InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE)
				.setParameter("inv_id", invoice_id)
				.setParameter("buyer_party_id", buyer_party_id)
				.setParameter("seller_party_id", seller_party_id);

		log.debug("fetched invoice details " + query.toString());
		@SuppressWarnings("unchecked")
		Object[] column = (Object[]) query.uniqueResult();
		if (column == null || column.length == 0) {
			throw new PortalException(PortalException.INVALID_INVOICE_DETAILS);
		} 
		InvoiceTable invTable = (InvoiceTable) column[0];
		InvoiceTableData invTableData = mapInvData(portalSession, invTable, dateFormat);
		invTableData.setTot_instr_amt((BigDecimal) column[1]);
		log.info("fetched data for invoice list" + CommonUtil.createJsonStrFromObj(invTableData));
		return invTableData;
	}
	 

	public static InvoiceTable fetchInvoice(PortalSession portalSession,String invoice_id, String sellerInstnId) throws PortalException {
		PartyMaster sellerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, sellerInstnId);
		Query query = portalSession.getCoreSession().createQuery(" from InvoiceTable where inv_id = :inv_id and seller_party_id = :seller_party_id ")
				.setParameter("inv_id", invoice_id)
				.setParameter("seller_party_id", sellerPartyMaster.getParty_id());
		@SuppressWarnings("unchecked")
		List<InvoiceTable> resultList = query.list();
		if(resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.INVOICE_ID_INVALID);
		} else {
			return resultList.get(0);
		}
	}
	
	public static InvoiceTable fetchInvoiceByInvIdAndPartyIds(PortalSession portalSession,
			String invoice_id, String sellerInstnId, String buyerInstnId) throws PortalException {
		
		PartyMaster sellerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, sellerInstnId);
		PartyMaster buyerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, buyerInstnId);
		
		Query query = portalSession.getCoreSession().createQuery(" from InvoiceTable where inv_id = :inv_id  and seller_party_id = :seller_party_id and buyer_party_id = :buyer_party_id")
				.setParameter("inv_id", invoice_id)
				.setParameter("seller_party_id", sellerPartyMaster.getParty_id())
				.setParameter("buyer_party_id", buyerPartyMaster.getParty_id());
		@SuppressWarnings("unchecked")
		List<InvoiceTable> resultList = query.list();
		if(resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.INVOICE_ID_INVALID);
		} else {
			return resultList.get(0);
		}
	}
	
	public static InvoiceTable fetchInvoiceByInvReference(PortalSession portalSession,String inv_reference) throws PortalException {
		Query query = portalSession.getCoreSession().createQuery(" from InvoiceTable where inv_reference = :inv_reference")
				.setParameter("inv_reference", inv_reference);
		@SuppressWarnings("unchecked")
		List<InvoiceTable> resultList = query.list();
		if(resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.INVALID_INVOICE_REFERENCE);
		} else {
			return resultList.get(0);
		}
	}

	public static ArrayList<InvoiceTableData> fetchInvoices(PortalSession portalSession, String buyer_instn_id,
			String seller_instn_id, String agent_id, String status_list, String inv_from_date, String inv_end_date,
			String inv_id, String inv_ref, Character ack_flag, Integer start_index, Integer max_records,
			String dateFormat) throws PortalException {
		// TODO should accept list of buyer and seller party ids and also implement
		// access check
		String buyer_party_id = "";
		String seller_party_id = "";
		String from_entity_id = "";
		if (CommonUtil.isSet(buyer_instn_id)) {
			buyer_party_id = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, buyer_instn_id).getParty_id();
		}
		if (CommonUtil.isSet(seller_instn_id)) {
			seller_party_id = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, seller_instn_id)
					.getParty_id();
		}
		if (CommonUtil.isSet(agent_id)) {
			from_entity_id = UserUtil.getUserDetailsOnFMTID(portalSession, seller_instn_id, agent_id).getUser_Id();
		}
		List<String> mappedBuyerList = new ArrayList<String>();
		SQLQuery eatQuery;
		if (CommonUtil.isSet(seller_instn_id) && !CommonUtil.isSet(buyer_instn_id) && CommonUtil.isSet(agent_id)) {
			eatQuery = (SQLQuery) portalSession.getCoreSession()
					.createSQLQuery("select to_entity_id from EAT where from_entity_id =:from_entity_id "
							+ "and from_instn_id =:seller_instn_id")
					.setParameter("from_entity_id", from_entity_id).setParameter("seller_instn_id", seller_instn_id);
			mappedBuyerList = eatQuery.list();
		}

		String sqlQuery = " 1=1 ";
		if (CommonUtil.isSet(buyer_party_id)) {
			sqlQuery += " and inv.buyer_party_id = :buyer_party_id ";
		} else if (CommonUtil.isSet(agent_id) && CommonUtil.isSet(seller_instn_id)) {
			if (!mappedBuyerList.toString().contains(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
				log.info("agent id is not mapped to all");
				sqlQuery += " and inv.buyer_party_id in (select to_entity_id from EAT where from_entity_id =:from_entity_id and from_instn_id =:seller_instn_id) ";
			}
		}
		if (CommonUtil.isSet(seller_party_id)) {
			sqlQuery += " and inv.seller_party_id = :seller_party_id ";
		}
		if (CommonUtil.isSet(status_list)) {
			sqlQuery += " and inv.status_flg in (:status_flg) ";
		}
		if (CommonUtil.isSet(inv_id)) {
			sqlQuery += " and inv.inv_id = :inv_id ";
		}
		if (CommonUtil.isSet(inv_ref)) {
			sqlQuery += " and inv.inv_reference = :inv_reference ";
		}
		if (ack_flag != null) {
			sqlQuery += " and inv.ack_flag = :ack_flag ";
		}
		if (CommonUtil.isSet(inv_from_date)) {
			sqlQuery += " and inv.inv_date >= TO_DATE(:inv_from_date,'YYYY-MM-DD hh24:mi:ss') ";
		}
		if (CommonUtil.isSet(inv_end_date)) {
			sqlQuery += " and inv.inv_date <= TO_DATE(:inv_end_date,'YYYY-MM-DD hh24:mi:ss') ";
		}
		SQLQuery query;
		if (status_list.equals(InvoiceListImpl.UNPAID_STATUSES)) {
			query = (SQLQuery) portalSession.getCoreSession()
					.createSQLQuery("select inv.*, pym.name as buyer_name, pym.party_instn_id as buyer_instn_id, "
							+ "inv_a.sum_instr_amt as tot_instr_amt " 
							+ "from ( "
							+ "select inv.inv_reference, inv.buyer_party_id, "
							+ "SUM(case when inv_ipi.inv_instr_id is not null then inv_ini.instr_amt else 0 end) as sum_instr_amt "
							+ "from inv_inv inv " 
							+ "LEFT OUTER JOIN inv_ini "
							+ "ON inv_ini.inv_reference = inv.inv_reference "
							+ "  and inv_ini.status_flg = :inv_ini.status_flg " 
							+ "LEFT OUTER JOIN inv_ipi "
							+ "ON inv_ini.instr_id = inv_ipi.inv_instr_id " 
							+ "GROUP BY inv.inv_reference, "
							+ "inv.buyer_party_id) inv_a " 
							+ "INNER JOIN inv_inv inv "
							+ "ON inv.inv_reference = inv_a.inv_reference "
							+ "  and inv.buyer_party_id = inv_a.buyer_party_id " 
							+ "INNER JOIN inv_prtym pym "
							+ "ON inv.buyer_party_id = pym.party_id " 
							+ "where " + sqlQuery
							+ " order by inv.inv_date desc")
					.addEntity("inv_inv", InvoiceTable.class).addScalar("buyer_name", StandardBasicTypes.STRING)
					.addScalar("buyer_instn_id", StandardBasicTypes.STRING)
					.addScalar("tot_instr_amt", StandardBasicTypes.BIG_DECIMAL)
					.setParameter("inv_ini.status_flg", InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE);
		} else {
			query = (SQLQuery) portalSession.getCoreSession()
					.createSQLQuery("select inv.*,pym.name AS buyer_name, pym.party_instn_id AS buyer_instn_id"
							+ " from inv_inv inv INNER JOIN inv_prtym pym ON inv.buyer_party_id = pym.party_id "
							+ "where " + sqlQuery + " order by inv_date desc")
					.addEntity("inv_inv", InvoiceTable.class).addScalar("buyer_name", StandardBasicTypes.STRING)
					.addScalar("buyer_instn_id", StandardBasicTypes.STRING);
		}

		if (CommonUtil.isSet(buyer_party_id)) {
			query.setParameter("buyer_party_id", buyer_party_id);
		} else if (CommonUtil.isSet(agent_id) && CommonUtil.isSet(seller_instn_id)) {
			if (!mappedBuyerList.toString().contains(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
				query.setParameter("from_entity_id", from_entity_id);
				query.setParameter("seller_instn_id", seller_instn_id);
			}
		}
		if (CommonUtil.isSet(seller_party_id)) {
			query.setParameter("seller_party_id", seller_party_id);
		}
		if (CommonUtil.isSet(status_list)) {
			String[] statusStrArr = status_list.split(Pattern.quote(","));
			/*
			 * Character[] statusArr = {}; for(int i=0;i<statusStrArr.length;i++) {
			 * statusArr[i] = statusStrArr[i].charAt(0); }
			 */
			query.setParameterList("status_flg", statusStrArr);
		}
		if (CommonUtil.isSet(inv_id)) {
			query.setParameter("inv_id", inv_id);
		}
		if (CommonUtil.isSet(inv_ref)) {
			query.setParameter("inv_reference", inv_ref);
		}
		if (ack_flag != null) {
			query.setParameter("ack_flag", ack_flag);
		}
		if (CommonUtil.isSet(inv_from_date)) {
			query.setParameter("inv_from_date", inv_from_date);
		}
		if (CommonUtil.isSet(inv_end_date)) {
			query.setParameter("inv_end_date", inv_end_date);
		}
		if (start_index != null) {
			query.setFirstResult(start_index);
		}
		if (max_records != null) {
			query.setMaxResults(max_records + 1);
		}
		ArrayList<InvoiceTableData> invTableDataArr = new ArrayList<InvoiceTableData>();
		log.debug("fetched invoice details " + query.toString());
		List<?> resultList = query.list();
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
			if (status_list.equals(InvoiceListImpl.UNPAID_STATUSES)) {
				@SuppressWarnings("unchecked")
				List<Object[]> unpaidResultList = (List<Object[]>) resultList;
				for (Object column[] : unpaidResultList) {
					InvoiceTable invTable = (InvoiceTable) column[0];
					InvoiceTableData invTableData = mapInvData(portalSession, invTable, dateFormat);
					invTableData.setBuyer_name((String) column[1]);
					invTableData.setBuyer_instn_id((String) column[2]);
					invTableData.setTot_instr_amt((BigDecimal) column[3]);
					log.debug("fetched data for invoice list" + CommonUtil.createJsonStrFromObj(invTableData));
					invTableDataArr.add(invTableData);
				}
				return invTableDataArr;
			} else {
				@SuppressWarnings("unchecked")
				List<Object[]> paidResultList = (List<Object[]>) resultList;
				for (Object column[] : paidResultList) {
					InvoiceTable invTable = (InvoiceTable) column[0];
					InvoiceTableData invTableData = mapInvData(portalSession, invTable, dateFormat);
					invTableData.setBuyer_name((String) column[1]);
					invTableData.setBuyer_instn_id((String) column[2]);
					log.debug("fetched data for invoice list" + CommonUtil.createJsonStrFromObj(invTableData));
					invTableDataArr.add(invTableData);
				}
				return invTableDataArr;
			}
		}
	}
	public static InvoiceVO validateInvCreateData(InvoiceVO invData, CommonRequestDTO req,PortalSession portalSession) throws PortalException {
		log.debug("validating data"+CommonUtil.createJsonStrFromObj(invData));
		try {
			JSONObject json =  InvoiceUtil.validateReqInstnDetails(portalSession, req, 
					invData.getSeller_instn_id(), invData.getBuyer_instn_id(), invData.getSeller_code(), 
					invData.getBuyer_code(), null, false);
			if(!CommonUtil.isSet(invData.getSeller_instn_id())) {
				invData.setSeller_instn_id((String) json.get(InvoiceConstants.SELLER_INSTN_ID));
			}
			if(!CommonUtil.isSet(invData.getBuyer_instn_id())) {
				invData.setBuyer_instn_id((String) json.get(InvoiceConstants.BUYER_INSTN_ID));
			}
		}catch(PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw e;
		}
		if(CommonUtil.isSet(invData.getInv_id())) {
			CommonUtil.validateMandatoryInput(invData.getInv_id(), TypeConstants.INVOICE_ID_LEN, PortalException.INVOICE_ID_INVALID);
			try {
				fetchInvoice(portalSession, invData.getInv_id(), invData.getSeller_instn_id());
				throw new PortalException(PortalException.DUPLICATE_INVOICE_ID);
			}catch(PortalException e) {
				if(e.getMessage().equals(PortalException.INVOICE_ID_INVALID)) {
					log.debug("No invoice with this id so valid");
				}else {
					throw e;
				}
			}
		}

		commonValidateInvData(invData, req, portalSession);
		
		return invData;
	}

	

	public static void validateInvModifyData(InvoiceVO invData, CommonRequestDTO req,
			PortalSession portalSession) throws PortalException {
		if (!CommonUtil.isSet(invData.getInv_id())) {
			throw new PortalException(PortalException.INVOICE_ID_MANDATORY);
		}
		try {
			JSONObject json = InvoiceUtil.validateReqInstnDetails(portalSession, req, invData.getSeller_instn_id(),
					invData.getBuyer_instn_id(), invData.getSeller_code(), invData.getBuyer_code(), null, false);
			if (!CommonUtil.isSet(invData.getSeller_instn_id())) {
				invData.setSeller_instn_id((String) json.get(InvoiceConstants.SELLER_INSTN_ID));
			}
			if (!CommonUtil.isSet(invData.getBuyer_instn_id())) {
				invData.setBuyer_instn_id((String) json.get(InvoiceConstants.BUYER_INSTN_ID));
			}
		} catch (PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw e;
		}

		InvoiceTable invTblData = fetchInvoiceByInvIdAndPartyIds(portalSession, invData.getInv_id(),
				invData.getSeller_instn_id(), invData.getBuyer_instn_id());
		if (invTblData.getStatus_flg().equals(InvoiceConstants.APPROVED_INVOICE)
				&& checkIfTheInstnIsNonApprovedState(portalSession, req.getInstn_id())) {
			throw new PortalException(PortalException.ALREADY_APPROVED_CANT_MODIFY);
		}
		if (invTblData.getStatus_flg().equals(InvoiceConstants.APPROVED_INVOICE)
				|| invTblData.getStatus_flg().equals(InvoiceConstants.APPROVAL_PENDING_INVOICE)
				|| invTblData.getStatus_flg().equals(InvoiceConstants.APPROVAL_PENDING_INVOICE)) {
			commonValidateInvData(invData, req, portalSession);
		} else {
			throw new PortalException(PortalException.INVOICE_CANT_BE_MODIFY);
		}
	}
	
	public static void commonValidateInvData(InvoiceVO invData, CommonRequestDTO req,
			PortalSession portalSession) throws PortalException {
		CommonUtil.validateNonMandatoryInput(invData.getBuyer_code(), TypeConstants.EXT_ID_MAX_LENGTH, PortalException.INVALID_BUYER_CODE);
		CommonUtil.validateNonMandatoryInput(invData.getSeller_code(), TypeConstants.EXT_ID_MAX_LENGTH, PortalException.INVALID_SELLER_CODE);
		CommonUtil.validateNonMandatoryInput(invData.getBuyer_instn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_BUYER_INSTN_ID);
		CommonUtil.validateNonMandatoryInput(invData.getSeller_instn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_SELLER_INSTN_ID);
		
		if(invData.getInv_amt().compareTo(CommonUtil.initAmount())<=0) {
			throw new PortalException(PortalException.INVOICE_AMT_MANDATORY_AND_AS_TO_BE_GREATER_THAN_ZERO);
		}
		if(invData.getTax_amt1().compareTo(CommonUtil.initAmount())<0) {
			throw new PortalException(PortalException.TAX1_AMOUNT_LESS_THAN_ZERO);
		}
		if(invData.getTax_amt2().compareTo(CommonUtil.initAmount())<0) {
			throw new PortalException(PortalException.TAX2_AMOUNT_LESS_THAN_ZERO);
		}
		if(invData.getTds_amt().compareTo(CommonUtil.initAmount())<0) {
			throw new PortalException(PortalException.TDS_AMOUNT_LESS_THAN_ZERO);
		}
		Date invDate = CommonUtil.validateNonMandatoryDateFormat(invData.getInv_date(), Constants.DATE_REQ_FORMAT, PortalException.INVALID_INVOICE_DATE);
		
		//TODO: Validate the due date is not less than today
		
		Date dueDate = CommonUtil.validateNonMandatoryDateFormat(invData.getDue_date(), Constants.DATE_REQ_FORMAT, PortalException.INVALID_DUE_DATE);
		if(invDate!=null && dueDate!=null) {
			if(dueDate.compareTo(invDate) < 0) {
				throw new PortalException(PortalException.INVALID_DUE_DATE);
			}
		}
		if(CommonUtil.isSet(invData.getInv_item_details())) {
			try {
				@SuppressWarnings("unused")
				JSONObject json = (JSONObject) (new JSONParser()).parse(invData.getInv_item_details());
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				throw new PortalException(PortalException.INVALID_INVOICE_DETAILS);
			}
		}	
	}
	
	public static void createInvData(InvoiceVO invData, PortalSession portalSession,CommonRequestDTO req) throws PortalException {
 		InvoiceTable invTable =  new InvoiceTable();
 		invTable.setInv_cre_date(new java.sql.Date(CommonUtil.setDateStart(DBUtil.getDBDate(portalSession)).getTime()));
 		invTable.setBuyer_party_id(PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, invData.getBuyer_instn_id()).getParty_id());
 		invTable.setSeller_party_id(PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, invData.getSeller_instn_id()).getParty_id());
 		invTable.setInv_amt(invData.getInv_amt());
 		
 		if(CommonUtil.isSet(invData.getInv_date())) {
 			invTable.setInv_date(new java.sql.Date(CommonUtil.setDateStart(
 					CommonUtil.validateDateFormat(invData.getInv_date(), Constants.DATE_REQ_FORMAT, 
 					PortalException.INVALID_INVOICE_DATE)).getTime()));
 		}else {
 			invTable.setInv_date(new java.sql.Date(CommonUtil.setDateStart(DBUtil.getDBDate(portalSession)).getTime()));
 		}
 		
 		invTable.setTax_amt1(invData.getTax_amt1());
 		invTable.setTax_amt2(invData.getTax_amt2());
 		invTable.setTds_amt(invData.getTds_amt());
 		
 		//TODO:As of now we do not know how to utilize the tax1, tax2, tds, chrg amounts. Hence the invoice amount will be same as total invoice amount.
 		BigDecimal totalInvAmt = invData.getInv_amt();
 		invTable.setTotal_inv_amt(totalInvAmt);
 		
 		invTable.setPending_amt(invTable.getTotal_inv_amt());
 		//invTable.setPending_amt(invData.getInv_amt().add(invData.getTax_amt1()).add(invData.getTax_amt2()).subtract(invData.getTds_amt()).doubleValue());
 		
 		invTable.setPaid_amt(new BigDecimal(0.0));
 		
 		invTable = populateChargeData(portalSession,invTable);
 		
 		if(CommonUtil.isSet(invData.getDue_date())) {
 			invTable.setDue_date(new java.sql.Date(CommonUtil.setDateStart(
 					CommonUtil.validateDateFormat(invData.getDue_date(), Constants.DATE_REQ_FORMAT, 
 					PortalException.INVALID_DUE_DATE)).getTime()));
 		}else{
 			PartyMaster partyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, req.getInstn_id());
 			if(partyMaster.getDue_date_offset()!=null) {
	 			Date dueDateCaluclated = CommonUtil.addDate(invTable.getInv_date(),partyMaster.getDue_date_offset());
	 			invTable.setDue_date(new java.sql.Date(CommonUtil.setDateStart(dueDateCaluclated).getTime()));
 			}
 		}
 		invTable.setStatus_flg(getInvStatusFlag(portalSession,req.getInstn_id()));
 		invTable.setRaised_by_instn_id(req.getInstn_id());
 		invTable.setRaised_by_user_id(req.getUser_id());
 		invTable.setLast_status_update_date(new java.sql.Date(CommonUtil.setDateStart(DBUtil.getDBDate(portalSession)).getTime()));
 		invTable.setRemarks(invData.getRemarks());
 		invTable.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
 		invTable.setCreated_by(CommonUtil.getCurrentUser(req));
 		invTable.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
 		invTable.setLast_edited_by(CommonUtil.getCurrentUser(req));
 		
 		invTable.setInv_item_details(invData.getInv_item_details());
 		invTable.setInv_reference(genInvReferenceId(portalSession));
 		if(CommonUtil.isSet(invData.getInv_id())) {
 			invTable.setInv_id(invData.getInv_id());
 		}else {
 			invTable.setInv_id(invTable.getInv_reference());
 			invData.setInv_id(invTable.getInv_reference());
 		}
 		invTable.setAck_flag(Constants.N);
 		
 		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, invTable, Constants.INSERT);
		JSONObject jsonData = CommonUtil.createJsonObjFromObj(mapInvData(portalSession, invTable, Constants.DATE_RESP_FORMAT));
		InvoiceUtil.sendNotification(jsonData, InvoiceConstants.NOTIF_INVOICE_RAISED, invData.getBuyer_instn_id(), invData.getSeller_instn_id(),
				req.getInstn_id(), portalSession);
 			
	}
	public static void ModifyInvData(InvoiceVO invData, PortalSession portalSession, CommonRequestDTO req) throws PortalException {
		InvoiceTable invTable = fetchInvoice(portalSession, invData.getInv_id(), invData.getSeller_instn_id());
 		invTable.setInv_amt(invData.getInv_amt());
 		if(CommonUtil.isSet(invData.getInv_date())) {
 			invTable.setInv_date(new java.sql.Date(CommonUtil.setDateStart(
 					CommonUtil.validateDateFormat(invData.getInv_date(), Constants.DATE_REQ_FORMAT, 
 					PortalException.INVALID_INVOICE_DATE)).getTime()));
 		}else {
 			invTable.setInv_date(new java.sql.Date(CommonUtil.setDateStart(DBUtil.getDBDate(portalSession)).getTime()));
 		}
 		
 		invTable.setTax_amt1(invData.getTax_amt1());
 		invTable.setTax_amt2(invData.getTax_amt2());
 		invTable.setTds_amt(invData.getTds_amt());
 		
 		//As of now we do not know how to utilize the tax1, tax2, tds, chrg amounts. Hence the invoice amount will be same as total invoice amount.
 		invTable.setTotal_inv_amt(invData.getInv_amt());
 		invTable.setPending_amt(invTable.getTotal_inv_amt());
 		invTable.setPaid_amt(new BigDecimal(0.0));
 		
 		invTable = populateChargeData(portalSession,invTable);
 		if(CommonUtil.isSet(invData.getDue_date())) {
 			invTable.setDue_date(new java.sql.Date(CommonUtil.setDateStart(
 					CommonUtil.validateDateFormat(invData.getDue_date(), Constants.DATE_REQ_FORMAT, 
 					PortalException.INVALID_DUE_DATE)).getTime()));
 		}else{
 			PartyMaster partyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, req.getInstn_id());
 			if(partyMaster.getDue_date_offset()!=null) {
	 			Date dueDateCaluclated = CommonUtil.addDate(invTable.getInv_date(),partyMaster.getDue_date_offset());
	 			invTable.setDue_date(new java.sql.Date(CommonUtil.setDateStart(dueDateCaluclated).getTime()));
 			}
 		}
 		
 		invTable.setRemarks(invData.getRemarks());
 		invTable.setLast_status_update_date(new java.sql.Date(CommonUtil.setDateStart(DBUtil.getDBDate(portalSession)).getTime()));
 		
 		invTable.setStatus_flg(getInvStatusFlag(portalSession,req.getInstn_id()));
 		invTable.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
 		invTable.setLast_edited_by(CommonUtil.getCurrentUser(req));
 		invTable.setInv_item_details(invData.getInv_item_details());
 		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,invTable, Constants.MODIFY);
		JSONObject jsonData = CommonUtil.createJsonObjFromObj(mapInvData(portalSession, invTable, Constants.DATE_RESP_FORMAT));
		InvoiceUtil.sendNotification(jsonData, InvoiceConstants.NOTIF_INVOICE_MODIFIED, invData.getBuyer_instn_id(), invData.getSeller_instn_id(),
				req.getInstn_id(), portalSession);
 			
	}


	public static InvoiceTableData mapInvData(PortalSession portalSession, InvoiceTable invTable, String dateFormat) {
		SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
		InvoiceTableData invTableData = new InvoiceTableData();
		
			if(CommonUtil.isSet(invTable.getInv_reference())){
			  invTableData.setInv_reference(invTable.getInv_reference());
			}
			if(invTable.getInv_cre_date()!=null){
			  invTableData.setInv_cre_date(sdf.format(invTable.getInv_cre_date()));
			}
			if(CommonUtil.isSet(invTable.getBuyer_party_id())){
			  invTableData.setBuyer_party_id(invTable.getBuyer_party_id());
			}
			if(CommonUtil.isSet(invTable.getSeller_party_id())){
			  invTableData.setSeller_party_id(invTable.getSeller_party_id());
			}
			if(invTable.getInv_amt()!=null){
			  invTableData.setInv_amt(invTable.getInv_amt());
			}
			if(invTable.getInv_date()!=null){
			  invTableData.setInv_date(sdf.format(invTable.getInv_date()));
			}
			if(invTable.getTax_amt1()!=null){
			  invTableData.setTax_amt1(invTable.getTax_amt1());
			}
			if(invTable.getTax_amt2()!=null){
			  invTableData.setTax_amt2(invTable.getTax_amt2());
			}
			if(invTable.getTds_amt()!=null){
			  invTableData.setTds_amt(invTable.getTds_amt());
			}
			if(invTable.getTotal_inv_amt()!=null){
			  invTableData.setTotal_inv_amt(invTable.getTotal_inv_amt());
			}
			if(invTable.getChrg_amt()!=null){
			  invTableData.setChrg_amt(invTable.getChrg_amt());
			}
			if(invTable.getChrg_date()!=null){
			  invTableData.setChrg_date(sdf.format(invTable.getChrg_date()));
			}
			if(invTable.getDue_date()!=null){
				invTableData.setDue_date(sdf.format(invTable.getDue_date()));
			}
			if(invTable.getStatus_flg()!=null){
				invTableData.setStatus_flg(invTable.getStatus_flg().charAt(0));
			}
			if(invTable.getPending_amt()!=null){
			  invTableData.setPending_amt(invTable.getPending_amt());
			}
			if(invTable.getPaid_amt()!=null){
			  invTableData.setPaid_amt(invTable.getPaid_amt());
			}
			if(invTable.getLast_status_update_date()!=null){
			  invTableData.setLast_status_update_date(sdf.format(invTable.getLast_status_update_date()));
			}
			if(CommonUtil.isSet(invTable.getInv_id())){
				invTableData.setInv_id(invTable.getInv_id());
			}
			if(CommonUtil.isSet(invTable.getRemarks())){
				invTableData.setRemarks(invTable.getRemarks());
			}
			if(CommonUtil.isSet(invTable.getRaised_by_user_id())){
			  invTableData.setRaised_by_user_id(invTable.getRaised_by_user_id());
			}
			if(CommonUtil.isSet(invTable.getRaised_by_instn_id())){
			  invTableData.setRaised_by_instn_id(invTable.getRaised_by_instn_id());
			}
			if(CommonUtil.isSet(invTable.getInv_item_details())){
			  invTableData.setInv_item_details(invTable.getInv_item_details());
			}
			if (CommonUtil.isSet(invTable.getAck_by_user_id())) {
				invTableData.setAck_by_user_id(invTable.getAck_by_user_id());
			}
			if (invTable.getAck_flag() != null) {
				invTableData.setAck_flag(invTable.getAck_flag());
			}
			if (invTable.getAck_date() != null) {
				invTableData.setAck_date(sdf.format(invTable.getAck_date()));
			}
			if(invTable.getMod_count()!=null){
			  invTableData.setMod_count(invTable.getMod_count());
			}
			if(CommonUtil.isSet(invTable.getCreated_by())){
			  invTableData.setCreated_by(invTable.getCreated_by());
			}
			if(invTable.getCreated_at()!=null){
			  invTableData.setCreated_at(sdf.format(invTable.getCreated_at()));
			}
			if(CommonUtil.isSet(invTable.getLast_edited_by())){
			  invTableData.setLast_edited_by(invTable.getLast_edited_by());
			}
			if(invTable.getLast_edited_at()!=null){
			  invTableData.setLast_edited_at(sdf.format(invTable.getLast_edited_at()));
			}
		return invTableData;
	}

	/*@SuppressWarnings("unchecked")
	public static Boolean buyerNotifyRemind(PortalSession portalSession,
			ArrayList<InvoiceTableData> invoiceTableDataArr, String buyer_instn_id, String event_id) {

		JSONArray notifCoordinates = new JSONArray();
		NotifierCoordinateDTO coordinate = new NotifierCoordinateDTO();
		coordinate.setType("I");
		coordinate.setId_1(buyer_instn_id);
		notifCoordinates.add(coordinate);
		JSONObject json = new JSONObject();
		json.put("buyer_instn_id", buyer_instn_id);
		json.put("data_arr", CommonUtil.createJsonArrFromArrList(invoiceTableDataArr));
		json.put("more_exists", portalSession.getObject(InquireConstants.MORE_EXISTS_FLAG));
		return CommonUtil.sendToNotificationServer(json, notifCoordinates, event_id, buyer_instn_id);
	}*/

	public static ArrayList<InvoiceTableData> mapInvTblArrayToInvDataArray(PortalSession portalSession,
			ArrayList<InvoiceTable> invoiceTableArr, String dateFormat) {
		Iterator<InvoiceTable> itr = invoiceTableArr.iterator();
		ArrayList<InvoiceTableData> invDataArr = new ArrayList<InvoiceTableData>();
		while (itr.hasNext()) {
			InvoiceTableData invData = mapInvData(portalSession, itr.next(), dateFormat);
			invDataArr.add(invData);
		}
		return invDataArr;
	}
	
	public static ArrayList<PartyInvDetail> fetchConsolidatedPendingTxnDtls(PortalSession portalSession,
			CommonRequestDTO req,String master_party_instn_id,String last_index,Integer max_records,
			String process_type,String sub_party_instn_id)
					throws PortalException{
		
		Boolean entity_check =false;
		StringBuffer sqlQuery = new StringBuffer();
		sqlQuery.append("select"); 
		sqlQuery.append(" count(case when inv.buyer_party_id is null then null else 1 end ) as count ,sum(inv.pending_amt) as pending_amt , ");
		sqlQuery.append(" count(case when inv.buyer_party_id  IS null then NULL when due_date < sysdate then  1 else NULL end) as overdue_count");
		sqlQuery.append(",sum(CASE WHEN due_date < TO_DATE(:today_date,'YYYY-MM-DD HH24:MI:SS') THEN inv.pending_amt ELSE 0 END ) as overdue_amount , ");
		sqlQuery.append(" inv.buyer_party_id as buyer_party_id,inv.seller_party_id as seller_party_id, ");
		sqlQuery.append(" pym.party_instn_id as party_instn_id ,pym.party_id as party_id ,pym.ext_id as party_code, ");
		sqlQuery.append(" pym.name as party_name ");
		sqlQuery.append(" from inv_prtym pym "); 
		if(InvoiceUtil.checkIfEntityAccessCheckRequired(portalSession, req)) {
			entity_check  = true;
			sqlQuery.append(" inner join ");
			sqlQuery.append(" ENTITY_ACCESS_TABLE as eat ");
			sqlQuery.append(" on ( pym.party_id = eat.to_entity_id  or  eat.to_entity_id = :all_entity_id ) ");
		}
		sqlQuery.append(" left outer join ");
		sqlQuery.append(" inv_inv inv "); 
		sqlQuery.append(" on (pym.reln_code= 'BUYER' and inv.buyer_party_id=pym.party_id) "); 
		sqlQuery.append(" or (pym.reln_code= 'SELLER' and inv.seller_party_id=pym.party_id) ");
		sqlQuery.append(" where  pym.reln_merchant_id !=pym.party_instn_id "); 
		sqlQuery.append(" and pym.reln_merchant_id= :master_party_instn_id "); 
		if(CommonUtil.isSet(sub_party_instn_id)) {
			sqlQuery.append(" and pym.party_instn_id = :sub_party_instn_id ");
		}
		sqlQuery.append(" and (inv.status_flg is null or inv.status_flg in (:status_list) ) "); 
		if(entity_check) {
			sqlQuery.append(" and eat.from_instn_id = :merch_id ");
			sqlQuery.append(" and eat.from_entity_id = :user_id");
			sqlQuery.append(" and eat.disable_flg = :act_flag");
			sqlQuery.append(" and eat.Access_level IN (:access_list)");
		}
		if(CommonUtil.isSet(last_index)) {
			sqlQuery.append(" and  pym.party_id > :last_index ");
		}
		sqlQuery.append(" GROUP BY inv.buyer_party_id,inv.seller_party_id,pym.party_instn_id,pym.party_id,pym.ext_id,pym.name "); 
		sqlQuery.append(" ORDER BY pym.party_id ");
		SQLQuery query = (SQLQuery) portalSession.getCoreSession().createSQLQuery(sqlQuery.toString())
				.addScalar("count",StandardBasicTypes.BIG_INTEGER)
				.addScalar("pending_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("overdue_count",StandardBasicTypes.BIG_INTEGER)
				.addScalar("overdue_amount",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("buyer_party_id",StandardBasicTypes.STRING)
				.addScalar("seller_party_id",StandardBasicTypes.STRING)
				.addScalar("party_instn_id",StandardBasicTypes.STRING)
				.addScalar("party_id",StandardBasicTypes.STRING)
				.addScalar("party_code",StandardBasicTypes.STRING)
				.addScalar("party_name",StandardBasicTypes.STRING)
				.setParameter("today_date",CommonUtil.getFormattedDate(DBUtil.getDBDate(portalSession), Constants.DATE_TIME_FORMAT))
				.setParameterList("status_list", CommonUtil.splitStringOnDelimiter(InvoiceListImpl.UNPAID_STATUSES,
						Constants.COMMA_DELIMITER))
				.setParameter("master_party_instn_id", master_party_instn_id);
		if(CommonUtil.isSet(last_index)) {
			query.setParameter("last_index", last_index);
		}
		if(entity_check) {
			query.setParameter("all_entity_id", EntityAccessConstants.TO_ALL_ENTITY_ACCESS);
			query.setParameter("merch_id", master_party_instn_id);
			query.setParameter("user_id", req.getUser_id());
			query.setParameter("act_flag", EntityAccessConstants.ACTIVE_FLAG.charAt(0));
			String[] accessType = {EntityAccessConstants.ACCESS_LVL_ALL};
			if(CommonUtil.isSet(process_type)) {
				accessType[1] = process_type;
			}
			query.setParameterList("access_list", accessType);
		}
		if(CommonUtil.isSet(sub_party_instn_id)) {
			query.setParameter("sub_party_instn_id", sub_party_instn_id);
		}
		
		if(max_records!=null) {
			query.setMaxResults(max_records);
		}
		@SuppressWarnings("unchecked")
		List<Object[]> resList = query.list();
		if(resList ==null || resList.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}else {
			ArrayList<PartyInvDetail> partyDetails = new ArrayList<PartyInvDetail>();
			for(Object[] row : resList) {
				PartyInvDetail partyInvDetail = new PartyInvDetail();
				if(row[0]!=null) {
					partyInvDetail.setPending_count((BigInteger) row[0]);
				}
				if(row[1]!=null) {
					partyInvDetail.setPending_amount((BigDecimal) row[1]);
				}
				if(row[2]!=null) {
					partyInvDetail.setOverdue_count((BigInteger) row[2]);
				}
				if(row[3]!=null) {
					partyInvDetail.setOverdue_amount((BigDecimal) row[3]);
				}
				if(CommonUtil.isSet((String) row[4])) {
					partyInvDetail.setBuyer_id((String) row[4]);
				}
				if(CommonUtil.isSet((String) row[5])) {
					partyInvDetail.setSeller_id((String) row[5]);
				}
				if(CommonUtil.isSet((String) row[6])) {
					partyInvDetail.setParty_instn_id((String) row[6]);
				}
				if(CommonUtil.isSet((String) row[7])) {
					partyInvDetail.setParty_id((String) row[7]);
				}
				if(CommonUtil.isSet((String) row[8])) {
					partyInvDetail.setParty_code((String) row[8]);
				}
				if(CommonUtil.isSet((String) row[9])) {
					partyInvDetail.setParty_name((String) row[9]);
				}
				partyDetails.add(partyInvDetail);
			}
			return partyDetails;
		}	
	}

	public static void invAckData(PortalSession portalSession, InvoiceAcknowledgeVO rec, CommonRequestDTO request)
			throws PortalException {
		log.info("acknowledgement of invoive data creation started");
		PartyMaster pym = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getInstn_id());
		InvoiceTable invTable = InvoiceTableUtil.fetchInvoiceByInvIdAndPartyIds(portalSession, rec.getInv_id(),
				pym.getReln_merchant_id(), pym.getParty_instn_id());
		invTable.setAck_flag(Constants.Y);
		invTable.setAck_by_user_id(request.getUser_id());
		invTable.setAck_date(new java.sql.Date(System.currentTimeMillis()));
		invTable.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		invTable.setLast_edited_by(CommonUtil.getCurrentUser(request));
		log.info("inserting acknowledgement data in invoice table");
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, invTable, Constants.MODIFY);
		log.info("insertion of acknowledgement data in invoice table is completed successfully");

		JSONObject jsonData = CommonUtil
				.createJsonObjFromObj(InvoiceTableUtil.mapInvData(portalSession, invTable, Constants.DATE_RESP_FORMAT));
		log.info("Sending notification to seller about invoice acknowledgement");
		InvoiceUtil.sendNotification(jsonData, InvoiceConstants.NOTIF_INV_ACK, pym.getParty_instn_id(),
				pym.getReln_merchant_id(), request.getInstn_id(), portalSession);

	}
	
	public static boolean isInvoiceValidForMatch(String invoiceStatus) {
		if (InvoiceListImpl.UNPAID_STATUSES.contains(invoiceStatus)) {
			return true;
		}
		return false;
	}

	
}
