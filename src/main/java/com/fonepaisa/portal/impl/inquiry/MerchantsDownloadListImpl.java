package com.fonepaisa.portal.impl.inquiry;

import java.util.Date;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.type.StandardBasicTypes;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dto.MenuFetchHeadDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.INMT;
import com.fonepaisa.portal.db.core.LEMT;
import com.fonepaisa.fpportal.entity.PMET;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.MerchantsList;
import com.fonepaisa.portal.dto.inquiry.MerchantsListDTO;
import com.fonepaisa.portal.dto.inquiry.UsersListDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

@Service
public class MerchantsDownloadListImpl extends InquiryImpl implements InquiryRequestInterface {

//TODO Needs to be modified to have a Mat linkage and download 
	static Logger log = Logger.getLogger(MerchantsDownloadListImpl.class.getName());
	@Override
	public String getType() {
		return InquireConstants.MERCHANTS_DOWNLOAD;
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
		
		ArrayList<MerchantsList> data= new ArrayList<MerchantsList>();
		Query merData1=portalSession.getCoreSession().createSQLQuery("select memt.merchant_id as merchId,memt.name as merchName,"
				+ " memt.last_payout_date as payoutDate,memt.bank_branch_name as bankBranchName,memt.bank_ifsc_code as ifsc,"
				+ " memt.account_no as accountNo,memt.merchant_category_code as mccCode,memt.disable_flg as disableFlag,"
				+ " memt.created_at as createdAt,inmt.creg_no as regNum,inmt.business_contact_mobile as mobile"
				+ " from memt join inmt on memt.merchant_id = inmt.institution_id  "
				+ " where memt.created_at>= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') and memt.created_at<=TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ")
			.addScalar("merchId",StandardBasicTypes.STRING)
			.addScalar("merchName",StandardBasicTypes.STRING)
			.addScalar("payoutDate",StandardBasicTypes.DATE)
			.addScalar("bankBranchName",StandardBasicTypes.STRING)
			.addScalar("ifsc",StandardBasicTypes.STRING)
			.addScalar("accountNo",StandardBasicTypes.STRING)
			.addScalar("mccCode",StandardBasicTypes.STRING)
			.addScalar("disableFlag",StandardBasicTypes.STRING)
			.addScalar("createdAt",StandardBasicTypes.DATE)
       		.addScalar("regNum",StandardBasicTypes.STRING)
       		.addScalar("mobile",StandardBasicTypes.STRING)
       		          .setParameter("from_date",request.getFrom_date())
                       .setParameter("end_date",request.getEnd_date());
		
		List<Object[]> merList=merData1.list();
		
		if (merList == null || merList.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		
		for(Object[] row : merList) {
			log.info("merchId:"+(String)row[0]);
			log.info("merchName:"+(String)row[1]);
			log.info("payoutDate:"+(Date)row[2]);
			log.info("bankBranchName:"+(String)row[3]);
			log.info("ifsc:"+(String)row[4]);
			log.info("accountNo:"+(String)row[5]);
			log.info("mccCode:"+(String)row[6]);
			log.info("disableFlag:"+(String)row[7]);
			log.info("createdAt:"+(Date)row[8]);
			log.info("regNum:"+(String)row[9]);
			log.info("mobile:"+(String)row[10]);
			
            MerchantsList rec = new MerchantsList();
		   	
		   	String registrationNo = "",tradingName="",legalEntityName="",mobileNo="",licenseNo="",bankName = "",ifscCode="",AccountNo = "",mccCode="";
			String settlementFreq="",settlementTerm="",settlementOffset="",settlementType="",licenseValidity="",merchantStatus="",merchantId="";
			String createdAt="";
			String last_payout_date="";
			SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_RESP_FORMAT);
			SimpleDateFormat edf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT_2);
			registrationNo= (String)row[9];
			legalEntityName=(String)row[1];
			tradingName= (String)row[1];
			mobileNo  = (String)row[10];
			
			DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");  
			if((Date)row[2] != null)
	         last_payout_date = dateFormat.format((Date)row[2]);
			else
			 last_payout_date=null;	
			
			
			bankName= (String)row[3];
			ifscCode= (String)row[4];
			AccountNo= (String)row[5];
			mccCode= (String)row[6];
			merchantStatus = (String)row[7];
			if((Date)row[8] != null)
			createdAt= dateFormat.format((Date)row[8]);
			merchantId  = (String)row[0];
			
			rec.setRegistration_no(merchantId);
		    rec.setAccount_no(AccountNo);
		    rec.setBank_name(bankName);
		    rec.setIfsc_code(ifscCode);
		    rec.setMobile_no(mobileNo);
		    rec.setMerchant_name(legalEntityName);
			
		   
		    if(merchantStatus == null || merchantStatus.equals("0") ){
			    	if( last_payout_date == null ){
			        	Long traxnCount=fetchPMETData(portalSession,merchantId);
			        	log.info("transaction count:"+traxnCount);
			            if(traxnCount<=0)
			        	rec.setStatus("Inactive");
			            else
			            rec.setStatus("Active");	
			        }
				    else
				    rec.setStatus("Active");
		    }else{
		    	rec.setStatus("Deactivated");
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
		    
		    
		 }
  
		request.setMerchants(data);
		request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
		request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		MerchantsListDTO request = (MerchantsListDTO)ioMsg;
      	return request.getMerchants();
	
		
	}
	
	public static Long fetchPMETData(PortalSession portalSession,String merch_id){
    	Query query1 = portalSession.getCoreSession().createQuery("select count(*) from PMET where merchant_id = :merchant_id")
    			.setParameter("merchant_id", merch_id);
    	Long cnt= (Long) query1.uniqueResult();
	   return cnt;
	}
	
	public static List<Merchant_Master_Table> fetchMerchantData(PortalSession portalSession,String startDate,String endDate){
    	Query query1 = portalSession.getCoreSession().createQuery("from Merchant_Master_Table where created_at >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') and created_at <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ")
    			.setParameter("from_date", startDate)
    			.setParameter("end_date", endDate);
      	List<Merchant_Master_Table> memtList= query1.list();
	   
	   return memtList;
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
	public String[] fetchResultSetKeysAndHeaders(PortalSession portalSession, InquiryRequestDTO ioMsg){
		MerchantsListDTO request = (MerchantsListDTO)ioMsg;
			String[] resultArr = {Constants.MERCHANT_KEYS_FOR_DOWNLOAD,Constants.MERCHANT_HEADERS_FOR_DOWNLOAD};
			return resultArr;
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(MerchantsList.class);
		metaVo.setMessageClass(MerchantsListDTO.class);
		metaVo.setRefType(Constants.MERCHANT_DATA_DOWNLOAD_INQ_REF_TYPE);
		metaVo.setResultSetField("merchants");
		return metaVo;
	}

}
