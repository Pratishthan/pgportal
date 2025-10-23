package com.fonepaisa.fpportal.dao;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletResponse;
import javax.sql.rowset.serial.SerialException;




















import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.BeanUtilsBean;
import org.apache.log4j.Logger;
import org.cloudinary.json.JSONArray;
import org.hibernate.Criteria;
import org.hibernate.Hibernate;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Projections;
import org.hibernate.type.StandardBasicTypes;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cloudinary.utils.StringUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.branch.ZipFileProcessing;
import com.fonepaisa.fpportal.common.GenerateMsgId;
import com.fonepaisa.fpportal.controller.UIController;
import com.fonepaisa.fpportal.dto.*;
import com.fonepaisa.fpportal.entity1.*;
import com.fonepaisa.fpportal.entity.*;
import com.fonepaisa.fpportal.handler.AddWalletHandler;
import com.fonepaisa.fpportal.handler.ServiceRequestHandler;
import com.fonepaisa.fpportal.vo.BankIntimationVO;
import com.fonepaisa.fpportal.vo.MerchantMapVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.db.core.HolidayTable;
import com.fonepaisa.portal.db.core.MerchantTender;
import com.fonepaisa.portal.db.core.Reference_Data_Table;
import com.fonepaisa.portal.db.merchleads.FMTJoinFCT;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.factory.UploadRequestFactory;
import com.fonepaisa.portal.factory.UploadRequestUpdateFactory;
import com.fonepaisa.portal.interfaces.UploadRequestHandlerInterface;
import com.fonepaisa.portal.interfaces.UploadRequestUpdateHandlerInterface;
import com.google.gson.Gson;

@Service("dBHelperDAO")
@Transactional
public class DBHelperDAO {

	    @Autowired
	    ServiceRequestHandler serviceRequestHandler;
	    @Autowired
		@Qualifier("sessionFactory")
		private SessionFactory sessionFactory;
		static Logger log = Logger.getLogger(DBHelperDAO.class.getName());
		public Session getCurrentSession() {
			return sessionFactory.getCurrentSession();
		}
		@Autowired
		@Qualifier("sessionFactory2")
		private SessionFactory sessionFactory2;
		public Session getCurrentSession2() {
			return sessionFactory2.getCurrentSession();
		}
		public void  fetchEmpIdNameRecord(GetEmpIdNameRecordDTO apiDTO) throws JSONException {
		Query query = getCurrentSession().createSQLQuery("select * from SER ");
		ArrayList<EmpIdFetchHead> ll = new ArrayList<EmpIdFetchHead>();
		apiDTO.setEmpRecord(ll);
			List<Object[]> x=query.list();
			log.info("Now printing data");
		    for(Object[] row: x){
				EmpIdFetchHead xx= new EmpIdFetchHead();
				log.info(row[0]+"---"+row[1]);
			    xx.setId((String) row[0]);
				xx.setName((String) row[1]);
				apiDTO.getEmpRecord().add(xx);
			} 
		}
		@SuppressWarnings("unchecked")
		public ArrayList<MerchantTender> inquireTender(String tender_id, String merchant_id,String reason,String user_id,String awarded){
			
			String query_string = "from MerchantTender where 1 = 1 ";
			if(tender_id != null && tender_id.trim().isEmpty() == false){
				query_string += " and tender_id =:tender_id ";
			}
			if(merchant_id != null && merchant_id.trim().isEmpty() == false){
				query_string += " and merchant_id =:merchant_id ";
			}
			if(user_id != null && user_id.trim().isEmpty() == false){
				query_string += " and created_by !=:created_by ";
			}
			if(awarded != null && awarded.trim().isEmpty() == false){
				query_string += " and award_status =:award_status";
			}
			if(reason != null && reason.trim().isEmpty() == false){
				query_string += " and is_verified =:is_verified ";
				if(reason.equals(Constants.VERIFY)){
					
				}
				if(reason.equals(Constants.CLOSE)){
					query_string += "and sysdate <= end_date ";
				}
				if(reason.equals(Constants.CLOSED)){
					query_string += "and sysdate >= end_date ";
				}
				if(reason.equals(Constants.RUNNING)){
					query_string += "and sysdate >= start_date  and sysdate <= end_date";
				}
			}
			log.info("Query String : "+query_string);
			Query query = getCurrentSession().createQuery(query_string);
			if(tender_id != null && tender_id.trim().isEmpty() == false){
				query.setParameter("tender_id", tender_id);
			}
			if(merchant_id != null && merchant_id.trim().isEmpty() == false){
				query.setParameter("merchant_id", merchant_id);
			}
			if(user_id != null && user_id.trim().isEmpty() == false){
				query.setParameter("created_by", user_id);
			}
			if(reason != null && reason.trim().isEmpty() == false){
				if(reason.equals(Constants.VERIFY)){
					query.setParameter("is_verified", Constants.N);
				}
				if(reason.equals(Constants.CLOSE)||reason.equals(Constants.RUNNING)||reason.equals(Constants.CLOSED)){
					query.setParameter("is_verified", Constants.Y);
				}
			}
			if(awarded != null && awarded.trim().isEmpty() == false){
				query.setParameter("award_status", awarded.charAt(0));
			}
			log.info("Query String : "+query.getQueryString());
			return (ArrayList<MerchantTender>) query.list();
		}
		public boolean check_tender_application(String app_number) {
			if(app_number != null){
				try{
						SQLQuery query = (SQLQuery) getCurrentSession().
							createSQLQuery("select count(1) as total from BIDDER_MASTER_TABLE where app_num =:app_num")
							.addScalar("total",StandardBasicTypes.INTEGER)
							.setParameter("app_num", app_number);
						Integer count = (Integer)query.uniqueResult();
						log.info("bidder_master_table"+count);
						log.info(count >= 1);
						if(count == 1){
							return true;
						}
					}catch(Exception e){
					e.printStackTrace();
					return false;
				}
			}
			return false;
		}
		public BidderMasterTable getBidderInfo(String app_number) {
			Query query = getCurrentSession().createQuery(
					" from BidderMasterTable where app_num =:app_num")
					.setParameter("app_num", app_number);
			return (BidderMasterTable)query.uniqueResult();
		}
		public FMTJoinFCT inquireTenderFee(String instn_id,String paymentReference){
			String query_string = "from FMTJoinFCT where 1 = 1 ";
			if(paymentReference != null && paymentReference.trim().isEmpty() == false){
				query_string += " and payment_reference =:payment_reference";
			}
			if(instn_id != null || instn_id.trim().isEmpty() == false){
				query_string += " and instn_id =:instn_id";
			}
			Query query = getCurrentSession2().createQuery(query_string);
			if(paymentReference != null && paymentReference.trim().isEmpty() == false){
				query.setParameter("payment_reference", paymentReference);
			}
			if(instn_id != null || instn_id.trim().isEmpty() == false){
				query.setParameter("instn_id", instn_id);
			}
			if(paymentReference != null && paymentReference.trim().isEmpty() == false){
				return (FMTJoinFCT)query.uniqueResult();
			}else{
				return null;
			}
		}
		public boolean check_this_bidder_exist(String app_number,
				String tender_id, String instn_id){
				log.info("App Number"+app_number);
				log.info("Tender ID"+tender_id);
				log.info("Instn ID"+instn_id);
				Query query = getCurrentSession().createQuery(
					" select count(1) from BidderMasterTable where app_num =:app_num"
					+ " and instn_id =:instn_id and tender_id =:tender_id")
					.setParameter("app_num", app_number)
					.setParameter("instn_id", instn_id)
					.setParameter("tender_id", tender_id);
			Long count = (Long)query.uniqueResult();
			log.info("Total Count"+count.intValue());
			if(count.intValue() == 1){
				return true;
			}else{
				return false;
			}
		}
		public void addDisclaimerMethod(addDisclaimerDTO apiDTO) {
			EDT edt = new EDT();
			Query edt_old = getCurrentSession().createQuery("from EDT where ENTITY_ID = :instn_id")
					.setParameter("instn_id", apiDTO.getMerch_id());
			List<EDT> edtList= edt_old.list();
			if( edtList!=null && edtList.size()>0){
				edt=edtList.get(0);	
				}
			edt.setEntity_id(apiDTO.getMerch_id());
			edt.setEntity_type("M");
			edt.setData(apiDTO.getData());
			try{
			getCurrentSession().saveOrUpdate(edt);
			}
			catch(Exception e){
				e.printStackTrace();
			}
			apiDTO.setRespCode("0000");
			apiDTO.setRespMsg("Disclaimer added successfully");
		}
		public void fetchMerchantDisclaimerData(addDisclaimerDTO apiDTO) {
			JSONObject jobj = new JSONObject();	
          	Query query1 = getCurrentSession().createQuery("from EDT where ENTITY_ID = :instn_id")
	    			.setParameter("instn_id", apiDTO.getMerch_id());
	    	try {
	    		List<EDT> res1 = query1.list();
	    		if(res1.size()>0){
	    		jobj.put("EDT", res1);
	    		Gson gson = new Gson();
		    	String main_data = gson.toJson(jobj);
		    	apiDTO.setData(main_data);
		    	apiDTO.setRespCode("0000");
				apiDTO.setRespMsg("Data fetched successfully");
		 		}
	    	} catch(Exception e) {
	    		e.printStackTrace();
	    	}
		}
		public void fetchMerchantDisclaimerData(FetchMerchantDisclaimerDTO request) {
			JSONObject jobj = new JSONObject();	
          	Query query1 = getCurrentSession().createQuery("from EDT where ENTITY_ID = :instn_id")
	    			.setParameter("instn_id", request.getMerch_id());
          	List<EDT> edtList= query1.list();
          	try{
          		if(edtList.size()>0){
          		request.setDiclaimer_data(edtList.get(0).getData());	
          		request.setResp_code("0000");
		    	request.setResp_msg("Disclaimer fetched successfully");
          		}
          	}catch(Exception e){
          		e.printStackTrace();
          	}
		} 
		public void checkTenderExpiryMethod(CheckTenderExpiryDTO request) {
			log.info("tender id is :"+request.getTender_id());
			Boolean paymentFlag=false;
			Query query = getCurrentSession().createQuery("from MerchantTender where TENDER_ID= :tenderId")
	    			.setParameter("tenderId",request.getTender_id());
			 List<MerchantTender> tenderList= query.list();
			 if(tenderList.size()>0){
				 Query query1 = getCurrentSession().createQuery("from MerchantTender where TENDER_ID= :tenderId and end_date >= sysdate ")
			    			.setParameter("tenderId",request.getTender_id());
					List<MerchantTender> tenderList1= 	query1.list();
					if(tenderList1.size()>0){
						paymentFlag=true;
					}else{
						paymentFlag=false;
					}
			 }else{
				 paymentFlag=true;
			 }
			 log.info("payment flag is:"+paymentFlag);
			request.setAllowPaymentToTenderFlag(paymentFlag);
			request.setResp_code("0000");
			request.setResp_msg("Data fetched succesfully");
		}
		public ArrayList<Reference_Data_Table> getReference_data(String entity_id,String reference_type) throws PortalException{
			if(entity_id != null ){
				String query_str = "from Reference_Data_Table where entity_id = :fetch_for ";
				if(reference_type != null){
					query_str += " and reference_type = :reference_type";
				}
				Query query = getCurrentSession().createQuery(query_str);
				
				query.setParameter("fetch_for",entity_id);
				
				if(reference_type != null){
					query.setParameter("reference_type",reference_type);
				}
				return (ArrayList<Reference_Data_Table>) query.list();
			}else{
				log.info("Please provide entity id");
				return null;
			}
		}
		public ArrayList<HolidayTable> fetch_holiday_calander(String entity_id,
				String entity_type, String year) {
			String query_string = "from HolidayTable where 1 = 1 ";
			if(entity_id != null){
				query_string += " and entity_id =:entity_id ";
			}
			if(entity_type != null){
				query_string += " and entity_type =:entity_type ";
			}
			if(year != null ){
				query_string += " and year =:year ";
			}
			Query query = getCurrentSession().createQuery(query_string);
			if(entity_id != null){
				query.setParameter("entity_id",entity_id);
			}
			if(entity_type != null){
				query.setParameter("entity_type",entity_type);
			}
			if(year != null ){
				query.setParameter("year",year);
			}
			return (ArrayList<HolidayTable>) query.list();
		}
}
