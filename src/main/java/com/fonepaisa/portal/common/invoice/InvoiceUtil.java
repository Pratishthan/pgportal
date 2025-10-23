package com.fonepaisa.portal.common.invoice;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.EntityAccessConstants;
import com.fonepaisa.portal.common.EntityAccessUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.exception.PortalException;

public class InvoiceUtil {
	
	private static Logger log = Logger.getLogger(InvoiceUtil.class.getName());
	
	@SuppressWarnings("unchecked")
	public static JSONObject validateReqInstnDetails(PortalSession portalSession, 
			CommonRequestDTO req, String reqSellerInstnId, String reqBuyerInstnId, String reqSellerCode, String reqBuyerCode
			, String access, boolean nonMandatorySubPartyFlag) throws PortalException {
		JSONObject instnObj = new JSONObject();
		
		PartyMaster partyRaised = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, req.getInstn_id());
		if(partyRaised==null) {
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		log.debug("found party details");
		if(partyRaised.getReln_code().equals(InvoiceConstants.BUYER_RELATION_CODE)) {
			log.debug("party is buyer");
			if(CommonUtil.isSet(reqBuyerInstnId)) {
				if(!reqBuyerInstnId.equals(partyRaised.getParty_instn_id())) {
					log.debug("buyer id is invalid");
					throw new PortalException(PortalException.INVALID_BUYER_INSTN_ID);
				}
				if(CommonUtil.isSet(reqBuyerCode) && !partyRaised.getExt_id().equals(reqBuyerCode)) {
					throw new PortalException(PortalException.INVALID_BUYER_CODE);
				}
			}else if(CommonUtil.isSet(reqBuyerCode)){
				if(!reqBuyerCode.equals(partyRaised.getExt_id())) {
					log.debug("buyer id is invalid");
					throw new PortalException(PortalException.INVALID_BUYER_CODE);
				}
				reqBuyerInstnId = partyRaised.getParty_instn_id();
				instnObj.put(InvoiceConstants.BUYER_INSTN_ID, partyRaised.getParty_instn_id());
			}else {
				log.debug("buyer id default");
				reqBuyerInstnId = partyRaised.getParty_instn_id();
				instnObj.put(InvoiceConstants.BUYER_INSTN_ID, partyRaised.getParty_instn_id());
			}
			
			if (!CommonUtil.isSet(reqSellerInstnId) && !CommonUtil.isSet(reqSellerCode)) {
				if (!partyRaised.getParty_instn_id().equals(partyRaised.getReln_merchant_id())) {
					reqSellerInstnId = partyRaised.getReln_merchant_id();
					instnObj.put(InvoiceConstants.SELLER_INSTN_ID, partyRaised.getReln_merchant_id());
				} else if (nonMandatorySubPartyFlag == false) {
					log.debug("seller id not passed");
					throw new PortalException(PortalException.SELLER_DETAILS_MANDATORY);
				}
			}else {
				PartyMaster partyRaisedOn = null; 
				if(!CommonUtil.isSet(reqSellerInstnId) && CommonUtil.isSet(reqSellerCode)) {
					if(partyRaised.getParty_instn_id().equals(partyRaised.getReln_merchant_id())) {
						partyRaisedOn = PartyMasterUtil.fetchPartyDetailsOnRelnInstnandExtID(portalSession,
								reqBuyerInstnId, reqSellerCode);
						if(partyRaisedOn==null) {
							throw new PortalException(PortalException.INVALID_SELLER_CODE);
						}
						reqSellerInstnId = partyRaisedOn.getParty_instn_id();
						instnObj.put(InvoiceConstants.SELLER_INSTN_ID, partyRaisedOn.getParty_instn_id());
					}else {
						log.debug("party raised "+CommonUtil.createJsonStrFromObj(partyRaised));
						//this condition should never reach
						throw new PortalException(PortalException.SYSTEM_ERROR);	
					}
				}
	 			log.debug("seller id validation");
	 			if(partyRaisedOn ==null) {
	 				partyRaisedOn = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, reqSellerInstnId);
	 				if(CommonUtil.isSet(reqSellerCode) && !partyRaisedOn.getExt_id().equals(reqSellerCode)) {
						throw new PortalException(PortalException.INVALID_SELLER_CODE);
					}
	 			}
				
				if(partyRaisedOn==null) {
					throw new PortalException(PortalException.SELLER_DETAILS_INVALID);
				}
				if(!partyRaisedOn.getReln_code().equals(InvoiceConstants.SELLER_RELATION_CODE)) {
					throw new PortalException(PortalException.SELLER_DETAILS_INVALID);
				}
				
				log.debug("seller id is valid");
				if(partyRaisedOn.getParty_instn_id().equals(partyRaisedOn.getReln_merchant_id())) {
					log.debug("the one who is raising is a buyer and  seller is the master merchant so check if the buyer belongs to this seller or no ");
					if(!partyRaised.getReln_merchant_id().equals(partyRaisedOn.getParty_instn_id())) {
						log.debug(" raised party is not master and does not belong to the seller master merchant");
						throw new PortalException(PortalException.SELLER_DETAILS_INVALID);
					}
				}else {
					log.debug("seller is not the master merchant so check if the buyer id and this seller master is same or no");
					if(!partyRaisedOn.getReln_merchant_id().equals(reqBuyerInstnId)) {
						log.debug("seller id does not belong to merchant");
						throw new PortalException(PortalException.SELLER_DETAILS_INVALID);	
					}
					if(!InvoiceUtil.validateIfUserAllowedForThisAccess(portalSession, req,
							partyRaisedOn.getParty_instn_id(), partyRaisedOn.getParty_id(), null)) {
						throw new PortalException(PortalException.USER_NOT_ALLOWED_FOR_THIS_ACTION);
					}
				}
			}
		}else if(partyRaised.getReln_code().equals(InvoiceConstants.SELLER_RELATION_CODE)) {
			log.debug("party is seller");
			if(CommonUtil.isSet(reqSellerInstnId)) {
				if(!reqSellerInstnId.equals(partyRaised.getParty_instn_id())) {
					log.debug("seller id is invalid");
					throw new PortalException(PortalException.INVALID_SELLER_INSTN_ID);
				}
				if(CommonUtil.isSet(reqSellerCode) && !partyRaised.getExt_id().equals(reqSellerCode)) {
					throw new PortalException(PortalException.INVALID_SELLER_CODE);
				}
			}else if(CommonUtil.isSet(reqSellerCode)){
				if(!reqSellerCode.equals(partyRaised.getExt_id())) {
					log.debug("seller code is invalid");
					throw new PortalException(PortalException.INVALID_SELLER_CODE);
				}
				reqSellerInstnId = partyRaised.getParty_instn_id();
				instnObj.put(InvoiceConstants.SELLER_INSTN_ID, partyRaised.getParty_instn_id());
			}else {
				log.debug("seller id default");
				reqSellerInstnId = partyRaised.getParty_instn_id();
				instnObj.put(InvoiceConstants.SELLER_INSTN_ID, partyRaised.getParty_instn_id());
			}
			if (!CommonUtil.isSet(reqBuyerInstnId) && !CommonUtil.isSet(reqBuyerCode)) {
				if (!partyRaised.getParty_instn_id().equals(partyRaised.getReln_merchant_id())) {
					log.debug("buyer details not passed");
					reqBuyerInstnId = partyRaised.getReln_merchant_id();
					instnObj.put(InvoiceConstants.BUYER_INSTN_ID, partyRaised.getReln_merchant_id());
				} else if (nonMandatorySubPartyFlag == false) {
					log.debug("buyer details not passed and required");
					throw new PortalException(PortalException.BUYER_DETAILS_MANDATORY);
				}
			}else {
				PartyMaster partyRaisedOn = null; 
				if(!CommonUtil.isSet(reqBuyerInstnId) && CommonUtil.isSet(reqBuyerCode)) {
					if(partyRaised.getParty_instn_id().equals(partyRaised.getReln_merchant_id())) {
						partyRaisedOn = PartyMasterUtil.fetchPartyDetailsOnRelnInstnandExtID(portalSession,
								reqSellerInstnId, reqBuyerCode);
						if(partyRaisedOn==null) {
							throw new PortalException(PortalException.INVALID_BUYER_CODE);
						}
						reqBuyerInstnId = partyRaisedOn.getParty_instn_id();
						instnObj.put(InvoiceConstants.BUYER_INSTN_ID, partyRaisedOn.getParty_instn_id());
					}else {
						log.debug("party raised "+CommonUtil.createJsonStrFromObj(partyRaised));
						//the code should never reach this use case 
						throw new PortalException(PortalException.SYSTEM_ERROR);	
					}
				}
	 			log.debug("buyer id validation");
	 			if(partyRaisedOn ==null) {
	 				partyRaisedOn = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, reqBuyerInstnId);
	 				if(CommonUtil.isSet(reqBuyerCode) && !partyRaisedOn.getExt_id().equals(reqBuyerCode)) {
						throw new PortalException(PortalException.INVALID_BUYER_CODE);	
					}
	 			}				
				if(partyRaisedOn==null) {
					throw new PortalException(PortalException.BUYER_DETAILS_INVALID);
				}
				if(!partyRaisedOn.getReln_code().equals(InvoiceConstants.BUYER_RELATION_CODE)) {
					throw new PortalException(PortalException.BUYER_DETAILS_INVALID);
				}
				log.debug("buyer id is valid");
				if(partyRaisedOn.getParty_instn_id().equals(partyRaisedOn.getReln_merchant_id())) {
					log.debug("buyer is the master merchant so check if the seller belongs to this buyer or no ");
					if(!partyRaised.getReln_merchant_id().equals(partyRaisedOn.getParty_instn_id())) {
						log.debug(" raised party is not master and does not belong to the master merchant");
						throw new PortalException(PortalException.INVALID_BUYER_INSTN_ID);
					}
				}else {
					log.debug("buyer is not the master merchant so check if the seller id and this buyer master is same or no");
					if(!partyRaisedOn.getReln_merchant_id().equals(reqSellerInstnId)) {
						log.debug("buyer id does not belong to master merchant");
						throw new PortalException(PortalException.INVALID_BUYER_INSTN_ID);	
					}
					log.debug("the raiser is a master merchant so check if the user has access");
					if(!InvoiceUtil.validateIfUserAllowedForThisAccess(portalSession, req,
							partyRaisedOn.getParty_instn_id(), partyRaisedOn.getParty_id(), null)) {
						throw new PortalException(PortalException.USER_NOT_ALLOWED_FOR_THIS_ACTION);
					}
				}
			}
		} else {
			throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
		}
		return instnObj;
	}
	
	@SuppressWarnings("unchecked")
	public static JSONObject validateReqInstnAndAgentDetails(PortalSession portalSession, CommonRequestDTO req,
			String reqSellerInstnId, String reqBuyerInstnId, String agentId) throws PortalException {
		JSONObject json = InvoiceUtil.validateReqInstnDetails(portalSession, req, reqSellerInstnId, reqBuyerInstnId,
				null, null, null, true);
		if (!CommonUtil.isSet(reqBuyerInstnId)) {
			reqBuyerInstnId = (String) json.get(InvoiceConstants.BUYER_INSTN_ID);
			log.info("Buyer_instn_id "+ reqBuyerInstnId);
		}
		if (!CommonUtil.isSet(reqSellerInstnId)) {
			reqSellerInstnId = (String) json.get(InvoiceConstants.SELLER_INSTN_ID);
			log.info("seller_instn_id "+ reqSellerInstnId);
		}
		if (CommonUtil.isSet(agentId)) {
			// checks the user is present under master_instn
			Uaut_Table uaut = UserUtil.getUserDetailsOnFMTID(portalSession, reqSellerInstnId, agentId);
			if (uaut == null) {
				throw new PortalException(PortalException.INVALID_AGENT_ID);
			}
			if (!uaut.getRoles().equals(Constants.OPERATOR_ROLE)) {
				throw new PortalException(PortalException.INVALID_AGENT_ID);
			}
			if (CommonUtil.isSet(reqBuyerInstnId)) {
				PartyMaster partyRaisedOn = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession,
						reqBuyerInstnId);
				// checks whether the agent is mapped to buyer or not
				if (!EntityAccessUtil.validateIfEntityAccessAvailable(portalSession,
						EntityAccessConstants.RES_TYPE_INVOICE, uaut.getUser_Id(), reqSellerInstnId, partyRaisedOn.getParty_id(),
						reqBuyerInstnId, null)) {
					throw new PortalException(PortalException.AGENT_NOT_AUTHORIZED_FOR_BUYER);
				}
			}
		}
		return json;
	}
	
	public static Integer validateLastIndex(PortalSession portalSession, String lastIndex) throws PortalException{
		if(CommonUtil.isSet(lastIndex)) {
			try {
				return Integer.parseInt(lastIndex);
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				throw new PortalException(PortalException.INVALID_LAST_INDEX);
			}
		}
		return null;
	}
	public static Boolean checkIfEntityAccessCheckRequired(PortalSession portalSession,CommonRequestDTO req) {
		if(PropertyImpl.isOperations(portalSession, req.getInstn_id())) {
			return false;
		}else  if (req.getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)){
			return false;
		}
		// TODO as of now considering only operator roles
		try{
			Uaut_Table uaut = UserUtil.getUserDetails(portalSession, req.getInstn_id(), req.getUser_id());
			if(uaut.getRoles().equals(Constants.OPERATOR_ROLE) || 
					uaut.getRoles().equals(Constants.SUPERVISIOR_ROLE)) {
				return true;
			}else {
				return false;
			}
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			return false;
		}
	}
	public static Boolean validateIfUserAllowedForThisAccess(PortalSession portalSession,CommonRequestDTO req
			,String sub_party_instn_id,String sub_party_id,String access_type) {
		if(checkIfEntityAccessCheckRequired(portalSession, req)) {
			try{
				if(CommonUtil.isSet(sub_party_instn_id) && CommonUtil.isSet(sub_party_id)) {
					log.debug("both data passed so going forward");
				}else if(!CommonUtil.isSet(sub_party_instn_id) && CommonUtil.isSet(sub_party_id)) {
					sub_party_instn_id =  PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, sub_party_id).getParty_instn_id();
				}else if(!CommonUtil.isSet(sub_party_id) && CommonUtil.isSet(sub_party_instn_id)) {
					sub_party_id = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, sub_party_instn_id).getParty_id();
				}else if(!CommonUtil.isSet(sub_party_id) && !CommonUtil.isSet(sub_party_instn_id)) {
					return false;
				}
				if(sub_party_instn_id.equals(req.getInstn_id())) {
					return true;
				}
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
				return false;
			}
			return EntityAccessUtil.validateIfEntityAccessAvailable(portalSession, EntityAccessConstants.RES_TYPE_INVOICE,
					req.getUser_id(), req.getInstn_id(), sub_party_id, sub_party_instn_id, 
					access_type);
		}else{
			return true;
		}
		
	}
	
	public static ProcessAcctTxnVo debitWallet(PortalSession portalSession,BigDecimal debitAmt,
			String remarks,String merchantId, String requestId,String accts_payable_id, String hold_id,
			AATMAUtil aatmaUtil) throws PortalException {
		java.util.Date date = new java.util.Date();
		ProcessAcctTxnVo procAcct = new ProcessAcctTxnVo();
		procAcct.setTxn_type(Constants.DR_IND);
		procAcct.setAcct_type(AATMAConstants.WALLET.charAt(0));
		procAcct.setInstn_id(accts_payable_id);
		procAcct.setAcct_fmt_id(merchantId);
		procAcct.setTran_amt(debitAmt.doubleValue());
		procAcct.setTrial_flg(AATMAConstants.TRIAL_FLAG_CASHOUT.charAt(0));
		DateFormat dateFormat = new SimpleDateFormat(Constants.DATE_TIME_FORMAT); 
		procAcct.setTran_date(dateFormat.format(CommonUtil.setDateStart(date)));
		procAcct.setRemarks(remarks);
		procAcct.setHold_id(hold_id);
		procAcct.setEvent_id(AATMAConstants.INVOICE_DEBIT_ADVICE);
		procAcct.setPayment_reference(requestId);
		procAcct = aatmaUtil.processAcctTrxn(portalSession, procAcct);
		return procAcct;
	}
	
	public static ArrayList<AgentDetailsVO> fetchAuthorizedAgents(PortalSession portalSession, 
			String merchant_id,String sub_party_instn,String access_level,String incl_deactivated) throws PortalException {
		
		StringBuffer sqlQuery = new StringBuffer();
		sqlQuery.append(" select uaut.fmt_user_id as fmt_user_id , uaut.user_id as user_id");
		sqlQuery.append(" ,uaut.user_instn_id as user_instn_id   , uaut.user_first_name as user_first_name ");
		sqlQuery.append(" ,uaut.user_last_name as user_last_name , uaut.mobile_num as mobile_num ");
		sqlQuery.append(" ,uaut.email_id as email_id ,uaut.roles as role ,uaut.udf_role as udf_role");
		sqlQuery.append(" ,eat.access_level as access_level,eat.disable_flg as disable_flg ");
		sqlQuery.append(" FROM entity_access_table as eat ");
		sqlQuery.append(" inner join uaut on ");
		sqlQuery.append(" eat.from_entity_id = uaut.user_id and eat.from_instn_id = uaut.user_instn_id ");
		sqlQuery.append(" where eat.from_instn_id = :from_instn_id and ");
		sqlQuery.append(" eat.to_instn_id = :to_instn_id ");
		sqlQuery.append(" and eat.resource_type = :resource_type  ");
		if(!CommonUtil.isSet(incl_deactivated) || incl_deactivated.equals(Constants.NO)) {
			sqlQuery.append(" and eat.disable_flg = :disable_flg");
		}
		if(CommonUtil.isSet(access_level)) {
			sqlQuery.append(" and eat.access_level = (:access_level)");
		}
		log.debug("fetchAuthorizedEntities, sqlQuery : " + sqlQuery);
		
		Query query = portalSession.getCoreSession().createSQLQuery(sqlQuery.toString())
				.setParameter("from_instn_id", merchant_id)
				.setParameter("to_instn_id", sub_party_instn)
				.setParameter("resource_type", EntityAccessConstants.RES_TYPE_INVOICE);
		if(!CommonUtil.isSet(incl_deactivated) || incl_deactivated.equals(Constants.NO)) {
			query.setParameter("disable_flg", EntityAccessConstants.ACTIVE_FLAG);
		}
		if(CommonUtil.isSet(access_level)) {
			String[] accessLevels = {EntityAccessConstants.ACCESS_LVL_ALL,access_level};
			query.setParameterList("access_level", accessLevels);
		}
		
		@SuppressWarnings("unchecked")
		List<String[]> resultSet = query.list();
		log.debug("fetchAuthorizedAgents, resultSet : " + resultSet);
		
		if(resultSet == null || resultSet.isEmpty()){
			throw new PortalException(PortalException.ENTITY_ACCESS_NO_MATCHING_REC_FOUND);
		}
		log.debug("fetchAuthorizedEntities, resultSet : " + resultSet);
		
		ArrayList<AgentDetailsVO> agentDtlsArr = new ArrayList<AgentDetailsVO>();
		for(Object[] entityDetails : resultSet) {
			AgentDetailsVO agentDetails = new AgentDetailsVO();
			if(CommonUtil.isSet((String) entityDetails[0])) {
				agentDetails.setFmt_id((String) entityDetails[0]);
			}
			if(CommonUtil.isSet((String) entityDetails[1])) {
				agentDetails.setId((String) entityDetails[1]);
			}
			if(CommonUtil.isSet((String) entityDetails[2])) {
				agentDetails.setInstn_id((String) entityDetails[2]);
			}
			if(CommonUtil.isSet((String) entityDetails[3])) {
				agentDetails.setFirst_name((String) entityDetails[3]);
			}
			if(CommonUtil.isSet((String) entityDetails[4])) {
				agentDetails.setLast_name((String) entityDetails[3]);
			}
			if(CommonUtil.isSet((String) entityDetails[5])) {
				agentDetails.setMobile_num((String) entityDetails[5]);
			}
			if(CommonUtil.isSet((String) entityDetails[6])) {
				agentDetails.setEmail((String) entityDetails[6]);
			}
			if(CommonUtil.isSet((String) entityDetails[7])) {
				agentDetails.setRole((String) entityDetails[7]);
			}
			if(CommonUtil.isSet((String) entityDetails[8])) {
				agentDetails.setUdf_role((String) entityDetails[8]);
			}
			if(CommonUtil.isSet((String) entityDetails[9])) {
				agentDetails.setAccess_level((String) entityDetails[9]);
			}
			if((Character) entityDetails[10]!=null) {
				agentDetails.setDisable_flg(((Character) entityDetails[10]).toString());
			}
 			agentDtlsArr.add(agentDetails);
		}
		
		log.info("fetchAuthorizedEntities, partyDtlsArr : " + agentDtlsArr);
		return agentDtlsArr;
	}
	
	@SuppressWarnings("unchecked")
	public static void sendNotification(JSONObject jsonData, String event_id,
			String buyer_instn_id, String seller_instn_id, String raised_instn_id, PortalSession portalSession) {
		log.info("sendNotification, jsonData : " + jsonData + ", event_id : " + event_id 
				+ ", buyer_instn_id : " + buyer_instn_id + ", seller_instn_id : " + seller_instn_id + ", raised_instn_id : " + raised_instn_id);
		try {
			PartyMaster partyRaisedDtls = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, raised_instn_id);
			
			if(!(partyRaisedDtls.getReln_code().equals(InvoiceConstants.BUYER_RELATION_CODE) || 
				partyRaisedDtls.getReln_code().equals(InvoiceConstants.SELLER_RELATION_CODE))) {
				log.error("The raised_instn_id is neither a buyer nor a seller. So not sending notification.");
				return;
			}
			
			PartyMaster sellerParty = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, seller_instn_id);
			if (null == sellerParty) {
				log.error("sendNotification, Invalid seller institution id. So not sending notification.");
				return;
			}
			
			PartyMaster buyerParty = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, buyer_instn_id);
			if (null == buyerParty) {
				log.error("sendNotification, Invalid buyer institution id. So not sending notification.");
				return;
			}
			
			jsonData.put("seller_name", CommonUtil.isSet(sellerParty.getName()) ? sellerParty.getName() : "");
			jsonData.put("buyer_name", CommonUtil.isSet(buyerParty.getName()) ? buyerParty.getName() : "");
			
			String context = seller_instn_id;
			
			// Creating notification for seller
			log.debug("sendNotification, sending notification for " + event_id + InvoiceConstants.SELLER_NOTIF_TAG);
			CommonUtil.sendNotification(jsonData, event_id + InvoiceConstants.SELLER_NOTIF_TAG, sellerParty.getEmail(),
					sellerParty.getMobile_no(), context, portalSession);

			// Creating notification for buyer
			log.debug("sendNotification, sending notification for " + event_id + InvoiceConstants.BUYER_NOTIF_TAG);
			CommonUtil.sendNotification(jsonData, event_id + InvoiceConstants.BUYER_NOTIF_TAG, buyerParty.getEmail(),
					buyerParty.getMobile_no(), context, portalSession);
		} catch (Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
		}
	}
	
	public static void validateCommonReq(PortalSession portalSession, CommonRequestDTO req) throws PortalException {
		try {
			CommonUtil.commonValidation(portalSession, req);
		} catch (PortalException e) {
			if (PortalException.MERCH_AND_AGG_DONT_MATCH.equals(e.getMessage())) {
				throw new PortalException(PortalException.INVALID_ID_OR_INSTN_ID);
			} else {
				throw e;
			}
		}
	}
}
