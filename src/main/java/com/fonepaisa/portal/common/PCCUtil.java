package com.fonepaisa.portal.common;

import java.math.BigDecimal;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.hibernate.SQLQuery;
import org.hibernate.type.StandardBasicTypes;

import com.fonepaisa.portal.db.core.PCC;
import com.fonepaisa.portal.dto.inquiry.ConsolidatedPCCData;
import com.fonepaisa.portal.dto.inquiry.PCCData;
import com.fonepaisa.portal.exception.PortalException;

public class PCCUtil {

	@SuppressWarnings("unchecked")
	public static ArrayList<ConsolidatedPCCData> fetchConsolidatedPaymentChargeCalc(PortalSession portalSession,String pg_id,String epg_id,
			String from_date,String end_date,boolean consolidate_on_epg,Integer max_records, String last_index) throws PortalException {
		StringBuffer whereClause = new StringBuffer();
		whereClause.append(" 1=1 ");
		if(CommonUtil.isSet(from_date)) {
			whereClause.append(" and PCC.excp_payment_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ");
		}
		if(CommonUtil.isSet(end_date)) {
			whereClause.append( " and PCC.excp_payment_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ");
		}
		if(CommonUtil.isSet(pg_id)) {
			whereClause.append( " and PCC.pg_id = :pg_id ");
		}
		if(CommonUtil.isSet(epg_id)) {
			whereClause.append( " and EPGM.epg_id = :epg_id ");
		}
		if(CommonUtil.isSet(last_index)) {
			if(consolidate_on_epg) {
				whereClause.append( " and  TO_CHAR(PCC.excp_payment_date,'YYYYMMDDHH24MISS')||EPGM.epg_id||EPGM.epg_name < :last_index ");
			}else {
				whereClause.append( " and  TO_CHAR(PCC.excp_payment_date,'YYYYMMDDHH24MISS')||PCC.pg_id||EPGM.epg_name < :last_index ");
			}
		}
		
		
		StringBuffer sqlQuery = new StringBuffer();
		
		sqlQuery.append("select ");
		sqlQuery.append(" nvl(sum(CASE WHEN PCC.dr_cr_ind = 'C' THEN PCC.merchant_payout_amt*1 else PCC.merchant_payout_amt*-1 END),0) as merch_payout_amt, ");
		sqlQuery.append(" nvl(sum(CASE WHEN PCC.dr_cr_ind = 'C' THEN PCC.invoice_amt*1 else PCC.invoice_amt*-1 END),0) as invoice_amt, ");
		sqlQuery.append(" nvl(sum(PCC.tdr),0) as tdr, ");
		sqlQuery.append(" nvl(sum(PCC.tax_amt),0) as tax_amt, ");
		sqlQuery.append(" nvl(sum(PCC.FEE_AMT),0) as fee, ");
		sqlQuery.append(" nvl(sum(PCC.fee_tax),0) as fee_tax, ");
		sqlQuery.append(" nvl(sum(CASE WHEN PCC.dr_cr_ind = 'C' THEN PCC.tran_amt*1 else PCC.tran_amt*-1 END),0) as tran_amt, ");
		sqlQuery.append(" nvl(sum(PCC.chrg_amt),0) as chrg_amt, ");
		sqlQuery.append(" nvl(sum(PCC.chrg_tax_amt),0) as chrg_tax_amt, ");
		sqlQuery.append(" nvl(sum(CASE WHEN PCC.dr_cr_ind = 'C' THEN PCC.expected_amt*1 else PCC.expected_amt*-1 END),0) as expected_amt, ");
		sqlQuery.append(" excp_payment_date as excp_payment_date,");
		sqlQuery.append(" epgm.epg_name as epg_name ,");
		String groupByClause ="";
		if(consolidate_on_epg) {
			groupByClause = " PCC.excp_payment_date,EPGM.epg_id,EPGM.epg_name ";
			sqlQuery.append(" TO_CHAR(PCC.excp_payment_date,'YYYYMMDDHH24MISS')||EPGM.epg_id||EPGM.epg_name as key, ");
			sqlQuery.append(" EPGM.epg_id as consolidated_id ");
		}else {
			groupByClause = " PCC.excp_payment_date,PCC.pg_id,EPGM.epg_name ";
			sqlQuery.append(" TO_CHAR(PCC.excp_payment_date,'YYYYMMDDHH24MISS')||PCC.pg_id||EPGM.epg_name as key, ");
			sqlQuery.append(" PCC.PG_ID as consolidated_id ");
		}
		sqlQuery.append(" from PCC left outer join EPGM on PCC.PG_ID = EPGM.PG_ID where ");
		sqlQuery.append(whereClause.toString()+" and PCC.chrg_event_id = :chrg_event_id group by ");
		sqlQuery.append(groupByClause);
		sqlQuery.append("order by key desc ");
		SQLQuery query = (SQLQuery) portalSession.getCoreSession().createSQLQuery(sqlQuery.toString())
				.addScalar("merch_payout_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("invoice_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("tdr",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("tax_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("fee",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("fee_tax",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("tran_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("chrg_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("chrg_tax_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("expected_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("excp_payment_date",StandardBasicTypes.DATE)
			    .addScalar("epg_name",StandardBasicTypes.STRING)
			    .addScalar("key",StandardBasicTypes.STRING)
			    .addScalar("consolidated_id",StandardBasicTypes.STRING)
			    .setParameter("chrg_event_id", Constants.PG_COST_CHARGE_EVENT_ID);
		if(CommonUtil.isSet(from_date)) {
			query.setParameter("from_date", from_date);
		}
		if(CommonUtil.isSet(end_date)) {
			query.setParameter("end_date", end_date);
		}
		if(CommonUtil.isSet(pg_id)) {
			query.setParameter("pg_id", pg_id);
		}
		if(CommonUtil.isSet(epg_id)) {
			query.setParameter("epg_id", epg_id);
		}
		if(CommonUtil.isSet(last_index)) {
			query.setParameter("last_index", last_index);
		}
		if(max_records!=null) {
			query.setMaxResults(max_records);
		}
		List<Object[]> resultList = query.list();
		if(resultList!=null && resultList.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}else {
			ArrayList<ConsolidatedPCCData> mappedList =  new ArrayList<ConsolidatedPCCData>();
			Iterator<Object[]> itr = resultList.iterator();
			SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_REQ_FORMAT);
			while(itr.hasNext()) {
				Object[] row  = itr.next();
				ConsolidatedPCCData consData = new ConsolidatedPCCData();
				consData.setChrg_event_id(Constants.PG_COST_CHARGE_EVENT_ID);
				consData.setMerchant_payout_amt(((BigDecimal) row[0]).doubleValue());
				consData.setInvoice_amt(((BigDecimal) row[1]).doubleValue());
				consData.setTdr(((BigDecimal) row[2]).doubleValue());
				consData.setTax_amt(((BigDecimal) row[3]).doubleValue());
				consData.setFee(((BigDecimal) row[4]).doubleValue());
				consData.setFee_tax(((BigDecimal) row[5]).doubleValue());
				consData.setTran_amt(((BigDecimal) row[6]).doubleValue());
				consData.setChrg_amt(((BigDecimal) row[7]).doubleValue());
				consData.setChrg_tax_amt(((BigDecimal) row[8]).doubleValue());
				consData.setExpected_amt(((BigDecimal) row[9]).doubleValue());
				if(row[10]!=null) {
					Date expPayDate = (Date) row[10];
					consData.setExcp_payment_date(sdf.format(expPayDate));
				}
				if(CommonUtil.isSet((String) row[11])) {
					consData.setEpg_name((String) row[11]);
				}
				if(CommonUtil.isSet((String) row[12])) {
					consData.setKey((String) row[12]);
				}
				if(CommonUtil.isSet((String) row[13])) {
					consData.setConsolidated_id((String) row[13]);
				}
				mappedList.add(consData);
			}
			return mappedList;
		}
	}

	@SuppressWarnings("unchecked")
	public static ArrayList<PCCData> fetchIndividualPaymentChargeCalc(PortalSession portalSession,String pg_id,String epg_id,
			String from_date,String end_date,Integer max_records, String last_index) throws PortalException {
		StringBuffer whereClause = new StringBuffer();
		whereClause.append(" 1=1 ");
		if(CommonUtil.isSet(from_date)) {
			whereClause.append(" and PCC.excp_payment_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ");
		}
		if(CommonUtil.isSet(end_date)) {
			whereClause.append( " and PCC.excp_payment_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ");
		}
		if(CommonUtil.isSet(pg_id)) {
			whereClause.append( " and PCC.pg_id = :pg_id ");
		}
		if(CommonUtil.isSet(epg_id)) {
			whereClause.append( " and EPGM.epg_id = :epg_id ");
		}
		if(CommonUtil.isSet(last_index)) {
			whereClause.append( " and  TO_CHAR(PCC.payment_date,'YYYYMMDDHH24MISS')||PCC.payment_reference < :last_index ");
		}
		StringBuffer sqlQuery = new StringBuffer();
		sqlQuery.append("select PCC.* , TO_CHAR(PCC.payment_date,'YYYYMMDDHH24MISS')||PCC.payment_reference as key");
		sqlQuery.append(" ,EPGM.epg_id as epg_id from PCC left outer join EPGM on PCC.PG_ID = EPGM.PG_ID where ");
		sqlQuery.append(whereClause.toString()+" and chrg_event_id = :chrg_event_id ");
		sqlQuery.append("order by TO_CHAR(PCC.payment_date,'YYYYMMDDHH24MISS')||PCC.payment_reference  desc ");
		SQLQuery query = (SQLQuery) portalSession.getCoreSession().createSQLQuery(sqlQuery.toString())
				.addEntity("PCC",PCC.class)
				.addScalar("key", StandardBasicTypes.STRING)
				.addScalar("epg_id", StandardBasicTypes.STRING)
			    .setParameter("chrg_event_id", Constants.PG_COST_CHARGE_EVENT_ID);
		if(CommonUtil.isSet(from_date)) {
			query.setParameter("from_date", from_date);
		}
		if(CommonUtil.isSet(end_date)) {
			query.setParameter("end_date", end_date);
		}
		if(CommonUtil.isSet(pg_id)) {
			query.setParameter("pg_id", pg_id);
		}
		if(CommonUtil.isSet(epg_id)) {
			query.setParameter("epg_id", epg_id);
		}
		if(CommonUtil.isSet(last_index)) {
			query.setParameter("last_index", last_index);
		}
		if(max_records!=null) {
			query.setMaxResults(max_records);
		}
		List<Object[]> resultList = query.list();
		if(resultList!=null && resultList.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}else {
			ArrayList<PCCData> mappedList =  new ArrayList<PCCData>();
			Iterator<Object[]> itr = resultList.iterator();
			SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_REQ_FORMAT);
			while(itr.hasNext()) {
				Object[] row  = itr.next();
				PCCData consData = new PCCData();
				PCC pcc = (PCC) row[0];
				
				if(row[1]!=null) {
					consData.setKey((String) row[1]);
				}
				if(row[2]!=null) {
					consData.setEpg_id((String) row[2]);
				}
				if(CommonUtil.isSet(pcc.getPayment_reference())){
					consData.setPayment_reference(pcc.getPayment_reference());
				}
				if(CommonUtil.isSet(pcc.getSrl_num())){
					consData.setSrl_num(pcc.getSrl_num());
				}
				if(CommonUtil.isSet(pcc.getChrg_event_id())){
					consData.setChrg_event_id(pcc.getChrg_event_id());
				}
				if(pcc.getPayment_date()!=null){
					consData.setPayment_date(sdf.format(pcc.getPayment_date()));
				}
				if(pcc.getMerchant_payout_amt()!=null){
					consData.setMerchant_payout_amt(pcc.getMerchant_payout_amt());
				}
				if(pcc.getDr_cr_ind()!=null){
					consData.setDr_cr_ind(pcc.getDr_cr_ind());
				}
				if(pcc.getInvoice_amt()!=null){
					consData.setInvoice_amt(pcc.getInvoice_amt());
				}
				if(pcc.getTdr()!=null){
					consData.setTdr(pcc.getTdr());
				}
				if(pcc.getTax_amt()!=null){
					consData.setTax_amt(pcc.getTax_amt());
				}
				if(pcc.getFee_amt()!=null){
					consData.setFee(pcc.getFee_amt());
				}
				if(pcc.getFee_tax()!=null){
					consData.setFee_tax(pcc.getFee_tax());
				}
				if(CommonUtil.isSet(pcc.getPg_id())){
					consData.setPg_id(pcc.getPg_id());
				}
				if(CommonUtil.isSet(pcc.getPg_payment_reference())){
					consData.setPg_payment_reference(pcc.getPg_payment_reference());
				}
				if(pcc.getTran_amt()!=null){
					consData.setTran_amt(pcc.getTran_amt());
				}
				if(pcc.getChrg_amt()!=null){
					consData.setChrg_amt(pcc.getChrg_amt());
				}
				if(pcc.getChrg_tax_amt()!=null){
					consData.setChrg_tax_amt(pcc.getChrg_tax_amt());
				}
				if(pcc.getExpected_amt()!=null){
					consData.setExpected_amt(pcc.getExpected_amt());
				}
				if(CommonUtil.isSet(pcc.getCalc_src())){
					consData.setCalc_src(pcc.getCalc_src());
				}
				if(CommonUtil.isSet(pcc.getMerchant_id())){
					consData.setMerchant_id(pcc.getMerchant_id());
					consData.setMerchant_name(CommonUtil.getMerchant_Name(pcc.getMerchant_id()));
				}
				if(pcc.getExcp_payment_date()!=null){
					consData.setExcp_payment_date(sdf.format(pcc.getExcp_payment_date()));
				}
				if(pcc.getCreated_at()!=null){
					consData.setCreated_at(sdf.format(pcc.getCreated_at()));
				}
				if(CommonUtil.isSet(pcc.getCreated_by())){
					consData.setCreated_by(pcc.getCreated_by());
				}
				if(pcc.getLast_edited_at()!=null){
					consData.setLast_edited_at(sdf.format(pcc.getLast_edited_at()));
				}
				if(CommonUtil.isSet(pcc.getLast_edited_by())){
					consData.setLast_edited_by(pcc.getLast_edited_by());
				}
				mappedList.add(consData);
			}
			return mappedList;
		}
	}
}
