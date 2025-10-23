package com.fonepaisa.portal.common;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.simple.JSONArray;

import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.LAT;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.dto.inquiry.LoanApplicationData;
import com.fonepaisa.portal.dto.process.LoanApplicationReqDTO;
import com.fonepaisa.portal.exception.PortalException;

public class LoanApplicationUtil {
	public static final Character LOAN_DISBURSED = 'D';
	public static final Character LOAN_APPROVED = 'A';
	public static final Character LOAN_REQUESTED = 'I';
	public static final String PARTY_MASTER = "PARTY_MASTER";
	public static final String MERCHANT_DATA = "MERCHANT_DATA";
	private static Logger log = Logger.getLogger(LoanApplicationUtil.class.getName());
	
	public static LAT fetchLAT(PortalSession portalSession,String loan_appln_no) {
		Query query = portalSession.getCoreSession().createQuery(" from LAT where loan_appln_no = :loan_appln_no")
				.setParameter("loan_appln_no", loan_appln_no);
		LAT lat = (LAT) query.uniqueResult();
		return lat;
	}
	
	public static List<LAT> fetchLATOnApplicantDetials(PortalSession portalSession,Character applicant_type,String applicant_id) {
		Query query = portalSession.getCoreSession().createQuery(" from LAT where applicant_type = :applicant_type"
				+ " and applicant_id = :applicant_id")
				.setParameter("applicant_type", applicant_type)
				.setParameter("applicant_id", applicant_id);
		@SuppressWarnings("unchecked")
		List<LAT> resultList = query.list();
		if(resultList == null || resultList.isEmpty()) {
			return null;
		}else {
			return resultList;
		}
	}
	public static List<LAT> fetchLATRequests(PortalSession portalSession,Character applicant_type,String applicant_id,
			String loan_req_from_date,String loan_req_end_date,String loan_appln_no,Character status,Integer max_records,
			String last_index) {
		
		StringBuffer whereClause = new StringBuffer(); 
		whereClause.append(" 1=1 ");
		if(applicant_type!=null){
			whereClause.append(" and applicant_type = :applicant_type ");
		}
		if(status!=null){
			whereClause.append(" and status_flg = :status ");
		}
		if(CommonUtil.isSet(applicant_id)) {
			whereClause.append(" and applicant_id = :applicant_id ");
		}
		if(CommonUtil.isSet(loan_req_from_date)) {
			whereClause.append(" and loan_req_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ");
		}
		if(CommonUtil.isSet(loan_req_end_date)) {
			whereClause.append(" and loan_req_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ");
		}
		if(CommonUtil.isSet(loan_appln_no)) {
			whereClause.append(" and loan_appln_no = :loan_appln_no ");
		}
		if(CommonUtil.isSet(last_index)) {
			whereClause.append(" and loan_appln_no < :last_index ");
		}
		Query query = portalSession.getCoreSession().createQuery(" from LAT as lat left outer join fetch "  
				+" lat.party_master as party_master"
				+" where "+whereClause+" order by loan_appln_no desc");
		if(max_records!=null) {
			query.setMaxResults(max_records);
		}
		if(applicant_type!=null){
			query.setParameter("applicant_type", applicant_type);
		}
		if(status!=null){
			query.setParameter("status", status);
		}
		if(CommonUtil.isSet(applicant_id)) {
			query.setParameter("applicant_id", applicant_id);
		}
		if(CommonUtil.isSet(loan_req_from_date)) {
			query.setParameter("from_date", loan_req_from_date);
		}
		if(CommonUtil.isSet(loan_req_end_date)) {
			query.setParameter("end_date", loan_req_end_date);
		}
		if(CommonUtil.isSet(loan_appln_no)) {
			query.setParameter("loan_appln_no", loan_appln_no);
		}
		if(CommonUtil.isSet(last_index)) {
			query.setParameter("last_index", last_index);
		}
		@SuppressWarnings("unchecked")
		List<LAT> resultList = query.list();
		if(resultList == null || resultList.isEmpty()) {
			return null;
		}else {
			return resultList;
		}
	}
	
	public static void commonLoanApplicationRequestorValidation(PortalSession portalSession,LoanApplicationReqDTO req)
			throws PortalException {
		if(req.getApplicant_type()!=null) {
			if(req.getApplicant_type().equals(Constants.PARTY_TYPE)) {
				PartyMaster pm = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, req.getInstn_id());
				if(pm==null) {
					throw new PortalException(PortalException.INVALID_INSTN_ID);
				}else {
					portalSession.storeObject(PARTY_MASTER, pm);
					req.setApplicant_id(pm.getParty_id());
				}
			}else if(req.getApplicant_type().equals(Constants.MERCHANT_TYPE)) {
				Merchant_Master_Table memt= MerchantUtil.fetchMerchant(portalSession, req.getInstn_id());
				if(memt==null) {
					throw new PortalException(PortalException.INVALID_INSTN_ID);
				}else {
					portalSession.storeObject(MERCHANT_DATA, memt);
					req.setApplicant_id(memt.getMerchant_id());
				}
			}else{
				throw new PortalException(PortalException.APPLICANT_TYPE_INVALID);
			}
		}else {
			throw new PortalException(PortalException.APPLICANT_TYPE_INVALID);
		}
	}
	public static void commonLoanApplicationDataValidation(PortalSession portalSession,LoanApplicationReqDTO req)
			throws PortalException {
		log.debug(" common loan validation for add and modify "+CommonUtil.createJsonStrFromObj(req));
		commonLoanApplicationRequestorValidation(portalSession, req);
		if(req.getAnnual_turnover()==null || req.getAnnual_turnover()<=0) {
			throw new PortalException(PortalException.INVALID_AMOUNT);
		}
		if(req.getAmount()==null || req.getAmount()<=0) {
			throw new PortalException(PortalException.INVALID_TURNOVER);
		}
		if(req.getTenure()==null || req.getTenure()>60 || req.getTenure()<1) {
			throw new PortalException(PortalException.INVALID_TENURE);
		}
		CommonUtil.validateNonMandatoryAlphaChar(req.getGstin(), TypeConstants.GSTIN_MAX_LENGTH, PortalException.INVALID_GSTIN_NUMBER);
		if(!CommonUtil.validatePanNum(req.getPan(), TypeConstants.PAN_NO_MAX_LENGTH)) {
			throw new PortalException(PortalException.INVALID_PAN);
		}
		CommonUtil.validateMandatoryMobile(req.getMobile_num(), PortalException.MOBILENUMBER_INVALID);
		if(CommonUtil.isSet(req.getEmail_id()) && !CommonUtil.validateEmail(req.getEmail_id(), TypeConstants.EMAIL_LENGTH)) {
			throw new PortalException(PortalException.INVALID_EMAIL_ID);
		}
		CommonUtil.validateMandatoryInput(req.getName(), TypeConstants.NAME_MAX_LENGTH, PortalException.NAME_INVALID);
		log.debug(" common loan validation for add and modify done "+CommonUtil.createJsonStrFromObj(req));
	}
	public static void validateLoanApplicationDataForCreate(PortalSession portalSession,LoanApplicationReqDTO req) 
			throws PortalException {
		commonLoanApplicationDataValidation(portalSession,req);
		req.setLoan_appl_no("");
		List<LAT> latList = fetchLATOnApplicantDetials(portalSession, req.getApplicant_type(), req.getApplicant_id());
		if(latList!=null) {
			log.debug(" lat records found so checking if any non disbursed requests exists");
			Iterator<LAT> itr = latList.iterator();
			while(itr.hasNext()) {
				LAT lat =  itr.next();
				if(!lat.getStatus_flg().equals(LOAN_DISBURSED)) {
					throw new PortalException(PortalException.LOAN_ALREADY_REQUESTED);	
				}
			}
		}else{
			log.debug("no existing lat records");
		}
	}
	public static void validateLoanApplicationDataForModfify(PortalSession portalSession,LoanApplicationReqDTO req) 
			throws PortalException {
		commonLoanApplicationDataValidation(portalSession,req);
		LAT lat = fetchLAT(portalSession, req.getLoan_appl_no());
		if(lat==null) {
			throw new PortalException(PortalException.INVALID_LOAN_APPLN_NO);
		}else {
			if(!lat.getApplicant_type().equals(req.getApplicant_type())){
				throw new PortalException(PortalException.INVALID_LOAN_APPLN_NO);				
			}
			if(!lat.getApplicant_id().equals(req.getApplicant_id())){
				throw new PortalException(PortalException.INVALID_LOAN_APPLN_NO);				
			}
			if(!lat.getStatus_flg().equals(LOAN_REQUESTED)) {
				throw new PortalException(PortalException.INVALID_LOAN_APPLN_NO);
			}
		}
	}
	public static void validateLoanApplicationDataForFetch(PortalSession portalSession,LoanApplicationReqDTO req) 
			throws PortalException {
		commonLoanApplicationRequestorValidation(portalSession, req);
	}
	public static void createLoanApplication(PortalSession portalSession,LoanApplicationReqDTO req) 
			throws PortalException {
		LAT  lat = new LAT();
		lat.setApplicant_type(req.getApplicant_type());
		lat.setApplicant_id(req.getApplicant_id());
		lat.setLoan_req_date(new java.sql.Date(DBUtil.getDBDate(portalSession).getTime()));
		lat.setAnnual_turnover(req.getAnnual_turnover());
		lat.setAmount(req.getAmount());
		lat.setTenure(req.getTenure());
		if(CommonUtil.isSet(req.getGstin())) {
			lat.setGstin(req.getGstin());
		}
		lat.setPan(req.getPan());
		lat.setMobile_num(req.getMobile_num());
		lat.setEmail_id(req.getEmail_id());
		lat.setName(req.getName());
		lat.setStatus_flg(LOAN_REQUESTED);
		lat.setMod_count(0);
		lat.setCreated_at(new Date());
		lat.setCreated_by(CommonUtil.getCurrentUser(req));
		lat.setLast_edited_at(new Date());
		lat.setLast_edited_by(CommonUtil.getCurrentUser(req));
		lat.setLoan_appln_no(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, Constants.LOAN_APPLICATION_SEQ).toString());
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, lat, Constants.INSERT);
		req.setLoan_appl_no(lat.getLoan_appln_no());
		sendNotifOnLatCreateOrModify(portalSession, lat, Constants.APPL_LOAN_REQUESTED_NOTIF, Constants.OPR_LOAN_REQUESTED_NOTIF);
		return;
	}
	
	public static void modifyLoanApplication(PortalSession portalSession,LoanApplicationReqDTO req) 
			throws PortalException {
		LAT lat = fetchLAT(portalSession, req.getLoan_appl_no());
		lat.setLoan_req_date(new java.sql.Date(DBUtil.getDBDate(portalSession).getTime()));
		lat.setAnnual_turnover(req.getAnnual_turnover());
		lat.setAmount(req.getAmount());
		lat.setTenure(req.getTenure());
		if(CommonUtil.isSet(req.getGstin())) {
			lat.setGstin(req.getGstin());
		}
		lat.setPan(req.getPan());
		lat.setMobile_num(req.getMobile_num());
		lat.setEmail_id(req.getEmail_id());
		lat.setName(req.getName());
		lat.setStatus_flg(LOAN_REQUESTED);
		lat.setLast_edited_at(new Date());
		lat.setLast_edited_by(CommonUtil.getCurrentUser(req));
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, lat, Constants.MODIFY);
		sendNotifOnLatCreateOrModify(portalSession, lat, Constants.APPL_LOAN_REQUEST_MODIFIED_NOTIF, Constants.OPR_LOAN_REQUEST_MODIFIED_NOTIF);
		return;
	}
	public static void fetchLoanApplication(PortalSession portalSession,LoanApplicationReqDTO req) 
			throws PortalException {
		List<LAT> latList = fetchLATOnApplicantDetials(portalSession, req.getApplicant_type(), req.getApplicant_id());
		if(latList!=null) {
			log.debug("lat records found so checking if any non disbursed requests exists");
			Iterator<LAT> itr = latList.iterator();
			while(itr.hasNext()) {
				LAT lat =  itr.next();
				if(lat.getStatus_flg().equals(LOAN_DISBURSED)) {
					continue;	
				}else {
					req.setAnnual_turnover(lat.getAnnual_turnover());
					req.setAmount(lat.getAmount());
					req.setTenure(lat.getTenure());
					if(CommonUtil.isSet(lat.getGstin())) {
						req.setGstin(lat.getGstin());
					}
					req.setPan(lat.getPan());
					req.setMobile_num(lat.getMobile_num());
					req.setEmail_id(lat.getEmail_id());
					req.setName(lat.getName());
					req.setLoan_appl_no(lat.getLoan_appln_no());
					req.setStatus(lat.getStatus_flg());
					return;
				}
			}
		}else{
			log.debug("no existing lat records");
		}
		if(req.getApplicant_type().equals(Constants.PARTY_TYPE)) {
			PartyMaster pm = (PartyMaster) portalSession.getObject(PARTY_MASTER);
			req.setMobile_num(pm.getMobile_no());
			req.setEmail_id(pm.getEmail());
		}else if(req.getApplicant_type().equals(Constants.MERCHANT_TYPE)) {
			Merchant_Master_Table memt = (Merchant_Master_Table) portalSession.getObject(MERCHANT_DATA);
			req.setMobile_num(memt.getBusiness_contact_mobile());
			req.setEmail_id(memt.getBusiness_contact_email());
		}
		return;
	}	
	
	@SuppressWarnings("unchecked")
	public static void sendNotifOnLatCreateOrModify(PortalSession portalSession,LAT lat,String cons_notif_id
			,String oper_notif_id){
		
		JSONArray notifCoordinates = new JSONArray();
		if(CommonUtil.isSet(lat.getMobile_num())) {
	        NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
	        coordinate1.setType("M");
	        coordinate1.setId_1(lat.getMobile_num());
	        notifCoordinates.add(coordinate1);
		}
		if(CommonUtil.isSet(lat.getEmail_id())) {
	        NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
	        coordinate1.setType("E");
	        coordinate1.setId_1(lat.getEmail_id());
	        notifCoordinates.add(coordinate1);
		}
		CommonUtil.asyncSendToNotificationServer(CommonUtil.createJsonObjFromObj(lat), 
				notifCoordinates, cons_notif_id, null);
		CommonUtil.asyncSendOperationEmail(CommonUtil.createJsonObjFromObj(lat), oper_notif_id);
	}
	public static ArrayList<LoanApplicationData> mapFetchData(ArrayList<LAT> latList,PortalSession portalSession){
		Iterator<LAT> itr = latList.iterator();
		ArrayList<LoanApplicationData> mappedData = new ArrayList<LoanApplicationData>();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT); 
		while(itr.hasNext()){
			LAT lat  = itr.next();
			LoanApplicationData loanApplicationData = new LoanApplicationData();
			
			if(CommonUtil.isSet(lat.getLoan_appln_no())){
			  loanApplicationData.setLoan_appln_no(lat.getLoan_appln_no());  
			}
			if(lat.getLoan_req_date()!=null){
			  loanApplicationData.setLoan_req_date(sdf.format(lat.getLoan_req_date()));  
			}
			if(lat.getLoan_approved_date()!=null){
			  loanApplicationData.setLoan_approved_date(sdf.format(lat.getLoan_approved_date()));  
			}
			if(lat.getLoan_disbursed_date()!=null){
			  loanApplicationData.setLoan_disbursed_date(sdf.format(lat.getLoan_disbursed_date()));  
			}
			if(lat.getApplicant_type()!=null){
			  loanApplicationData.setApplicant_type(lat.getApplicant_type());
			  if(lat.getApplicant_type().equals(Constants.PARTY_TYPE)) {
				  loanApplicationData.setParty_data(PartyMasterUtil.mapPartyData(portalSession, lat.getParty_master()));
			  }else if(lat.getApplicant_type().equals(Constants.MERCHANT_TYPE)) {
				  if(CommonUtil.isSet(lat.getApplicant_id())){
					  loanApplicationData.setMerchant_name(CommonUtil.getMerchant_Name(lat.getApplicant_id()));
				  }
			  }
			}
			if(CommonUtil.isSet(lat.getApplicant_id())){
			  loanApplicationData.setApplicant_id(lat.getApplicant_id());  
			}
			if(lat.getAnnual_turnover()!=null){
				  loanApplicationData.setAnnual_turnover(lat.getAnnual_turnover());  
			}
			if(lat.getAmount()!=null){
			  loanApplicationData.setAmount(lat.getAmount());  
			}
			if(lat.getTenure()!=null){
			  loanApplicationData.setTenure(lat.getTenure());  
			}
			if(CommonUtil.isSet(lat.getGstin())){
			  loanApplicationData.setGstin(lat.getGstin());  
			}
			if(CommonUtil.isSet(lat.getPan())){
			  loanApplicationData.setPan(lat.getPan());  
			}
			if(CommonUtil.isSet(lat.getMobile_num())){
			  loanApplicationData.setMobile_num(lat.getMobile_num());  
			}
			if(CommonUtil.isSet(lat.getEmail_id())){
			  loanApplicationData.setEmail_id(lat.getEmail_id());  
			}
			if(CommonUtil.isSet(lat.getName())){
			  loanApplicationData.setName(lat.getName());  
			}
			if(lat.getStatus_flg()!=null){
			  loanApplicationData.setStatus_flg(lat.getStatus_flg());  
			}
			if(lat.getMod_count()!=null){
			  loanApplicationData.setMod_count(lat.getMod_count());  
			}
			if(CommonUtil.isSet(lat.getCreated_by())){
			  loanApplicationData.setCreated_by(lat.getCreated_by());  
			}
			if(lat.getCreated_at()!=null){
			  loanApplicationData.setCreated_at(sdf.format(lat.getCreated_at()));  
			}
			if(CommonUtil.isSet(lat.getLast_edited_by())){
			  loanApplicationData.setLast_edited_by(lat.getLast_edited_by());  
			}
			if(lat.getLast_edited_at()!=null){
			  loanApplicationData.setLast_edited_at(sdf.format(lat.getLast_edited_at()));  
			}			
			mappedData.add(loanApplicationData);
		}
		return mappedData;
	}
}
