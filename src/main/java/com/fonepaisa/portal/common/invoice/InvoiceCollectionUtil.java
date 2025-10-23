
package com.fonepaisa.portal.common.invoice;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.type.StandardBasicTypes;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.db.core.invoice.InvoiceAgentCollectionTable;
import com.fonepaisa.portal.dto.inquiry.invoice.ConsolidatedInstrCollectedSums;
import com.fonepaisa.portal.dto.inquiry.invoice.IndInvoiceCollectionData;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoiceAgentCollectionData;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoiceInstrCollectionData;
import com.fonepaisa.portal.exception.PortalException;
import com.sun.msv.verifier.jarv.Const;

public class InvoiceCollectionUtil {

	private static Logger log = Logger.getLogger(InvoiceCollectionUtil.class.getName());
	
	public static ArrayList<InvoiceInstrCollectionData> fetchCollectionInstrList(PortalSession portalSession,
			String agent_user_id,String agent_instn_id,String coll_ref,String from_date,String end_date) throws PortalException{
		
		StringBuffer whereClause = new StringBuffer();
		whereClause.append("  1=1 ");
		if(CommonUtil.isSet(coll_ref)) {
			whereClause.append(" and inv_ipi.coll_ref = :coll_ref ");
		}else {
			whereClause.append(" and inv_ipi.coll_status_flg = :coll_status_initated");
			if(CommonUtil.isSet(from_date)) {
				whereClause.append(" and inv_ipi.instr_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ");
			}
			if(CommonUtil.isSet(end_date)) {
				whereClause.append(" and inv_ipi.instr_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ");
			}
		}
		if(CommonUtil.isSet(agent_user_id)) {
			whereClause.append(" and inv_ipi.agent_user_id = :agent_user_id");	
		}
		if(CommonUtil.isSet(agent_instn_id)) {
			whereClause.append(" and inv_ipi.agent_instn_id = :agent_instn_id");	
		}
		
		StringBuffer sql_query = new StringBuffer();
		sql_query.append("  select "); 
		sql_query.append(" inv_ipi.instr_id as pmt_instr_id, ");
		sql_query.append(" inv_ipi.instr_date as pmt_instr_date, ");
		sql_query.append(" inv_ipi.orig_instr_amt as pmt_instr_orig_amt, ");
		sql_query.append(" inv_ipi.instr_amt as pmt_instr_amt, ");
		sql_query.append(" inv_ipi.dr_cr_ind as pmt_instr_dr_cr_ind, ");
		sql_query.append(" inv_ipi.instr_type as pmt_instr_type, ");
		sql_query.append(" inv_ipi.pymt_mode as pmt_mode, ");
		sql_query.append(" inv_ipi.seller_party_id as seller_party_id, ");
		sql_query.append(" inv_ipi.inv_instr_id as inv_instr_id,  ");
		sql_query.append(" inv_ipi.wallet_amt as wallet_amt, ");
		sql_query.append(" inv_ipi.addnl_info as addnl_info, ");
		sql_query.append(" inv_inih.total_instr_amt as total_inv_instr_amt, ");
		sql_query.append(" inv_inih.dr_cr_ind as total_inv_instr_amt_dr_cr_ind, ");
		sql_query.append(" inv_prtym.reln_merchant_id  as seller_instn_id, ");
		sql_query.append(" inv_prtym.party_id as buyer_party_id, ");
		sql_query.append(" inv_prtym.party_instn_id as buyer_instn_id,  ");
		sql_query.append(" inv_prtym.ext_id as buyer_ext_id, ");
		sql_query.append(" inv_prtym.name as buyer_name, ");
		sql_query.append(" inv_ini.instr_srl_num as inv_srl_num, ");
		sql_query.append(" inv_ini.inv_reference as inv_ref, ");
		sql_query.append(" inv_ini.instr_amt as inv_instr_amt, ");
		sql_query.append(" inv_ini.dr_cr_ind as inv_instr_amt_dr_cr_ind, ");
		sql_query.append(" inv_inv.inv_id as inv_id, ");
		sql_query.append(" inv_inv.inv_amt as inv_orig_amt, ");
		sql_query.append(" inv_inv.inv_date as inv_date ");
		sql_query.append(" from ");
		sql_query.append(" inv_ipi "); 
		sql_query.append(" inner join inv_inih ");
		sql_query.append(" on inv_ipi.inv_instr_id = inv_inih.instr_id ");
		sql_query.append(" inner join inv_prtym ");
		sql_query.append(" on inv_prtym.party_id = inv_inih.buyer_party_id "); 
		sql_query.append(" inner join inv_ini ");
		sql_query.append(" on inv_ipi.inv_instr_id = inv_ini.instr_id ");
		sql_query.append(" inner join inv_inv ");
		sql_query.append(" on inv_inv.inv_reference = inv_ini.inv_reference ");
		sql_query.append(" where ");
		sql_query.append(whereClause);
		sql_query.append(" order by inv_ipi.instr_id ");
		log.debug(" collection query "+sql_query.toString());
		
		SQLQuery qry = portalSession.getCoreSession().createSQLQuery(sql_query.toString())
				.addScalar("pmt_instr_id",StandardBasicTypes.STRING)
				.addScalar("pmt_instr_date",StandardBasicTypes.DATE)
				.addScalar("pmt_instr_orig_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("pmt_instr_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("pmt_instr_dr_cr_ind",StandardBasicTypes.CHARACTER)
				.addScalar("pmt_instr_type",StandardBasicTypes.STRING)
				.addScalar("pmt_mode",StandardBasicTypes.CHARACTER)
				.addScalar("seller_party_id",StandardBasicTypes.STRING)
				.addScalar("inv_instr_id",StandardBasicTypes.STRING)
				.addScalar("wallet_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("addnl_info",StandardBasicTypes.STRING)
				.addScalar("total_inv_instr_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("total_inv_instr_amt_dr_cr_ind",StandardBasicTypes.CHARACTER)
				.addScalar("seller_instn_id",StandardBasicTypes.STRING)
				.addScalar("buyer_party_id",StandardBasicTypes.STRING)
				.addScalar("buyer_instn_id",StandardBasicTypes.STRING)
				.addScalar("buyer_ext_id",StandardBasicTypes.STRING)
				.addScalar("buyer_name",StandardBasicTypes.STRING)
				.addScalar("inv_srl_num",StandardBasicTypes.STRING)
				.addScalar("inv_ref",StandardBasicTypes.STRING)
				.addScalar("inv_instr_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("inv_instr_amt_dr_cr_ind",StandardBasicTypes.CHARACTER)
				.addScalar("inv_id",StandardBasicTypes.STRING)
				.addScalar("inv_orig_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("inv_date",StandardBasicTypes.DATE);
		
		if(CommonUtil.isSet(coll_ref)) {
			qry.setParameter("coll_ref", coll_ref);
		}else {
			qry.setParameter("coll_status_initated", InvoiceConstants.COLL_STATUS_INITIATED);
			if(CommonUtil.isSet(from_date)) {
				qry.setParameter("from_date",from_date);
			}
			if(CommonUtil.isSet(end_date)) {
				qry.setParameter("end_date",end_date);
			}
		}
		if(CommonUtil.isSet(agent_user_id)) {
			qry.setParameter("agent_user_id",agent_user_id);
		}
		if(CommonUtil.isSet(agent_instn_id)) {
			qry.setParameter("agent_instn_id",agent_instn_id);
		}

		List<Object[]> resultSet = qry.list();
		
		if(resultSet == null || resultSet.isEmpty()) {
			return null;
		}else {
			Iterator<Object[]> itr = resultSet.iterator();
			HashMap<String, InvoiceInstrCollectionData> instrCollectionHashMap =  new HashMap<String, InvoiceInstrCollectionData>(); 
			while(itr.hasNext()) {
				Object[] row =  itr.next();
				String inv_istr_id = (String) row[0];
				if(CommonUtil.isSet(inv_istr_id)) {
					if(instrCollectionHashMap.containsKey(inv_istr_id)) {
						IndInvoiceCollectionData inv_data  = new IndInvoiceCollectionData();
						if(row[18]!=null){
							 inv_data.setInv_srl_num((String)row[18]);
						}
						if(row[19]!=null){
							 inv_data.setInv_ref((String)row[19]);
						}
						if(row[20]!=null){
							 inv_data.setInv_instr_amt((BigDecimal)row[20]);
						}
						if(row[21]!=null){
							 inv_data.setInv_instr_amt_dr_cr_ind((Character)row[21]);
						}
						if(row[22]!=null){
							 inv_data.setInv_id((String)row[22]);
						}
						if(row[23]!=null){
							 inv_data.setInv_orig_amt((BigDecimal)row[23]);
						}
						if(row[24]!=null){
							inv_data.setInv_date(CommonUtil.getFormattedDate((Date)row[24], Constants.DATE_TIME_FORMAT));
						}
						instrCollectionHashMap.get(inv_istr_id).getInv_data().add(inv_data);

					}else {
						InvoiceInstrCollectionData invInstrCollData =  new InvoiceInstrCollectionData();
						invInstrCollData.setPmt_instr_id(inv_istr_id);
						if(row[1]!=null){
							 invInstrCollData.setPmt_instr_date(CommonUtil.getFormattedDate((Date)row[1], Constants.DATE_TIME_FORMAT));
						}
						if(row[2]!=null){
							 invInstrCollData.setPmt_instr_orig_amt((BigDecimal)row[2]);
						}
						if(row[3]!=null){
							 invInstrCollData.setPmt_instr_amt((BigDecimal)row[3]);
						}
						if(row[4]!=null){
							 invInstrCollData.setPmt_instr_dr_cr_ind((Character)row[4]);
						}
						if(row[5]!=null){
							 invInstrCollData.setPmt_instr_type((String)row[5]);
						}
						if(row[6]!=null){
							 invInstrCollData.setPmt_mode((Character)row[6]);
						}
						if(row[7]!=null){
							 invInstrCollData.setSeller_party_id((String)row[7]);
						}
						if(row[8]!=null){
							 invInstrCollData.setInv_instr_id((String)row[8]);
						}
						if(row[9]!=null){
							 invInstrCollData.setWallet_amt((BigDecimal)row[9]);
						}
						if(row[10]!=null){
							 invInstrCollData.setAddnl_info((String)row[10]);
						}
						if(row[11]!=null){
							 invInstrCollData.setTotal_inv_instr_amt((BigDecimal)row[11]);
						}
						if(row[12]!=null){
							 invInstrCollData.setTotal_inv_instr_amt_dr_cr_ind((Character)row[12]);
						}
						if(row[13]!=null){
							 invInstrCollData.setSeller_instn_id((String)row[13]);
						}
						if(row[14]!=null){
							 invInstrCollData.setBuyer_party_id((String)row[14]);
						}
						if(row[15]!=null){
							 invInstrCollData.setBuyer_instn_id((String)row[15]);
						}
						if(row[16]!=null){
							 invInstrCollData.setBuyer_ext_id((String)row[16]);
						}
						if(row[17]!=null){
							 invInstrCollData.setBuyer_name((String)row[17]);
						}
						IndInvoiceCollectionData inv_data  = new IndInvoiceCollectionData();
						if(row[18]!=null){
							 inv_data.setInv_srl_num((String)row[18]);
						}
						if(row[19]!=null){
							 inv_data.setInv_ref((String)row[19]);
						}
						if(row[20]!=null){
							 inv_data.setInv_instr_amt((BigDecimal)row[20]);
						}
						if(row[21]!=null){
							 inv_data.setInv_instr_amt_dr_cr_ind((Character)row[21]);
						}
						if(row[22]!=null){
							 inv_data.setInv_id((String)row[22]);
						}
						if(row[23]!=null){
							 inv_data.setInv_orig_amt((BigDecimal)row[23]);
						}
						if(row[24]!=null){
							 inv_data.setInv_date(CommonUtil.getFormattedDate((Date)row[24], Constants.DATE_TIME_FORMAT));
						}
						invInstrCollData.getInv_data().add(inv_data);
						instrCollectionHashMap.put(inv_istr_id, invInstrCollData);
					}
				}else {
					throw new PortalException(PortalException.SYSTEM_ERROR);
				}
			}
			ArrayList<InvoiceInstrCollectionData> arrList =  new ArrayList<InvoiceInstrCollectionData>();
			Set<String> keySet = instrCollectionHashMap.keySet();
			Iterator<String> keyItr  = keySet.iterator();
			while(keyItr.hasNext()) {
				String key = keyItr.next();
				arrList.add(instrCollectionHashMap.get(key));
			}
			return arrList;
		}
	}
	
	public static ConsolidatedInstrCollectedSums fetchConsolidatedSums(PortalSession portalSession,
			String agent_user_id,String agent_instn_id,String coll_ref,String from_date,String end_date
			,ArrayList<String> pmt_instr_list) throws PortalException{
		StringBuffer whereClause = new StringBuffer();
		whereClause.append("  1=1 ");
		
		if(pmt_instr_list !=null && !pmt_instr_list.isEmpty()) {
			whereClause.append(" and inv_ipi.instr_id in (:pmt_instr_list) ");
		}
		if(CommonUtil.isSet(coll_ref)) {
			whereClause.append(" and inv_ipi.coll_ref = :coll_ref ");
		}else {
			whereClause.append(" and inv_ipi.coll_status_flg = :coll_status_initated");
			if(CommonUtil.isSet(from_date)) {
				whereClause.append(" and inv_ipi.instr_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ");
			}
			if(CommonUtil.isSet(end_date)) {
				whereClause.append(" and inv_ipi.instr_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ");
			}
		}
		if(CommonUtil.isSet(agent_user_id)) {
			whereClause.append(" and inv_ipi.agent_user_id = :agent_user_id");	
		}
		if(CommonUtil.isSet(agent_instn_id)) {
			whereClause.append(" and inv_ipi.agent_instn_id = :agent_instn_id");	
		}
		
		StringBuffer sql_query = new StringBuffer();
		sql_query.append(" SELECT ");
		sql_query.append(" sum((case when inv_ipi.instr_type ='OSS' and inv_ipi.pymt_mode='S' ");
		sql_query.append(" then inv_ipi.orig_instr_amt else 0 end)) as cash,  ");
		sql_query.append(" sum((case when inv_ipi.instr_type ='OSS' and inv_ipi.pymt_mode='Q' ");
		sql_query.append(" then inv_ipi.orig_instr_amt else 0 end)) cheque,  ");
		sql_query.append(" sum((case when inv_ipi.instr_type ='FP' and inv_ipi.pymt_mode='P' ");
		sql_query.append(" then inv_ipi.orig_instr_amt when inv_ipi.instr_type ='FP' and ");
		sql_query.append(" inv_ipi.pymt_mode='Z' then inv_ipi.orig_instr_amt  else 0 end)) pg_pmts, ");
		sql_query.append(" sum((case when inv_ipi.instr_type ='FP' and inv_ipi.pymt_mode='W' then ");
		sql_query.append(" inv_ipi.orig_instr_amt else inv_ipi.wallet_amt end)) account_pmts, ");
		sql_query.append(" sum(inv_ipi.orig_instr_amt+inv_ipi.wallet_amt) total_pymt_instr_amt, ");
		sql_query.append(" sum(inv_inih.total_instr_amt) total_instr_amt, ");
		sql_query.append(" count(*) as count ");
		sql_query.append(" from inv_ipi  ");
		sql_query.append(" inner join inv_inih "); 
		sql_query.append(" on inv_ipi.inv_instr_id = inv_inih.instr_id where ");
		sql_query.append(whereClause);
		SQLQuery qry = portalSession.getCoreSession().createSQLQuery(sql_query.toString())
				.addScalar("cash",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("cheque",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("pg_pmts",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("account_pmts",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("total_pymt_instr_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("total_instr_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("count",StandardBasicTypes.BIG_INTEGER);
		
		if(pmt_instr_list !=null && !pmt_instr_list.isEmpty()) {
			qry.setParameterList("pmt_instr_list", pmt_instr_list);
		}
		if(CommonUtil.isSet(coll_ref)) {
			qry.setParameter("coll_ref", coll_ref);
			whereClause.append(" and inv_ipi.coll_ref = :coll_ref ");
		}else {
			qry.setParameter("coll_status_initated", InvoiceConstants.COLL_STATUS_INITIATED);
			if(CommonUtil.isSet(from_date)) {
				qry.setParameter("from_date",from_date);
			}
			if(CommonUtil.isSet(end_date)) {
				qry.setParameter("end_date",end_date);
			}
		}
		if(CommonUtil.isSet(agent_user_id)) {
			qry.setParameter("agent_user_id",agent_user_id);
		}
		if(CommonUtil.isSet(agent_instn_id)) {
			qry.setParameter("agent_instn_id",agent_instn_id);
		}

		Object[] resultSet = (Object[]) qry.uniqueResult();
		ConsolidatedInstrCollectedSums cons_sum = new ConsolidatedInstrCollectedSums();
		if(resultSet!=null) {
			if(resultSet[0] != null) {
				cons_sum.setTotal_cash_amt((BigDecimal) resultSet[0]);
			}
			if(resultSet[1] != null) {
				cons_sum.setTotal_cheque_amt((BigDecimal) resultSet[1]);
			}
			if(resultSet[2] != null) {
				cons_sum.setTotal_pg_amt((BigDecimal) resultSet[2]);
			}
			if(resultSet[3] != null) {
				cons_sum.setTotal_account_amt((BigDecimal) resultSet[3]);
			}
			if(resultSet[4] != null) {
				cons_sum.setTotal_pymt_instr_amt((BigDecimal) resultSet[4]);
			}
			if(resultSet[5] != null) {
				cons_sum.setTotal_inv_instr_amt((BigDecimal) resultSet[5]);
			}
			if(resultSet[6]!=null) {
				cons_sum.setPymt_instr_count((BigInteger) resultSet[6]);
			}
		}
		return cons_sum;
	}

	public static ArrayList<InvoiceAgentCollectionTable> fetchAgentCollectionInstrList(PortalSession portalSession, 
			String agent_user_id, String instn_id,String coll_ref, String from_date, String end_date,
			String status_flg,String last_index,Integer max_records) {

		StringBuffer whereClause = new StringBuffer();
		whereClause.append("  1=1 ");
		if(CommonUtil.isSet(coll_ref)) {
			whereClause.append(" and coll_ref = :coll_ref ");
		}
		if(CommonUtil.isSet(from_date)) {
			whereClause.append(" and submission_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ");
		}
		if(CommonUtil.isSet(end_date)) {
			whereClause.append(" and submission_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ");
		}
		if(CommonUtil.isSet(agent_user_id)) {
			whereClause.append(" and agent_user_id = :agent_user_id");	
		}
		if(CommonUtil.isSet(instn_id)) {
			whereClause.append(" and agent_instn_id = :instn_id");	
		}
		if(CommonUtil.isSet(status_flg)) {
			whereClause.append(" and status_flg = :status_flg");	
		}
		if(CommonUtil.isSet(last_index)) {
			whereClause.append(" coll_ref < :last_index"); 
		}
		Query qry = portalSession.getCoreSession().createQuery(" from InvoiceAgentCollectionTable where "
				+whereClause.toString()
				+" order by submission_date desc ");

		if(CommonUtil.isSet(coll_ref)) {
			qry.setParameter("coll_ref", coll_ref);
		}
		if(CommonUtil.isSet(from_date)) {
			qry.setParameter("from_date",from_date);
		}
		if(CommonUtil.isSet(end_date)) {
			qry.setParameter("end_date",end_date);
		}
		if(CommonUtil.isSet(agent_user_id)) {
			qry.setParameter("agent_user_id",agent_user_id);
		}
		if(CommonUtil.isSet(instn_id)) {
			qry.setParameter("instn_id",instn_id);
		}
		if(CommonUtil.isSet(status_flg)) {
			qry.setParameter("status_flg",status_flg.charAt(0));
		}
		if(CommonUtil.isSet(last_index)) {
			qry.setParameter("last_index",last_index); 
		}
		if(max_records !=null) {
			qry.setMaxResults(max_records);
		}
		List<InvoiceAgentCollectionTable> resultList = qry.list();
		
		if(resultList ==  null || resultList.isEmpty()) {
			return null;
		}else {
			return (ArrayList<InvoiceAgentCollectionTable>) resultList;
		}
	}
	
	public static ArrayList<InvoiceAgentCollectionData> mapData(PortalSession portalSession, 
			ArrayList<InvoiceAgentCollectionTable> resList){
		ArrayList<InvoiceAgentCollectionData> mappedList = new ArrayList<InvoiceAgentCollectionData>();
		Iterator<InvoiceAgentCollectionTable> itr  = resList.iterator();
		while(itr.hasNext()) {
			InvoiceAgentCollectionTable invAgentColl = itr.next();
			InvoiceAgentCollectionData collData = new InvoiceAgentCollectionData(); 
			if(CommonUtil.isSet(invAgentColl.getColl_ref())){
				collData.setColl_ref(invAgentColl.getColl_ref());
			}
			if(invAgentColl.getCash_amt_collected() != null) {
				collData.setCash_amt_collected(invAgentColl.getCash_amt_collected());
			}
			if(invAgentColl.getCash_amt_tobe_collected() != null) {
				collData.setCash_amt_tobe_collected(invAgentColl.getCash_amt_tobe_collected());
			}
			if(invAgentColl.getCash_amt_verified() != null) {
				collData.setCash_amt_verified(invAgentColl.getCash_amt_verified());
			}
			if(invAgentColl.getChq_amt() != null) {
				collData.setChq_amt(invAgentColl.getChq_amt());
			}
			if(invAgentColl.getPg_amt() != null) {
				collData.setPg_amt(invAgentColl.getPg_amt());
			}
			if(invAgentColl.getAccount_amt() != null) {
				collData.setAccount_amt(invAgentColl.getAccount_amt());
			}
			if(CommonUtil.isSet(invAgentColl.getCash_deno_submitted())){
				collData.setCash_deno_submitted(invAgentColl.getCash_deno_submitted());
			}
			if(CommonUtil.isSet(invAgentColl.getCash_deno_verified())){
				collData.setCash_deno_verified(invAgentColl.getCash_deno_verified());
			}
			if(CommonUtil.isSet(invAgentColl.getAgent_instn_id())){
				collData.setAgent_instn_id(invAgentColl.getAgent_instn_id());
			}
			if(CommonUtil.isSet(invAgentColl.getAgent_user_id())){
				collData.setAgent_user_id(invAgentColl.getAgent_user_id());
				if(CommonUtil.isSet(invAgentColl.getAgent_instn_id())){
					try {
						Uaut_Table uaut = UserUtil.getUserDetails(portalSession,
								invAgentColl.getAgent_instn_id(), invAgentColl.getAgent_user_id());
						collData.setAgent_fmt_id(uaut.getFmt_user_id());
						collData.setAgent_name(uaut.getUser_first_name());
					}catch(PortalException e) {
						log.error(LoggerUtil.getStackTrace(e));
					}
				}
			}
			if(invAgentColl.getStatus_flg() != null) {
				collData.setStatus_flg(invAgentColl.getStatus_flg());
			}
			if(invAgentColl.getSubmission_date() != null) {
				collData.setSubmission_date(CommonUtil.convertDateToformat(invAgentColl.getSubmission_date(), Constants.DATE_REQ_FORMAT));
			}
			if(invAgentColl.getVerification_date() != null) {
				collData.setVerification_date(CommonUtil.convertDateToformat(invAgentColl.getVerification_date(), Constants.DATE_REQ_FORMAT));
			}
			if(CommonUtil.isSet(invAgentColl.getVer_instn_id())){
				collData.setVer_instn_id(invAgentColl.getVer_instn_id());
			}
			if(CommonUtil.isSet(invAgentColl.getVer_user_id())){
				collData.setVer_user_id(invAgentColl.getVer_user_id());
				if(CommonUtil.isSet(invAgentColl.getVer_instn_id())){
					try {
						Uaut_Table uaut = UserUtil.getUserDetails(portalSession,
								invAgentColl.getVer_instn_id(), invAgentColl.getVer_user_id());
						collData.setVer_fmt_id(uaut.getFmt_user_id());
						collData.setVer_name(uaut.getUser_first_name());
					}catch(PortalException e) {
						log.error(LoggerUtil.getStackTrace(e));
					}
				}

			}
			if(CommonUtil.isSet(invAgentColl.getSubmission_remarks())){
				collData.setSubmission_remarks(invAgentColl.getSubmission_remarks());
			}
			if(CommonUtil.isSet(invAgentColl.getVer_remarks())){
				collData.setVer_remarks(invAgentColl.getVer_remarks());
			}
			if(invAgentColl.getMod_count() !=null) {
				collData.setMod_count(invAgentColl.getMod_count());
			}
			if(CommonUtil.isSet(invAgentColl.getCreated_by())){
				collData.setCreated_by(invAgentColl.getCreated_by());
			}
			if(invAgentColl.getCreated_at()!=null) {
				collData.setCreated_at(CommonUtil.convertDateToformat(invAgentColl.getCreated_at(), Constants.DATE_REQ_FORMAT));
			}
			if(CommonUtil.isSet(invAgentColl.getLast_edited_by())){
				collData.setLast_edited_by(invAgentColl.getLast_edited_by());
			}
			if(invAgentColl.getLast_edited_at()!=null) {
				collData.setLast_edited_at(CommonUtil.convertDateToformat(invAgentColl.getLast_edited_at(), Constants.DATE_REQ_FORMAT));
			}
			mappedList.add(collData);	
		}
		return mappedList;
		
	}
	
}
