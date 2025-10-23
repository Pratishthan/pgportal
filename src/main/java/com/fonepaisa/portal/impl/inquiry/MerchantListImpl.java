package com.fonepaisa.portal.impl.inquiry;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.entity.Intimation_Event_Mapper;
import com.fonepaisa.fpportal.entity.PMET;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.INMT;
import com.fonepaisa.portal.db.core.LEMT;
import com.fonepaisa.portal.db.core.MPT;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.Merchant_Store_Table;
import com.fonepaisa.portal.db.core.PG_MPT;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.MerchantsList;
import com.fonepaisa.portal.dto.inquiry.MerchantsListDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;


@Service
public class MerchantListImpl extends InquiryImpl implements InquiryRequestInterface {
	

	static Logger log = Logger.getLogger(MerchantListImpl.class.getName());
	@Override
	public String getType() {
		return InquireConstants.MERCHANTS;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		     log.info("In validation");
              MerchantsListDTO request = (MerchantsListDTO)ioMsg;
			  if( (!CommonUtil.isSet(request.getFrom_date()) && !CommonUtil.isSet(request.getEnd_date())) ){
					throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
			  }
		
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		MerchantsListDTO request = (MerchantsListDTO)ioMsg;
		log.info("in inquire");
		List<Merchant_Master_Table> merData=fetchMerchantData(portalSession,request.getFrom_date(),request.getEnd_date());
		ArrayList<MerchantsList> data= new ArrayList<MerchantsList>();
		log.info("size:"+merData.size());
		if (merData == null || merData.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		
		if(merData.size()>request.getMax_records() && request.getMax_records()>-1){
			throw new PortalException(PortalException.MORE_MERCHANTS_THAN_MAX_RECORDS);
		}
		for(int i=0;i<merData.size();i++){
		   	log.info("mer:"+merData.get(i).getMerchant_id());
		   	MerchantsList rec = new MerchantsList();
		   	
		   	String registrationNo = "",tradingName="",legalEntityName="",mobileNo="",licenseNo="",bankName = "",ifscCode="",AccountNo = "",mccCode="";
			String settlementFreq="",settlementTerm="",settlementOffset="",settlementType="",licenseValidity="",merchantStatus="",createdAt="",merchantId="";
			String last_payout_date="";
			
			String merchDBData=fetchMerchantData(portalSession,merData.get(i).getMerchant_id());
			log.info("fetched");
			org.json.JSONObject obj=new org.json.JSONObject(merchDBData);
		    org.json.JSONArray  MEMTData=obj.getJSONArray("MEMT");
		    org.json.JSONArray  INMTData=obj.getJSONArray("INMT");
		    org.json.JSONArray  LEMTData=obj.getJSONArray("LEMT");
		    org.json.JSONObject ithMEMTData= (org.json.JSONObject) MEMTData.get(0);
		    org.json.JSONObject ithINMTData= (org.json.JSONObject) INMTData.get(0);
		    org.json.JSONObject ithLEMTData= (org.json.JSONObject) LEMTData.get(0);
		   if(ithINMTData.has("creg_no")){
			   registrationNo = ithINMTData.getString("creg_no");
			}
		   if(ithMEMTData.has("lastPayoutDate")){
			   last_payout_date= ithMEMTData.getString("lastPayoutDate");
			   log.info("lastPayoutDate::"+last_payout_date);
		   }else{
			   last_payout_date= null;
		   }
		   if(ithLEMTData.has("name")){
			   legalEntityName = ithLEMTData.getString("name");
		   }
		    if(ithMEMTData.has("name")){
		    	tradingName     = ithMEMTData.getString("name");
			}
		    if(ithINMTData.has("business_contact_mobile")){
		    	  mobileNo        = ithINMTData.getString("business_contact_mobile");
				  	
		    }
		    if(ithMEMTData.has("bank_branch_name")){
		    	  bankName        = ithMEMTData.getString("bank_branch_name");
				  	
		    }
		    if(ithMEMTData.has("bank_ifsc_code")){
		    	ifscCode        = ithMEMTData.getString("bank_ifsc_code");
		    }   
		    if(ithMEMTData.has("account_no")){
			    AccountNo       = ithMEMTData.getString("account_no");
             }
		    if(ithMEMTData.has("merchant_category_code")){
			    mccCode         = ithMEMTData.getString("merchant_category_code");
		    }
		    if(ithMEMTData.has("disable_flg")){
		    	merchantStatus         = ithMEMTData.getString("disable_flg");
		    }
		    if(ithMEMTData.has("created_at")){
		    	createdAt         = ithMEMTData.getString("created_at");
		    }
		    
		    if(ithMEMTData.has("merchant_id")){
		    	merchantId         = ithMEMTData.getString("merchant_id");
		    }

		    rec.setRegistration_no(merchantId);
		    rec.setAccount_no(AccountNo);
		    rec.setBank_name(bankName);
		    rec.setIfsc_code(ifscCode);
		    rec.setMobile_no(mobileNo);
		    rec.setMerchant_name(legalEntityName);
		    if(merchantStatus.equals("1")){
		    rec.setStatus("Deactivated");
		    }
		    else{
		        if( last_payout_date == null )   
		        {
		        	Long traxnCount=fetchPMETData(portalSession,merData.get(i).getMerchant_id());
		        	log.info("transaction count:"+traxnCount);
		            if(traxnCount<=0)
		        	rec.setStatus("Inactive");
		            else
		            rec.setStatus("Active");	
		        }
		    else
		    rec.setStatus("Active"); 
		    }
		    rec.setCreated_at(createdAt);
		    
		    if(request.getMerStatus().equals("Deactivated")){
		    	if(rec.getStatus().equals("Deactivated"))
		    	data.add(rec);
		    }else if(request.getMerStatus().equals("Inactive")){
		    	if(rec.getStatus().equals("Inactive"))
			    data.add(rec);
		    }else if(request.getMerStatus().equals("Active")){
		    	if(rec.getStatus().equals("Active"))
			    data.add(rec);
		    }else{
		    	data.add(rec);
		    }
		    
		    
		    
		    
		    //data.add(rec);
		   	
		}
		request.setMerchants(data);
		request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
		request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		MerchantsListDTO request = (MerchantsListDTO)ioMsg;
		return request.getMerchants();
	}

	public static List<Merchant_Master_Table> fetchMerchantData(PortalSession portalSession,String startDate,String endDate){
    	Query query1 = portalSession.getCoreSession().createQuery("from Merchant_Master_Table where created_at >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') and created_at <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ")
    			.setParameter("from_date", startDate)
    			.setParameter("end_date", endDate);
      	List<Merchant_Master_Table> memtList= query1.list();
	   
	   return memtList;
	}
	
	public static Long fetchPMETData(PortalSession portalSession,String merch_id){
    	Query query1 = portalSession.getCoreSession().createQuery("select count(*) from PMET where merchant_id = :merchant_id")
    			.setParameter("merchant_id", merch_id);
    	Long cnt= (Long) query1.uniqueResult();
	   return cnt;
	}
	
	public static String fetchMerchantData(PortalSession portalSession,String merch_id){
		org.json.simple.JSONObject jobj = new org.json.simple.JSONObject();
          
		Query query1 = portalSession.getCoreSession().createQuery("from INMT where institution_id = :created_for")
    			.setParameter("created_for", merch_id);
    	try {
    		List<INMT> res1 = query1.list();
    		jobj.put("INMT", res1);
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    	Query query2 = portalSession.getCoreSession().createQuery("from Merchant_Master_Table where merchant_id = :created_for")
    			.setParameter("created_for", merch_id);
    	try {
    		List<Merchant_Master_Table> res2 = query2.list();
    		jobj.put("MEMT", res2);
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    	Query query3 = portalSession.getCoreSession().createQuery("from LEMT where legal_entity_id = :created_for")
    			.setParameter("created_for", merch_id);
    	try {
    		List<LEMT> res3 = query3.list();
    		jobj.put("LEMT", res3);
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
   
    	log.info("json data:"+jobj.toString());
    	Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").create();
    	String main_obj = gson.toJson(jobj);
		return main_obj;
    }
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(MerchantsList.class);
		metaVo.setMessageClass(MerchantsListDTO.class);
		metaVo.setResultSetField("merchants");
		return metaVo;
	}


}
