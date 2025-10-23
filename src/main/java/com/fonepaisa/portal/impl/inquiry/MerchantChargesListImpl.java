package com.fonepaisa.portal.impl.inquiry;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.type.StandardBasicTypes;
import org.json.JSONObject;
import org.json.simple.JSONArray;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.CCD;
import com.fonepaisa.portal.db.core.CCM;
import com.fonepaisa.portal.db.core.IEC;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.PG_MPT;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.common.POSDTO;
import com.fonepaisa.portal.dto.inquiry.InquirePOSListDTO;
import com.fonepaisa.portal.dto.inquiry.MerchantChargesList;
import com.fonepaisa.portal.dto.inquiry.MerchantsChargesListDTO;
import com.fonepaisa.portal.dto.inquiry.MerchantsList;
import com.fonepaisa.portal.dto.inquiry.MerchantsListDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

@Component
public class MerchantChargesListImpl extends InquiryImpl implements InquiryRequestInterface{

	@Autowired
	UautDAO uautDAO;
	
	private static Logger log=Logger.getLogger(MerchantChargesListImpl.class);
	
	@Override
	public String getType() {
		return InquireConstants.MERCHANTS_CHARGES_DOWNLOAD;
	}

	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		MerchantsChargesListDTO request = (MerchantsChargesListDTO)ioMsg;
		log.info("Inside validate of enquiry");
		
	}

	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
	
		MerchantsChargesListDTO request = (MerchantsChargesListDTO)ioMsg;
		HashMap<String, String> mp= fundSouresDetails();
		JSONArray chargesProductEvent  =  productDetails();

		
	if(request.getAll_merchant_flg().equals(Constants.NO)){
		
		
		log.info("Inside enquiry method");
		log.info("Merchants:"+request.getMerchants());
		log.info("Merchants is:"+request.getMerchants().toString());
		ArrayList<MerchantChargesList> ChargeData= new ArrayList<MerchantChargesList>();

			JSONArray arr = null;
			try {
				 arr= CommonUtil.readJsonArrayString(request.getMerchants());
			} catch (ParseException e) {
				e.printStackTrace();
			}
		  
		 for(int i=0;i<arr.size();i++){
			 log.info("mid:"+arr.get(i).toString());

			 List<Object[]> ccdDataList= fetchMerchantCharges(portalSession,arr.get(i).toString()); 
			 if (ccdDataList == null || ccdDataList.isEmpty()) {
					throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			 }
				
				for(Object[] row : ccdDataList) {
						/*	log.info("merchName:"+row[0]);
							log.info("Event_id:"+row[1]);
							log.info("Merch_id:"+row[2]); */
							log.info("charg_code:"+row[0]); 
							log.info("calc_src:"+row[1]);
							log.info("version:"+row[2]);
							log.info("srl_num:"+row[3]);
							log.info("start_date:"+row[4]);
							log.info("end_date:"+row[5]);
							log.info("range_start_value:"+row[6]);
							log.info("range_end_value:"+row[7]);
							log.info("calc_type:"+row[8]);
							log.info("pct_val:"+row[9]);
							log.info("fix_val:"+row[10]);
							log.info("impacted merchants:"+row[11]);
				  		/*  String merchName= (String) row[0];
				  		  String event_id = (String) row[1];
				  		  String merch_id=  (String)  row[2]; */
							String event_id=null;
				  		  String charge_code=(String) row[0];
				  		  String calc_src  = (String) row[1];
				  		  String version   = (String) row[2];
				  		  String srl_num   =  (String) row[3];
				  		  
				  		  if(charge_code.contains("POSTDR"))
				  			event_id="POSTDR";
				  		  else if(charge_code.contains("CASHOUT"))
				  			event_id="CASHOUT";
				  		  else if(charge_code.contains("TDR"))
				  			event_id="TDR";
				  		  else if(charge_code.contains("CONVFEE"))
				  			event_id="CONVFEE";
				  		  
				  		  
				  		  DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				  		
				  		  String start_date= dateFormat.format((Date)row[4]);
				  		  String end_date   = dateFormat.format((Date)row[5]);
				  		  BigDecimal range_start = (BigDecimal) row[6];
				  		BigDecimal range_end = (BigDecimal) row[7];
				  		
				  		BigDecimal per = (BigDecimal) row[9];
				  		BigDecimal fix= (BigDecimal) row[10];
				  		String imp_mer= (String)row[11];
				  		  
				  		  Double range_start_val= range_start.doubleValue();
				  		Double range_end_val =range_end.doubleValue() ;
				  		log.info("range_start_val final:"+range_start_val);
				  		log.info("range_end_val final:"+range_end_val);
				  		
				  		Character cal= (Character) row[8];
				  		
				  		  String calc_type= cal.toString();
				  		  Double pct_val,fix_val;
				  		  if(per != null)
				  		   pct_val  = per.doubleValue();
				  		  else
				  			pct_val=0.0;  
				  		  if(fix != null)
				  		   fix_val =  fix.doubleValue();
				  		  else
				  			fix_val=0.0;  
							
							
							String product = null,evt=null;
									MerchantChargesList rec = new MerchantChargesList();
				                   
									for(int pro=0;pro<chargesProductEvent.size();pro++){
									  JSONObject ithProduct= (JSONObject) chargesProductEvent.get(pro);
									  if(ithProduct.get("chargeCode").equals(event_id)){
										product =   (String) ithProduct.get("product");
										evt     =   (String) ithProduct.get("event");
									  }
									}
								  System.out.println("product:"+product);
								  System.out.println("event:"+evt);
									
								  /* if(merchName != null)
				                   rec.setMerchant_name(merchName);
								   rec.setMerch_id(merch_id); */
								   rec.setCode(charge_code);
								   rec.setCalc_src(calc_src);
								   if(mp.containsKey(calc_src))
									 rec.setFund_source_name(mp.get(calc_src)); 
								   rec.setStart_date(start_date);
								   rec.setEnd_date(end_date);
								   rec.setRange_start_value(range_start_val);
								   rec.setRange_end_value(range_end_val);
								   
								   log.info("srl_num:"+srl_num);
								   log.info("ver_num:"+version);
								   
								   String calcType=setCalcType(calc_type);
								   rec.setCalculation_type(calcType);
								   
								   if(pct_val != null)
								   rec.setPercentage_value(pct_val);
								   else
								   rec.setPercentage_value(0.0);   
								   if(fix_val != null)
								   rec.setFix_value(fix_val);
								   else
								   rec.setFix_value(0.0);	   
								   rec.setProduct(product);
								   rec.setEvent(evt);
								   rec.setImpacted_merchants(imp_mer);
								   
								   if(CommonUtil.isSet(product) && CommonUtil.isSet(evt))
								   ChargeData.add(rec);
				
			    }
			 
		 }
		 request.setMerchantCharges(ChargeData);
		
	}
	else{
		
		ArrayList<MerchantChargesList> ChargeData= new ArrayList<MerchantChargesList>();
	
		Query  ccdData=portalSession.getCoreSession().createSQLQuery("SELECT "
				+"	CCD.CODE, "
				+"	CCD.CALC_SRC,"
				+"	CCD.ver, "
				+"	CCD.SRL_NUM, "
				+"	CCD.START_DATE, "
				+"	CCD.END_DATE, "
				+"	CCD.RANGE_START_VALUE, "
				+"	CCD.RANGE_END_VALUE, "
				+"	CCD.CALC_TYPE, "
				+"	CCD.PCT_VAL, "
				+"	CCD.FIX_VAL, "
				+"	listagg(IEC.EVENT_ID||'|'||IEC.INSTN_ID||'|'||MEMT.NAME,',') within group (order by iec.instn_id) as IMPACTED_MERCHANTS "
				+" from CCD  "
				+" INNER JOIN IEC  "
				+"	on CCD.CODE = IEC.CHRG_CODE "
				+" INNER JOIN MEMT "
				+"	on IEC.INSTN_ID= MEMT.merchant_id  "
				+" WHERE trunc(CCD.end_date) > trunc(sysdate) and IEC.event_id  in('CONVFEE','TDR','CASHOUT','POSTDR') "
				+" GROUP BY CCD.CODE, "
				+"	CCD.CALC_SRC, "
				+"	CCD.ver, "
				+"	CCD.SRL_NUM, "
				+"	CCD.START_DATE, "
				+"	CCD.END_DATE, "
				+"	CCD.RANGE_START_VALUE, "
				+"	CCD.RANGE_END_VALUE, "
				+"	CCD.CALC_TYPE, "
				+"	CCD.PCT_VAL, "
				+"	CCD.FIX_VAL "
				+" order by ccd.code,ccd.calc_src,ccd.range_start_value");
	
		
		
		List<Object[]> ccdDataList=ccdData.list();
		if (ccdDataList == null || ccdDataList.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		
		for(Object[] row : ccdDataList) {
			log.info("charg_code:"+row[0]); 
			log.info("calc_src:"+row[1]);
			log.info("version:"+row[2]);
			log.info("srl_num:"+row[3]);
			log.info("start_date:"+row[4]);
			log.info("end_date:"+row[5]);
			log.info("range_start_value:"+row[6]);
			log.info("range_end_value:"+row[7]);
			log.info("calc_type:"+row[8]);
			log.info("pct_val:"+row[9]);
			log.info("fix_val:"+row[10]);
			log.info("impacted merchants:"+row[11]);
			
			/*  String merchName= (String) row[0];
	  		  String event_id = (String) row[1];
	  		  String merch_id=  (String)  row[2]; */
				String event_id=null;
	  		  String charge_code=(String) row[0];
	  		  String calc_src  = (String) row[1];
	  		  String version   = (String) row[2];
	  		  String srl_num   =  (String) row[3];
	  		  
	  		  if(charge_code.contains("POSTDR"))
	  			event_id="POSTDR";
	  		  else if(charge_code.contains("CASHOUT"))
	  			event_id="CASHOUT";
	  		  else if(charge_code.contains("TDR"))
	  			event_id="TDR";
	  		  else if(charge_code.contains("CONVFEE"))
	  			event_id="CONVFEE";
	  		  
	  		  
	  		  DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	  		
	  		  String start_date= dateFormat.format((Date)row[4]);
	  		  String end_date   = dateFormat.format((Date)row[5]);
	  		  BigDecimal range_start = (BigDecimal) row[6];
	  		BigDecimal range_end = (BigDecimal) row[7];
	  		
	  		BigDecimal per = (BigDecimal) row[9];
	  		BigDecimal fix= (BigDecimal) row[10];
	  		String imp_mer= (String)row[11];
	  		  
	  		  Double range_start_val= range_start.doubleValue();
	  		Double range_end_val =range_end.doubleValue() ;
	  		log.info("range_start_val final:"+range_start_val);
	  		log.info("range_end_val final:"+range_end_val);
	  		
	  		Character cal= (Character) row[8];
	  		
	  		  String calc_type= cal.toString();
	  		  Double pct_val,fix_val;
	  		  if(per != null)
	  		   pct_val  = per.doubleValue();
	  		  else
	  			pct_val=0.0;  
	  		  if(fix != null)
	  		   fix_val =  fix.doubleValue();
	  		  else
	  			fix_val=0.0;  
				
				
				String product = null,evt=null;
						MerchantChargesList rec = new MerchantChargesList();
	                   
						for(int pro=0;pro<chargesProductEvent.size();pro++){
						  JSONObject ithProduct= (JSONObject) chargesProductEvent.get(pro);
						  if(ithProduct.get("chargeCode").equals(event_id)){
							product =   (String) ithProduct.get("product");
							evt     =   (String) ithProduct.get("event");
						  }
						}
					  System.out.println("product:"+product);
					  System.out.println("event:"+evt);
						
					  /* if(merchName != null)
	                   rec.setMerchant_name(merchName);
					   rec.setMerch_id(merch_id); */
					   rec.setCode(charge_code);
					   rec.setCalc_src(calc_src);
					   if(mp.containsKey(calc_src))
						 rec.setFund_source_name(mp.get(calc_src)); 
					   rec.setStart_date(start_date);
					   rec.setEnd_date(end_date);
					   rec.setRange_start_value(range_start_val);
					   rec.setRange_end_value(range_end_val);
					   
					   log.info("srl_num:"+srl_num);
					   log.info("ver_num:"+version);
					   
					   String calcType=setCalcType(calc_type);
					   rec.setCalculation_type(calcType);
					   
					   if(pct_val != null)
					   rec.setPercentage_value(pct_val);
					   else
					   rec.setPercentage_value(0.0);   
					   if(fix_val != null)
					   rec.setFix_value(fix_val);
					   else
					   rec.setFix_value(0.0);	   
					   rec.setProduct(product);
					   rec.setEvent(evt);
					   rec.setImpacted_merchants(imp_mer);
					   
					   if(CommonUtil.isSet(product) && CommonUtil.isSet(evt))
					   ChargeData.add(rec);
		
	    }
		request.setMerchantCharges(ChargeData);
		 
	}
	request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
	request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));

}	

	private List<Object[]> fetchMerchantCharges(PortalSession portalSession, String merch_id) {

		Query  ccdData=portalSession.getCoreSession().createSQLQuery("SELECT "
							+"	CCD.CODE, "
							+"	CCD.CALC_SRC,"
							+"	CCD.ver, "
							+"	CCD.SRL_NUM, "
							+"	CCD.START_DATE, "
							+"	CCD.END_DATE, "
							+"	CCD.RANGE_START_VALUE, "
							+"	CCD.RANGE_END_VALUE, "
							+"	CCD.CALC_TYPE, "
							+"	CCD.PCT_VAL, "
							+"	CCD.FIX_VAL, "
							+"	listagg(IEC.EVENT_ID||'|'||IEC.INSTN_ID||'|'||MEMT.NAME,',') within group (order by iec.instn_id) as IMPACTED_MERCHANTS "
							+" from CCD  "
							+" INNER JOIN IEC  "
							+"	on CCD.CODE = IEC.CHRG_CODE "
							+" INNER JOIN MEMT "
							+"	on IEC.INSTN_ID= MEMT.merchant_id  "
							+" WHERE trunc(CCD.end_date) > trunc(sysdate) and IEC.instn_id= :instn_id "
							+" GROUP BY CCD.CODE, "
							+"	CCD.CALC_SRC, "
							+"	CCD.ver, "
							+"	CCD.SRL_NUM, "
							+"	CCD.START_DATE, "
							+"	CCD.END_DATE, "
							+"	CCD.RANGE_START_VALUE, "
							+"	CCD.RANGE_END_VALUE, "
							+"	CCD.CALC_TYPE, "
							+"	CCD.PCT_VAL, "
							+"	CCD.FIX_VAL "
							+" order by ccd.code,ccd.calc_src,ccd.range_start_value")
				.setParameter("instn_id", merch_id);
		
		List<Object[]> ccdDataList=ccdData.list();
		return ccdDataList;
	}

	private String setCalcType(String calcType) {
		String ct = null;
		if(calcType.equals("P"))
			ct="Percentage";
		else if(calcType.equals("F"))
			ct="Fixed";
		else if(calcType.equals("B"))
			 ct="Both";
		return  ct;
	}

	private JSONArray productDetails() {
         JSONArray product= new JSONArray();
         JSONObject p1 = new JSONObject();
         JSONObject p2 = new JSONObject();
         JSONObject p3 = new JSONObject();
         JSONObject p4 = new JSONObject();
         
         p1.put("chargeCode", "CASHOUT");
         p1.put("product", "AP");
         p1.put("event", "TDR");
         
         p2.put("chargeCode", "POSTDR");
         p2.put("product", "POS");
         p2.put("event", "TDR");
         
         p3.put("chargeCode", "TDR");
         p3.put("product", "PG");
         p3.put("event", "TDR");
         
         p4.put("chargeCode", "CONVFEE");
         p4.put("product", "PG");
         p4.put("event", "CONVFEE");
 	  product.add(p1);
 	  product.add(p2);
 	  product.add(p3);
 	  product.add(p4);
		return product;
	}

	private  HashMap<String, String> fundSouresDetails() {
		HashMap<String, String> mp =new HashMap<String,String>();
         mp.put("AA", "BLEND RATE");
         mp.put("CC", "CREDIT CARD DEFAULT");
         mp.put("CC-AMEX", "CREDIT CARD AMEX");
         mp.put("CC-DCLUB", "CREDIT CARD DINERS");
         mp.put("CC-JCB", "CREDIT CARD JCB");
         mp.put("CC-DISCOVER", "CREDIT CARD DISCOVER");
         mp.put("CC-MAESTRO", "CREDIT CARD MAESTRO");
         mp.put("CC-VISA", "CREDIT CARD VISA");
         mp.put("CC-MASTER", "CREDIT CARD MASTER");
         mp.put("CI", "CREDIT CARD INTERNATIONAL");
         mp.put("DC", "DEBIT CARD DEFAULT");
         mp.put("DC-VISA", "DEBIT CARD VISA");
         mp.put("DC-MASTER", "DEBIT CARD MASTER");
         mp.put("DC-RUPAY", "DEBIT CARD RUPAY");
         mp.put("DC-MAESTRO", "DEBIT CARD MAESTRO");
         mp.put("UP", "UPI");
         mp.put("NB", "NET BANKING");
         mp.put("EM", "EMI");
         mp.put("OW", "OTHER WALLET");
         mp.put("WT", "FONEPAISA WALLET");
         mp.put("VA", "VIRTUAL ACCOUNT");
         mp.put("NB-HDFC", "NB HDFC");
         mp.put("NB-ICICI", "NB ICICI");
         mp.put("NB-CITI", "NB CITI");
         mp.put("NB-SBI", "NB SBI");
         mp.put("NB-AXIS", "NB AXIS");
         mp.put("NB-SCB","NB STANDARD CHARTERED");
         mp.put("NB-YES","NB YES");
         mp.put("NB-KOTMB","NB KOTAK MAHINDRA");
         mp.put("CC-DE", "CC COMMERCIAL");
         mp.put("CC-PR", "CC PREMIUM");
         mp.put("CC-SP", "CC SUPER PREMIUM");
         mp.put("CC-CI", "CC INTERNATIONAL");
         mp.put("NB-ICICI", "CC AMEX");
         mp.put("CASH-POS", "CASH@POS");
         mp.put("SC", "SI CREDIT CARD DEFAULT");
 		mp.put("SC-AMEX", "SI CREDIT CARD AMEX");
 		mp.put("SC-DCLUB", "SI CREDIT CARD DINERS");
 		mp.put("SC-JCB", "SI CREDIT CARD JCB");
 		mp.put("SC-DISCOVER", "SI CREDIT CARD DISCOVER");
 		mp.put("SC-MAESTRO", "SI CREDIT CARD MAESTRO");
 		mp.put("SC-VISA", "SI CREDIT CARD VISA");
 		mp.put("SC-MASTER","SI CREDIT CARD MASTER");
 		mp.put("SI", "SI CREDIT CARD INTERNATIONAL");
 		mp.put("SD", "SI DEBIT CARD DEFAULT");
 		mp.put("SD-VISA","SI DEBIT CARD VISA");
 		mp.put("SD-MASTER", "SI DEBIT CARD MASTER");
 		mp.put("SD-RUPAY", "SI DEBIT CARD RUPAY");
 		mp.put("SD-MAESTRO", "SI DEBIT CARD MAESTRO");
        return mp;
	}

	@Override
	public  ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		MerchantsChargesListDTO request = (MerchantsChargesListDTO)ioMsg;
      	return request.getMerchantCharges();
	}
	
	public  String fetchCharges(PortalSession portalSession,String merch_id){
		log.info("merchant id:"+merch_id);
		org.json.simple.JSONObject jobj = new org.json.simple.JSONObject();
		CCD ccd = new CCD();
		IEC iec = new IEC();
		CCM ccm = new CCM();
		 Query query = portalSession.getCoreSession().createSQLQuery("select i.event_id as eventId,i.chrg_code as chargeCode from "
			   		+ " iec i inner join ccd c "
			   		+ " on i.chrg_code=c.code where i.instn_id=:merchID  and trunc(c.end_date) > trunc(sysdate) group by i.event_id,i.chrg_code")
				   .addScalar("eventId", StandardBasicTypes.STRING)
				   .addScalar("chargeCode",StandardBasicTypes.STRING)
				   .setParameter("merchID", merch_id);
		try {
			List<Object[]> res1 =  query.list();
			if(res1 == null || res1.size() <= 0) {
				throw new PortalException(PortalException.CHARGES_NOT_AVAILABLE);
			}
			if(res1 != null && res1.size() > 0) {
				String charge_code = (String) res1.get(0)[1];
				log.info("chargeCode:"+charge_code);
				int pre_version = uautDAO.getPrevVersion(charge_code);
				String pre_ver_str = String.format("%03d", pre_version);
				if(pre_version != 0) {
					Query query2 = portalSession.getCoreSession().createQuery("from CCD where code = :charge_code and ver = :ver")
							.setParameter("charge_code", charge_code)
							.setParameter("ver", pre_ver_str);
					List<CCD> res2 = query2.list();
					jobj.put("CCD", res2);
				}
				Query query3 = portalSession.getCoreSession().createQuery("from PG_MPT where id = :instn_id")
						.setParameter("instn_id", merch_id);
				try {
					List<PG_MPT> res3 = query3.list();
					if(res3 != null && res3.size() > 0) {
						jobj.put("apply_conv_fee", res3.get(0).getApply_conv_fee());
					}
				} catch(Exception e) {
					e.printStackTrace();
				}
				
				Query query5= portalSession.getCoreSession().createQuery("from IEC  where chrg_code = :chargeCode")
						.setParameter("chargeCode", charge_code);
				
					try{
				     	List<IEC> res5 =  query5.list();
				     	jobj.put("IEC", res5);
					}catch(Exception e){
						e.printStackTrace();
					}
			 
					Query query6 = portalSession.getCoreSession().createQuery("from Merchant_Master_Table where merchant_id = :instn_id")
			    			.setParameter("instn_id", merch_id);
			    	try {
			    		List<Merchant_Master_Table> res6 = query6.list();
			    		jobj.put("MEMT", res6);
			    	} catch(Exception e) {
			    		e.printStackTrace();
			    	}
					
					
				Query query4 = portalSession.getCoreSession().createQuery("from Merchant_Master_Table where merchant_id = :instn_id")
						.setParameter("instn_id", merch_id);
				try {
					List<Merchant_Master_Table> res4 = query4.list();
					if(res4 != null && res4.size() > 0) {
						jobj.put("conv_fee_policy", res4.get(0).getConv_fee_policy());
					}
				} catch(Exception e) {
					e.printStackTrace();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			try {
				throw new PortalException(PortalException.NOT_SETUP);
			} catch (PortalException e1) {
				e1.printStackTrace();
			}
		}
		   Gson gson= new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm:ss").create();
		   String main_obj = gson.toJson(jobj);
	       log.info("main object before:"+main_obj.toString());
		return main_obj;
	}
 
	
	@Override
	public String[] fetchResultSetKeysAndHeaders(PortalSession portalSession, InquiryRequestDTO ioMsg){
		MerchantsChargesListDTO request = (MerchantsChargesListDTO)ioMsg;
			String[] resultArr = {Constants.MERCHANT_CHARGES_KEYS_FOR_DOWNLOAD,Constants.MERCHANT_CHARGES_HEADERS_FOR_DOWNLOAD};
			return resultArr;
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(MerchantChargesList.class);
		metaVo.setMessageClass(MerchantsChargesListDTO.class);
		metaVo.setResultSetField("merchantCharges");
		return metaVo;
	}
  	

}
