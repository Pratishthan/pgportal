package com.fonepaisa.portal.common;

import java.math.BigInteger;
import java.sql.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.type.StandardBasicTypes;

import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.EntityAccessTable;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.common.EntityMappingData;
import com.fonepaisa.portal.exception.PortalException;

public class EntityAccessUtil {
	private static Logger log = Logger.getLogger(EntityAccessUtil.class.getName());
	public static final String USER_ID= "user_id";
	public static final int FROM_ENTITY_LENGTH = 40;
	public static final int TO_ENTITY_LENGTH = 40;
	public static final int FROM_ENTITY_FMT_LENGTH = 64;
	public static final int TO_ENTITY_FMT_LENGTH = 64;

	public static final int RESOURCE_TYPE_LENGTH = 20;
	public static final int ACCESS_LEVEL_LENGTH = 10;
	
	//This method should be updated as new resource types are introduced
	public static boolean isValidResource(String resource) {
		if(EntityAccessConstants.RES_TYPE_INVOICE.equals(resource)) {
			return true;
		}
		
		return false;
	}
	
	//This method should be updated as new resource types and access levels are introduced
	public static boolean isValidAccessLevel(String resource, String accessLevel) {
		if(EntityAccessConstants.RES_TYPE_INVOICE.equals(resource) && EntityAccessConstants.ACCESS_LVL_ALL.equals(accessLevel)) {
			return true;
		}
		
		return false;
	}
	
	public static EntityAccessTable checkEntityAccess(PortalSession portalSession, String fromInstnId, String fromEntityId, 
			String toInstnId, String toEntityId, String resource, String accessLevel) throws PortalException {
		StringBuffer sqlQuery = new StringBuffer();
		sqlQuery.append(" from EntityAccessTable ");
		sqlQuery.append("where from_instn_id = :from_instn_id and from_entity_id = :from_entity_id");
		sqlQuery.append(" and to_instn_id = :to_instn_id and to_entity_id = :to_entity_id");
		sqlQuery.append(" and resource_type = :resource_type and ");
		sqlQuery.append("access_level = :access_level and disable_flg = :disable_flg");
		log.debug("checkEntityAccess, sqlQuery : " + sqlQuery);
		
		Query query = portalSession.getCoreSession().createQuery(sqlQuery.toString())
				.setParameter("from_instn_id", fromInstnId)
				.setParameter("from_entity_id", fromEntityId)
				.setParameter("to_instn_id", toInstnId)
				.setParameter("to_entity_id", toEntityId)
				.setParameter("resource_type", resource)
				.setParameter("access_level", accessLevel)
				.setParameter("disable_flg", EntityAccessConstants.ACTIVE_FLAG);
		
		List<EntityAccessTable> resultList = query.list();
		if(null == resultList || resultList.isEmpty()) {
			return null;
		}else {
			return resultList.get(0);
		}
	}
	

	public static void commonEntityValidation(PortalSession portalSession, CommonRequestDTO request,
			EntityMappingData rec, String resource_type) throws PortalException {
		log.debug("validating record "+CommonUtil.createJsonStrFromObj(rec));
		if(!CommonUtil.isSet(resource_type)) {
			throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		}
		CommonUtil.validateNonMandatoryInput(resource_type, RESOURCE_TYPE_LENGTH, PortalException.INVALID_ENTITY_ACCESS_RESOURCE_TYPE);
		CommonUtil.validateNonMandatoryInput(rec.getFrom_instn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateNonMandatoryInput(rec.getFrom_entity_id(), FROM_ENTITY_LENGTH, PortalException.INVALID_ENTITY_ACCESS_FROM_ENTITY);
		CommonUtil.validateNonMandatoryInput(rec.getFrom_entity_fmt_id(), FROM_ENTITY_FMT_LENGTH, PortalException.INVALID_ENTITY_ACCESS_FROM_ENTITY);
		CommonUtil.validateNonMandatoryInput(rec.getTo_instn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateNonMandatoryInput(rec.getTo_entity_id(), TO_ENTITY_LENGTH, PortalException.INVALID_ENTITY_ACCESS_TO_ENTITY);
		CommonUtil.validateNonMandatoryInput(rec.getTo_entity_fmt_id(), TO_ENTITY_FMT_LENGTH, PortalException.INVALID_ENTITY_ACCESS_TO_ENTITY);
		CommonUtil.validateNonMandatoryInput(rec.getAccess(), ACCESS_LEVEL_LENGTH, PortalException.INVALID_ENTITY_ACCESS_LEVEL);
		if(resource_type.equals(EntityAccessConstants.RES_TYPE_INVOICE)) {
			if(!CommonUtil.isSet(rec.getFrom_instn_id())
					&& PropertyImpl.isOperations(portalSession, request.getInstn_id())) {
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}else {
				rec.setFrom_instn_id(request.getInstn_id());
			}
			if(CommonUtil.isSet(rec.getFrom_entity_id())) {
				Uaut_Table uaut = UserUtil.getUserDetails(portalSession, rec.getFrom_instn_id(), rec.getFrom_entity_id());
				rec.setFrom_entity_fmt_id(uaut.getFmt_user_id());
			}else if(CommonUtil.isSet(rec.getFrom_entity_fmt_id())) {
				Uaut_Table uaut = UserUtil.getUserDetailsOnFMTID(portalSession, rec.getFrom_instn_id(), rec.getFrom_entity_fmt_id());
				rec.setFrom_entity_id(uaut.getUser_Id());
			}else {
				throw new PortalException(PortalException.USER_ID_MANDATORY);
			}
			
			if(!CommonUtil.isSet(rec.getTo_instn_id())
					&& PropertyImpl.isOperations(portalSession, request.getInstn_id())) {
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}else if (CommonUtil.isSet(rec.getTo_instn_id())){
				if(rec.getTo_instn_id().equalsIgnoreCase(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
					rec.setTo_instn_id(EntityAccessConstants.TO_ALL_ENTITY_ACCESS);
					if(CommonUtil.isSet(rec.getTo_entity_id()) && !rec.getTo_entity_id().equalsIgnoreCase(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
						throw new PortalException(PortalException.INVALID_PARTY_ID);
					}else {
						rec.setTo_entity_id(EntityAccessConstants.TO_ALL_ENTITY_ACCESS);
					}
					if(CommonUtil.isSet(rec.getTo_entity_fmt_id()) && !rec.getTo_entity_fmt_id().equalsIgnoreCase(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
						throw new PortalException(PortalException.INVALID_PARTY_CODE);
					}else {
						rec.setTo_entity_fmt_id(EntityAccessConstants.TO_ALL_ENTITY_ACCESS);
					}
				}else {
					PartyMaster pym = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, rec.getTo_instn_id());
					if(pym==null) {
						throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
					}
					if(pym.getParty_instn_id().equals(pym.getReln_merchant_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
					}
					if(CommonUtil.isSet(rec.getTo_entity_id()) && !rec.getTo_entity_id().equals(pym.getParty_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_ID);
					}else {
						rec.setTo_entity_id(pym.getParty_id());
					}
					if(CommonUtil.isSet(rec.getTo_entity_fmt_id()) && !rec.getTo_entity_fmt_id().equals(pym.getExt_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_CODE);
					}else {
						rec.setTo_entity_fmt_id(pym.getExt_id());
					}
				}
				
			}else if(CommonUtil.isSet(rec.getTo_entity_id())) {
				if(rec.getTo_entity_id().equalsIgnoreCase(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
					rec.setTo_entity_id(EntityAccessConstants.TO_ALL_ENTITY_ACCESS);
					if(CommonUtil.isSet(rec.getTo_instn_id()) && !rec.getTo_instn_id().equalsIgnoreCase(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
						throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
					}else {
						rec.setTo_instn_id(EntityAccessConstants.TO_ALL_ENTITY_ACCESS);
					}
					if(CommonUtil.isSet(rec.getTo_entity_fmt_id()) && !rec.getTo_entity_fmt_id().equalsIgnoreCase(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
						throw new PortalException(PortalException.INVALID_PARTY_CODE);
					}else {
						rec.setTo_entity_fmt_id(EntityAccessConstants.TO_ALL_ENTITY_ACCESS);
					}
				}else {
					PartyMaster pym = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, rec.getTo_entity_id());
					if(pym==null) {
						throw new PortalException(PortalException.INVALID_PARTY_ID);
					}
					if(pym.getParty_instn_id().equals(pym.getReln_merchant_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_ID);
					}
					if(CommonUtil.isSet(rec.getTo_instn_id()) && !rec.getTo_instn_id().equals(pym.getParty_instn_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
					}else {
						rec.setTo_instn_id(pym.getParty_instn_id());
					}
					if(CommonUtil.isSet(rec.getTo_entity_fmt_id()) && !rec.getTo_entity_fmt_id().equals(pym.getExt_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_CODE);
					}else {
						rec.setTo_entity_fmt_id(pym.getExt_id());
					}
				}
			}else if(CommonUtil.isSet(rec.getTo_entity_fmt_id())) {
				if(rec.getTo_entity_fmt_id().equalsIgnoreCase(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
					rec.setTo_entity_fmt_id(EntityAccessConstants.TO_ALL_ENTITY_ACCESS);
					if(CommonUtil.isSet(rec.getTo_instn_id()) && !rec.getTo_instn_id().equalsIgnoreCase(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
						throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
					}else {
						rec.setTo_instn_id(EntityAccessConstants.TO_ALL_ENTITY_ACCESS);
					}
					if(CommonUtil.isSet(rec.getTo_entity_id()) && !rec.getTo_entity_id().equalsIgnoreCase(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
						throw new PortalException(PortalException.INVALID_PARTY_ID);
					}else {
						rec.setTo_entity_id(EntityAccessConstants.TO_ALL_ENTITY_ACCESS);
					}
				}else {
					PartyMaster pym = PartyMasterUtil.fetchPartyDetailsOnRelnInstnandExtID(portalSession, request.getInstn_id(),
							rec.getTo_entity_fmt_id());
					if(pym==null) {
						throw new PortalException(PortalException.INVALID_PARTY_CODE);
					}
					if(pym.getParty_instn_id().equals(pym.getReln_merchant_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_CODE);
					}
					if(CommonUtil.isSet(rec.getTo_instn_id()) && !rec.getTo_instn_id().equals(pym.getParty_instn_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
					}else {
						rec.setTo_instn_id(pym.getParty_instn_id());
					}
					if(CommonUtil.isSet(rec.getTo_entity_id()) && !rec.getTo_entity_id().equals(pym.getParty_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_ID);
					}else {
						rec.setTo_entity_id(pym.getParty_id());
					}
				}
			}else {
				throw new PortalException(PortalException.INVALID_PARTY_CODE);
			}
			/*if(!InvoiceUtil.validateIfUserAllowedForThisAccess(portalSession, request, rec.getTo_instn_id(), 
					rec.getTo_entity_id(),null)){
				throw new PortalException(PortalException.USER_NOT_ALLOWED_FOR_THIS_ACTION);
			}*/
		}else {
			throw new PortalException(PortalException.INVALID_ENTITY_ACCESS_RESOURCE_TYPE);
		}

	}
	public static void validateEntityAddReq(PortalSession portalSession, CommonRequestDTO request,
			EntityMappingData rec, String resource_type) throws PortalException {
		commonEntityValidation(portalSession, request, rec, resource_type);
		EntityAccessTable eat =  EntityAccessTable.getEAT(portalSession, 
				resource_type, rec.getFrom_entity_id(), rec.getFrom_instn_id(), rec.getTo_entity_id(), 
				rec.getTo_instn_id(),rec.getAccess());
		if(eat!=null) {
			throw new PortalException(PortalException.ALREADY_MAPPED);
		}
		if(!rec.getTo_entity_id().equals(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
			EntityAccessTable allEat =  EntityAccessTable.getEAT(portalSession, 
					resource_type, rec.getFrom_entity_id(), rec.getFrom_instn_id(), EntityAccessConstants.TO_ALL_ENTITY_ACCESS, 
					EntityAccessConstants.TO_ALL_ENTITY_ACCESS,EntityAccessConstants.ACCESS_LVL_ALL);
			if(allEat!=null) {
				throw new PortalException(PortalException.ALREADY_MAPPED);
			}
		}
	}
	public static void validateActivateOrDisableEntityAccess(PortalSession portalSession, CommonRequestDTO request,
			EntityMappingData rec, String resource_type) throws PortalException {
		if(!CommonUtil.isSet(rec.getAction())) {
			throw new PortalException(PortalException.INVALID_ACTION);
		}else if(!rec.getAction().equalsIgnoreCase(EntityAccessConstants.ACTIVATE_ACTION) && 
				!rec.getAction().equalsIgnoreCase(EntityAccessConstants.DISABLE_ACTION)){
			throw new PortalException(PortalException.INVALID_ACTION);
		}
		commonEntityValidation(portalSession, request, rec, resource_type);
		EntityAccessTable eat =  EntityAccessTable.getEAT(portalSession, 
				resource_type, rec.getFrom_entity_id(), rec.getFrom_instn_id(), rec.getTo_entity_id(), 
				rec.getTo_instn_id(),rec.getAccess());
		if(eat==null) {
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
		}else if(eat.getDisable_flg().equals(EntityAccessConstants.ACTIVE_FLAG) && rec.getAction().equalsIgnoreCase(EntityAccessConstants.ACTIVATE_ACTION)) {
			throw new PortalException(PortalException.ALREADY_ACTIVE);
		}else if(eat.getDisable_flg().equals(EntityAccessConstants.DISABLED_FLAG) && rec.getAction().equalsIgnoreCase(EntityAccessConstants.DISABLE_ACTION)) {
			throw new PortalException(PortalException.ALREADY_DISABLED);
		}
	}
	
	public static void createEntity(PortalSession portalSession, CommonRequestDTO request,
			EntityMappingData rec, String resource_type) throws PortalException {
			EntityAccessTable eat =  EntityAccessTable.getEAT(portalSession, 
				resource_type, rec.getFrom_entity_id(), rec.getFrom_instn_id(), rec.getTo_entity_id(), 
				rec.getTo_instn_id(),rec.getAccess());
			if(eat!=null) {
				throw new PortalException(PortalException.ALREADY_MAPPED);
			}
			
			if(rec.getAccess().equals(EntityAccessConstants.ACCESS_LVL_ALL) && 
					rec.getTo_entity_id().equals(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
			SQLQuery query = (SQLQuery) portalSession.getCoreSession().createSQLQuery(" delete from EAT where "
						+ " from_entity_id = :from_entity_id "
						+ " and from_instn_id = :from_instn_id "
						+ " and resource_type = :resource_type ")
						.setParameter("from_entity_id", rec.getFrom_entity_id())
						.setParameter("from_instn_id", rec.getFrom_instn_id())
						.setParameter("resource_type", resource_type);
				Integer result = query.executeUpdate();
				log.debug("deleted records "+result.intValue());
			}
			eat =  new EntityAccessTable();
			eat.setFrom_entity_id(rec.getFrom_entity_id());
			eat.setFrom_instn_id(rec.getFrom_instn_id());
			eat.setTo_entity_id(rec.getTo_entity_id());
			eat.setTo_instn_id(rec.getTo_instn_id());
			eat.setResource_type(resource_type);
			eat.setAccess_level(rec.getAccess());
			String user = CommonUtil.getCurrentUser(request);
			eat.setDisable_flg(EntityAccessConstants.ACTIVE_FLAG);
			eat.setMod_count(0);
			eat.setCreated_by(user);
			eat.setCreated_at(new Date(System.currentTimeMillis()));
			eat.setLast_edited_by(user);
			eat.setLast_edited_at(new Date(System.currentTimeMillis()));
			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, eat, Constants.INSERT);
			
	}
	
	public static void activateOrDisableEntityAccess(PortalSession portalSession, CommonRequestDTO request,
			EntityMappingData rec, String resource_type) throws PortalException {
		EntityAccessTable eat =  EntityAccessTable.getEAT(portalSession, 
				resource_type, rec.getFrom_entity_id(), rec.getFrom_instn_id(), rec.getTo_entity_id(), 
				rec.getTo_instn_id(),rec.getAccess());
		if(eat==null) {
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
		}else if(eat.getDisable_flg().equals(EntityAccessConstants.ACTIVE_FLAG) && rec.getAction().equalsIgnoreCase(EntityAccessConstants.ACTIVATE_ACTION)) {
			throw new PortalException(PortalException.ALREADY_ACTIVE);
		}else if(eat.getDisable_flg().equals(EntityAccessConstants.DISABLED_FLAG) && rec.getAction().equalsIgnoreCase(EntityAccessConstants.DISABLE_ACTION)) {
			throw new PortalException(PortalException.ALREADY_DISABLED);
		}
		String user = CommonUtil.getCurrentUser(request);
		if(rec.getAction().equalsIgnoreCase(EntityAccessConstants.ACTIVATE_ACTION)) {
			eat.setDisable_flg(EntityAccessConstants.ACTIVE_FLAG);
			eat.setDisable_date(null);
		}else {
			eat.setDisable_flg(EntityAccessConstants.DISABLED_FLAG);
			eat.setDisable_date(CommonUtil.getCurrentDBDate(portalSession));
		}
		eat.setLast_edited_by(user);
		eat.setLast_edited_at(new Date(System.currentTimeMillis()));
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, eat, Constants.MODIFY);
	}

	public static boolean validateIfEntityAccessAvailable(PortalSession portalSession, String resType,
			String fromEntityId, String fromEntityInstnId, String toEntityId, String toEntityInstnId, 
			String accessLvl) {
		StringBuffer str = new StringBuffer();
		str.append(" select  count(*) as count FROM eat");
		str.append(" where from_entity_id = :from_entity_id ");
		str.append(" and from_instn_id = :from_instn_id ");
		str.append(" and RESOURCE_TYPE = :res_type ");
		str.append(" and ");
		str.append(" ( ");
		str.append(" 	(to_entity_id = :all_entity and to_instn_id = :all_entity ) ");  
		str.append(" 	or "); 
		str.append(" 	(  to_entity_id = :to_entity_id and  to_instn_id = :to_instn_id ) "); 
		str.append(" ) ");
		if(CommonUtil.isSet(accessLvl)) {
			str.append(" and (access_level = :all_access_level OR access_level = :access_level ) ");
		}else {
			str.append(" and access_level = :all_access_level ");
		}
		SQLQuery query = (SQLQuery) portalSession.getCoreSession().createSQLQuery(str.toString())
						.addScalar("count",StandardBasicTypes.BIG_INTEGER)
						.setParameter("from_entity_id", fromEntityId)
						.setParameter("from_instn_id", fromEntityInstnId)
						.setParameter("res_type", resType)
						.setParameter("all_entity", EntityAccessConstants.TO_ALL_ENTITY_ACCESS)
						.setParameter("to_entity_id", toEntityId)
						.setParameter("to_instn_id", toEntityInstnId)
						.setParameter("all_access_level", EntityAccessConstants.ACCESS_LVL_ALL);
		
		if(CommonUtil.isSet(accessLvl)) {
			query.setParameter("access_level", accessLvl);
		}
		log.debug("query "+query.toString());
		BigInteger result  = (BigInteger) query.uniqueResult();
		if(result.intValue()>0) {
			return true;
		}else {
			return false;
		}
	}
	
	
}
