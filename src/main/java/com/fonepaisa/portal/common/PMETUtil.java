package com.fonepaisa.portal.common;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.hibernate.Query;
import org.hibernate.type.StandardBasicTypes;

import com.fonepaisa.portal.dto.inquiry.MerchatTranVolumeData;


public class PMETUtil {

	  public static String fetchPayoutCount(String payout_reference,PortalSession portalSession){
		    Query query = portalSession.getCoreSession().createQuery("select count(1) from Payment_Merchant_Table"
		            + " where PAYOUT_REFERENCE = :payout_ref")
		            .setParameter("payout_ref", payout_reference);
		    List<Long> pmetDet =  query.list();
		    Long count = null;
		    count = pmetDet.get(0);
		    return Long.toString(count);
		}
	  
	  //TO be modified to handle credit and debit credit indicator
	  public static BigDecimal fetchPendingPaymentsUnderMerch(PortalSession portalSession,
				String instnId){
			Query query =  (Query) portalSession.getCoreSession().createSQLQuery(" select "
					+ " nvl(sum(case dr_cr_ind when 'C' then merchant_payout_amt when 'D' then -merchant_payout_amt end),0) "
					+ " as pend_bal from pmet inner join mat on pmet.merchant_id=mat.merchant_id "
					+" where mat.instn_id = :instn_id and pmet.payout_flg in ('C','U')")
					.addScalar("pend_bal",StandardBasicTypes.BIG_DECIMAL);
			query.setParameter("instn_id", instnId);
			BigDecimal pendingBalance = (BigDecimal) query.uniqueResult();
			return pendingBalance;
		}
	  
	  public static ArrayList<MerchatTranVolumeData> fetchPaymentVolumeDataForDateRange(PortalSession portalSession,
				String merchIdList,String fromDate,String endDate){
			Query query =  (Query) portalSession.getCoreSession().createSQLQuery(" select "
					+ " nvl(sum(case dr_cr_ind when 'C' then invoice_amt when 'D' then -invoice_amt end),0) as pay_amt,"
					+ " nvl(count(1),0) as count , merchant_id as merch_id, nvl(sum(tdr),0) as tot_tdr ,nvl(sum(tax_amt),0) as tot_tax"
					+ " from  pmet "
					+ " where payment_date >= TO_DATE(:fromdate,'YYYY-MM-DD HH24:MI:SS')  and payment_date <= TO_DATE(:endDate,'YYYY-MM-DD HH24:MI:SS') "
					+ " and merchant_id in (:merchList) group by merchant_id")
					.addScalar("pay_amt",StandardBasicTypes.BIG_DECIMAL)
					.addScalar("count",StandardBasicTypes.BIG_INTEGER)
					.addScalar("merch_id",StandardBasicTypes.STRING)
					.addScalar("tot_tdr",StandardBasicTypes.BIG_DECIMAL)
					.addScalar("tot_tax",StandardBasicTypes.BIG_DECIMAL)
					.setParameter("fromdate", fromDate)
					.setParameter("endDate", endDate)
					.setParameterList("merchList",merchIdList.split(Pattern.quote(Constants.COMMA_DELIMITER)));
			List<Object[]> resList =  query.list();
		    ArrayList<MerchatTranVolumeData> merchTranVolData = new ArrayList<MerchatTranVolumeData>(); 
		    for(Object[] row :resList) {
		    	MerchatTranVolumeData merchTranVolObj = new MerchatTranVolumeData();
		    	if(row[0]!=null) {
		    		merchTranVolObj.setSum((BigDecimal) row[0]);
		    	}
		    	if(row[1]!=null) {
		    		merchTranVolObj.setCount((BigInteger) row[1]);
		    	}
		    	if(row[2]!=null) {
		    		merchTranVolObj.setMerchant_id((String) row[2]);
		    	}
		    	if(row[3]!=null) {
		    		merchTranVolObj.setTdr_sum((BigDecimal) row[3]);
		    	}
		    	if(row[4]!=null) {
		    		merchTranVolObj.setTax_sum((BigDecimal) row[4]);
		    	}
		    	merchTranVolObj.setProduct_id(Constants.PG_PRODUCT_ID);
		    	merchTranVolData.add(merchTranVolObj);
		    }
		    return merchTranVolData;
	  }

}
