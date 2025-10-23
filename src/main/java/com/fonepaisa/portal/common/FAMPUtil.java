package com.fonepaisa.portal.common;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.hibernate.Query;
import org.hibernate.type.StandardBasicTypes;

import com.fonepaisa.portal.dto.inquiry.MerchatTranVolumeData;


public class FAMPUtil {

	  public static ArrayList<MerchatTranVolumeData> fetchVolumeForPeriodRange(PortalSession portalSession,Long fromPeriod,Long endPeriod,
			  String productId,String merchIdList){
		    String whereClause = "1=1";
		    if(CommonUtil.isSet(productId)) {
		    	whereClause += " and product = :product";
		    }
		    if(CommonUtil.isSet(merchIdList)) {
		    	whereClause += " and merchant_id in (:merch_list)";
		    }
		    if(fromPeriod!=null) {
		    	whereClause += " and period_id >= :from_period ";
		    }
		    if(endPeriod!=null) {
		    	whereClause += " and period_id <= :end_period ";
		    }
		    Query query = portalSession.getWarehouseSession().createSQLQuery("select nvl(sum(INVOICE_AMT),0) as sum"
		    		+ " , nvl(count(tran_count),0) as count ,merchant_id as merch_id , product as product, nvl(sum(tdr),0) as tot_tdr ,nvl(sum(tax_amt),0) as tot_tax "
		    		+ " from famp where "+whereClause+" group by merchant_id,product")
		    		.addScalar("sum",StandardBasicTypes.BIG_DECIMAL)
		    		.addScalar("count",StandardBasicTypes.BIG_INTEGER)
		    		.addScalar("merch_id",StandardBasicTypes.STRING)
		    		.addScalar("product",StandardBasicTypes.STRING)
					.addScalar("tot_tdr",StandardBasicTypes.BIG_DECIMAL)
					.addScalar("tot_tax",StandardBasicTypes.BIG_DECIMAL);
		    if(CommonUtil.isSet(productId)) {
		    	query.setParameter("product", productId);
		    }
		    if(CommonUtil.isSet(merchIdList)) {
		    	String[] merchList = merchIdList.split(Pattern.quote(Constants.COMMA_DELIMITER));
		    	query.setParameterList("merch_list",merchList);
		    }
		    if(fromPeriod!=null) {
		    	query.setParameter("from_period", fromPeriod);
		    }
		    if(endPeriod!=null) {
		    	query.setParameter("end_period", endPeriod);
		    }
            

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
		    		merchTranVolObj.setProduct_id((String) row[3]);
		    	}
		    	if(row[4]!=null) {
		    		merchTranVolObj.setTdr_sum((BigDecimal) row[4]);
		    	}
		    	if(row[5]!=null) {
		    		merchTranVolObj.setTax_sum((BigDecimal) row[5]);
		    	}
		    	merchTranVolData.add(merchTranVolObj);
		    }
		    return merchTranVolData;
		}
}
