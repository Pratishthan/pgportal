package com.fonepaisa.portal.common;

import java.security.MessageDigest;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.db.core.Reference_Data_Table;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.db.core.User_wallet_details;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.process.AddUserVO;
import com.fonepaisa.portal.dto.process.CreateSingleUserForMerchDTO;
import com.fonepaisa.portal.dto.process.FarmerDataForDW;
import com.fonepaisa.portal.dto.process.UserDetailsObj;
import com.fonepaisa.portal.exception.PortalException;

@Component
public class UserUtil {
	private static Logger log = Logger.getLogger(UserUtil.class);
	
	
	public static String getUserId(PortalSession portalSession, String instnId, String fmtUserId) throws PortalException{
		Query query = portalSession.getCoreSession().createQuery(
				"from Uaut_Table where user_instn_Id = :user_instn_id and fmt_user_id = :fmt_user_id");
		query.setParameter("user_instn_id", instnId);
		query.setParameter("fmt_user_id", fmtUserId);
		@SuppressWarnings("unchecked")
		List<Uaut_Table> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		Iterator<Uaut_Table> itr = resultList.iterator();
		Uaut_Table user = null;
		if (itr.hasNext()) {
			user = itr.next();
		}
		if (user == null) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		return user.getUser_Id();
	}

	public static String getFmtUserId(PortalSession portalSession, String instnId, String userId) throws PortalException{
		Query query = portalSession.getCoreSession().createQuery(
				"from Uaut_Table where user_instn_Id = :user_instn_id and user_id = :user_id");
		query.setParameter("user_instn_id", instnId);
		query.setParameter("user_id", userId);
		@SuppressWarnings("unchecked")
		List<Uaut_Table> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		Iterator<Uaut_Table> itr = resultList.iterator();
		Uaut_Table user = null;
		if (itr.hasNext()) {
			user = itr.next();
		}
		if (user == null) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		return user.getFmt_user_id();
	}
	public static Uaut_Table getUserDetails(PortalSession portalSession, String instnId, String userId) throws PortalException{
		Query query = portalSession.getCoreSession().createQuery(
				"from Uaut_Table where user_instn_Id = :user_instn_id and user_Id = :user_id");
		query.setParameter("user_instn_id", instnId);
		query.setParameter("user_id", userId);
		@SuppressWarnings("unchecked")
		List<Uaut_Table> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		Iterator<Uaut_Table> itr = resultList.iterator();
		Uaut_Table user = null;
		if (itr.hasNext()) {
			user = itr.next();
		}
		if (user == null) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		return user;
	}
	
	public static Uaut_Table getUserDetailsOnFMTID(PortalSession portalSession, String instnId, String fmtUserId) throws PortalException{
		Query query = portalSession.getCoreSession().createQuery(
				"from Uaut_Table where user_instn_Id = :user_instn_id and fmt_user_id = :fmt_user_id");
		query.setParameter("user_instn_id", instnId);
		query.setParameter("fmt_user_id", fmtUserId);
		@SuppressWarnings("unchecked")
		List<Uaut_Table> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		Iterator<Uaut_Table> itr = resultList.iterator();
		Uaut_Table user = null;
		if (itr.hasNext()) {
			user = itr.next();
		}
		if (user == null) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		return user;
	}
	
	public static User_wallet_details getUserWalletDetailsOnFMTID(PortalSession portalSession, String instnId, String fmtUserId) throws PortalException{
		Query query = portalSession.getCoreSession().createQuery(
				"from User_wallet_details where user_instn_Id = :user_instn_id and fmt_user_id = :fmt_user_id");
		query.setParameter("user_instn_id", instnId);
		query.setParameter("fmt_user_id", fmtUserId);
		@SuppressWarnings("unchecked")
		List<User_wallet_details> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		Iterator<User_wallet_details> itr = resultList.iterator();
		User_wallet_details user = null;
		if (itr.hasNext()) {
			user = itr.next();
		}
		if (user == null) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		return user;
	}

	public static List<Uaut_Table> getUserDetailsOnMobileNum(PortalSession portalSession, String instnId, String mobile_num) throws PortalException{
		Query query = portalSession.getCoreSession().createQuery(
				"from Uaut_Table where user_instn_Id = :user_instn_id and mobile_num = :mobile_num");
		query.setParameter("user_instn_id", instnId);
		query.setParameter("mobile_num", mobile_num);
		@SuppressWarnings("unchecked")
		List<Uaut_Table> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.NO_USERS_FOR_MOBILE_NUM);
		}
		return resultList;
	}
	
	public static List<User_wallet_details> getUserWalletDetailsOnMobileNum(PortalSession portalSession, String instnId, String mobile_num) throws PortalException{
		Query query = portalSession.getCoreSession().createQuery(
				"from User_wallet_details where user_instn_Id = :user_instn_id and mobile_num = :mobile_num");
		query.setParameter("user_instn_id", instnId);
		query.setParameter("mobile_num", mobile_num);
		@SuppressWarnings("unchecked")
		List<User_wallet_details> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.NO_USERS_FOR_MOBILE_NUM);
		}
		return resultList;
	}
	
	public static List<Uaut_Table> getUserDetailsOnDateRange(PortalSession portalSession,
			String instnId, String fromDate,String endDate,String roles) throws PortalException{
		String queryStr = "";
		if (CommonUtil.isSet(fromDate)){
			queryStr+=" and enroll_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if (CommonUtil.isSet(endDate)){
			queryStr+=" and enroll_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if (CommonUtil.isSet(roles)){
			queryStr+=" and roles in (:roles)";	
		}
		Query query = portalSession.getCoreSession().createQuery(
				"from Uaut_Table where user_instn_Id = :user_instn_id  "+queryStr);
		query.setParameter("user_instn_id", instnId);
		if (CommonUtil.isSet(fromDate)){
			query.setParameter("from_date", fromDate);
		}
		if (CommonUtil.isSet(endDate)){
			query.setParameter("end_date", endDate);	
		}
		if (CommonUtil.isSet(roles)){
			String[] arr = roles.split(Pattern.quote(","));
			query.setParameterList("roles", arr);
		}
		
		@SuppressWarnings("unchecked")
		List<Uaut_Table> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		return resultList;
	}
	
	public static List<User_wallet_details> getUserWalletDetailsOnDateRange(PortalSession portalSession,
			String instnId, String fromDate,String endDate,String roles) throws PortalException{
		String queryStr = "";
		if (CommonUtil.isSet(fromDate)){
			queryStr+=" and enroll_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if (CommonUtil.isSet(endDate)){
			queryStr+=" and enroll_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if (CommonUtil.isSet(roles)){
			queryStr+=" and roles in (:roles)";	
		}
		Query query = portalSession.getCoreSession().createQuery(
				"from User_wallet_details where user_instn_Id = :user_instn_id  "+queryStr);
		query.setParameter("user_instn_id", instnId);
		if (CommonUtil.isSet(fromDate)){
			query.setParameter("from_date", fromDate);
		}
		if (CommonUtil.isSet(endDate)){
			query.setParameter("end_date", endDate);	
		}
		if (CommonUtil.isSet(roles)){
			String[] arr = roles.split(Pattern.quote(","));
			query.setParameterList("roles", arr);
		}
		
		@SuppressWarnings("unchecked")
		List<User_wallet_details> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		return resultList;
	}

	public static Boolean checkIfUserActive(PortalSession portalSession,String instnId,String fmtUserId ) throws PortalException {
		Uaut_Table uaut = getUserDetailsOnFMTID(portalSession, instnId, fmtUserId);
		Date curDate    = new Date(System.currentTimeMillis());
		if(uaut.getInactive_from_date()==null){
			return true;
		}else{
			if(curDate.compareTo(uaut.getInactive_from_date())>=0){
				return false;
			}else{
				return true;
			}
		}
	}
	public static Boolean activateUser(PortalSession portalSession,String instnId,String fmtUserId,
			CommonRequestDTO req){
	    	Query query = portalSession.getCoreSession().
	    			createSQLQuery("update USER_AUTH_TABLE set active_from_date = sysdate,"
	    					+ " inactive_from_date = null,"
	    					+ " last_edited_at = :upd_at,last_edited_by = :upd_by,"
	    					+ " mod_count = mod_count+1"
	    					+ " where fmt_user_id =  :fmt_id "
	    					+ " and user_instn_Id = :user_instn_id");
		    query.setParameter("fmt_id", fmtUserId);
		    query.setParameter("user_instn_id", instnId);
		    query.setDate("upd_at", new Date(System.currentTimeMillis()));
		    query.setParameter("upd_by",CommonUtil.getCurrentUser(req));
		    int result = query.executeUpdate();
			if (result == 0) {
				return false;
			}else{
				wallet_account_master wam =   WalletUtil.fetchWallet(portalSession,instnId,fmtUserId);
				if(wam!=null) {
				  if(WalletUtil.activateWallet(portalSession, instnId, fmtUserId, req)) {
					  return true;  
				  }else {
					  return false;
				  }
				}
				return true;
			}
	}
	public static Boolean deactivateUser(PortalSession portalSession,String instnId,String fmtUserId,
			CommonRequestDTO req){
	    	Query query = portalSession.getCoreSession().
	    			createSQLQuery("update USER_AUTH_TABLE set inactive_from_date = sysdate,"
	    					+ " active_from_date = null,"
	    					+ " last_edited_at = :upd_at,last_edited_by = :upd_by,"
	    					+ " mod_count = mod_count+1"
	    					+ " where fmt_user_id =  :fmt_id "
	    					+ " and user_instn_Id = :user_instn_id");
		    query.setParameter("fmt_id", fmtUserId);
		    query.setParameter("user_instn_id", instnId);
		    query.setDate("upd_at", new Date(System.currentTimeMillis()));
		    query.setParameter("upd_by",CommonUtil.getCurrentUser(req));
		    int result = query.executeUpdate();
			if (result == 0) {
				return false;
			}else{
				wallet_account_master wam =   WalletUtil.fetchWallet(portalSession,instnId,fmtUserId);
				if(wam!=null) {
				  if(WalletUtil.activateWallet(portalSession, instnId, fmtUserId, req)) {
					  return true;  
				  }else {
					  return false;
				  }
				}
				return true;
			}
	}
	public static ArrayList<FarmerDataForDW> mapFarmerDataForDw(PortalSession portalSession, ArrayList<UserDetailsObj> users) {
		
		ArrayList<FarmerDataForDW> mappedArray = new ArrayList<FarmerDataForDW>();
	 	Iterator<UserDetailsObj> iterator_resultList = users.iterator();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_RESP_FORMAT);
		SimpleDateFormat edf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
		while(iterator_resultList.hasNext()){
			UserDetailsObj uaut_rec   = iterator_resultList.next();
			FarmerDataForDW mappedObj = new FarmerDataForDW(); 
			if(CommonUtil.isSet(uaut_rec.getAadhaar_no())){
			    mappedObj.setRegistration_no(uaut_rec.getAadhaar_no());
			}
			if(CommonUtil.isSet(uaut_rec.getUser_first_name())){
			    mappedObj.setName(uaut_rec.getUser_first_name());
			}
			if(CommonUtil.isSet(uaut_rec.getUser_district())){
			    mappedObj.setDistrict_name(uaut_rec.getUser_district());
			}
			if(CommonUtil.isSet(uaut_rec.getBlock_name())){
			    mappedObj.setBlock_name(uaut_rec.getBlock_name());
			}
			if(CommonUtil.isSet(uaut_rec.getMobile_num())){
				mappedObj.setMobile_no(uaut_rec.getMobile_num());
			}
			if(CommonUtil.isSet(uaut_rec.getStatus())){
				mappedObj.setStatus(uaut_rec.getStatus());
			}
			if(CommonUtil.isSet(uaut_rec.getEnroll_date())){
				try {
					mappedObj.setCreated_date(sdf.format(edf.parse(uaut_rec.getEnroll_date())));
				} catch (ParseException e) {
					e.printStackTrace();
				}
			}
			mappedArray.add(mappedObj);
		}
		return mappedArray;
	}

	
	public static ArrayList<UserDetailsObj> mapUserData(PortalSession portalSession,
			ArrayList<Uaut_Table> reqs){
		ArrayList<UserDetailsObj> mappedArray = new ArrayList<UserDetailsObj>();
	 	Iterator<Uaut_Table> iterator_resultList = reqs.iterator();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
		
		while(iterator_resultList.hasNext()){
				Uaut_Table uaut_rec = iterator_resultList.next();
				UserDetailsObj mappedObj = new UserDetailsObj();
				if(uaut_rec.getUser_instn_Id() !=null){
				    mappedObj.setUser_instn_Id(uaut_rec.getUser_instn_Id());
				}
				if(uaut_rec.getUser_Id() !=null){
				    mappedObj.setUser_Id(uaut_rec.getUser_Id());
				}
				if(uaut_rec.getFmt_user_id() !=null){
				    mappedObj.setFmt_user_id(uaut_rec.getFmt_user_id());
				}
				if(uaut_rec.getDisable_flg() !=null){
				    mappedObj.setDisable_flg(uaut_rec.getDisable_flg());
				}
				if(uaut_rec.getU_passwd() !=null){
					mappedObj.setU_passwd(uaut_rec.getU_passwd());
				}
				if(uaut_rec.getU_passwd() !=null){
					mappedObj.setU_passwd(uaut_rec.getU_passwd());
				}
				if(uaut_rec.getPasswd_salt() !=null){
					mappedObj.setPasswd_salt(uaut_rec.getPasswd_salt());
				}
				if(uaut_rec.getT_passwd() !=null){
					mappedObj.setT_passwd(uaut_rec.getT_passwd());
				}
				if(uaut_rec.getPrimary_dev_id() !=null){
					mappedObj.setPrimary_dev_id(uaut_rec.getPrimary_dev_id());
				}
				if(uaut_rec.getLast_login_dev_type() !=null){
					mappedObj.setLast_login_dev_type(uaut_rec.getLast_login_dev_type());
				}
				if(uaut_rec.getLast_login_dev_id() !=null){
					mappedObj.setLast_login_dev_id(uaut_rec.getLast_login_dev_id());
				}
				if(uaut_rec.getLast_login_date_time() !=null){
					mappedObj.setLast_login_date_time(sdf.format(uaut_rec.getLast_login_date_time()));
				}
				if(uaut_rec.getNo_of_invalid_attempts() !=null){
					mappedObj.setNo_of_invalid_attempts(uaut_rec.getNo_of_invalid_attempts());
				}
				if(uaut_rec.getNo_of_invalid_otp_attempts() !=null){
					mappedObj.setNo_of_invalid_otp_attempts(uaut_rec.getNo_of_invalid_otp_attempts());
				}
				if(uaut_rec.getActive_from_date() !=null){
					Date active_from_date = new Date(uaut_rec.getActive_from_date().getTime()); 
					String active_date_str = sdf.format(active_from_date);
				    mappedObj.setActive_from_date(active_date_str);
				    Date current_date = new Date(System.currentTimeMillis()); 
				    if(current_date.compareTo(active_from_date)>0){
				    	mappedObj.setStatus(Constants.ACTIVE_USER);
				    }else{
				    	mappedObj.setStatus(Constants.DEACTIVATED_USER);
				    }
				}else{
					mappedObj.setStatus(Constants.DEACTIVATED_USER);
				}
				if(uaut_rec.getInactive_from_date() !=null){
					mappedObj.setInactive_from_date(sdf.format(uaut_rec.getInactive_from_date()));
				}
				if(uaut_rec.getLast_passwd_change_date() !=null){
					mappedObj.setLast_passwd_change_date(sdf.format(uaut_rec.getLast_passwd_change_date()));
				}
				if(uaut_rec.getForce_passwd_change_flag() !=null){
					mappedObj.setForce_passwd_change_flag(uaut_rec.getForce_passwd_change_flag());
				}
				if(uaut_rec.getOld_passwords() !=null){
					mappedObj.setOld_passwords(uaut_rec.getOld_passwords());
				}
				if(uaut_rec.getNew_user_flag() !=null){
					mappedObj.setNew_user_flag(uaut_rec.getNew_user_flag());
				}
				if(uaut_rec.getUser_first_name() !=null){
				    mappedObj.setUser_first_name(uaut_rec.getUser_first_name());
				}
				if(uaut_rec.getUser_last_name() !=null){
				    mappedObj.setUser_last_name(uaut_rec.getUser_last_name());
				}
				if(uaut_rec.getUser_address1() !=null){
					mappedObj.setUser_address1(uaut_rec.getUser_address1());
				}
				if(uaut_rec.getUser_address2() !=null){
					mappedObj.setUser_address2(uaut_rec.getUser_address2());
				}
				if(uaut_rec.getUser_city() !=null){
					mappedObj.setUser_city(uaut_rec.getUser_city());
				}
				if(uaut_rec.getUser_state() !=null){
					mappedObj.setUser_state(uaut_rec.getUser_state());
				}
				if(uaut_rec.getUser_country() !=null){
					mappedObj.setUser_country(uaut_rec.getUser_country());
				}
				if(uaut_rec.getUser_pincode() !=null){
					mappedObj.setUser_pincode(uaut_rec.getUser_pincode());
				}
				if(uaut_rec.getLang_code() !=null){
					mappedObj.setLang_code(uaut_rec.getLang_code());
				}
				if(uaut_rec.getMobile_num() !=null){
				    mappedObj.setMobile_num(uaut_rec.getMobile_num());
				}
				if(uaut_rec.getEmail_id() !=null){
					mappedObj.setEmail_id(uaut_rec.getEmail_id());
				}
				if(uaut_rec.getLast_login_sess_id() !=null){
					mappedObj.setLast_login_sess_id(uaut_rec.getLast_login_sess_id());
				}
				if(uaut_rec.getEnroll_date() !=null){
					mappedObj.setEnroll_date(sdf.format(uaut_rec.getEnroll_date()));
				}
				if(uaut_rec.getStore_id() !=null){
					mappedObj.setStore_id(uaut_rec.getStore_id());
				}
				if(uaut_rec.getTnc_status() !=null){
					mappedObj.setTnc_status(uaut_rec.getTnc_status());
				}
				if(uaut_rec.getLang() !=null){
					mappedObj.setLang(uaut_rec.getLang());
				}
				if(uaut_rec.getHotp_key() !=null){
					mappedObj.setHotp_key(uaut_rec.getHotp_key());
				}
				if(uaut_rec.getVerified_hotps() !=null){
					mappedObj.setVerified_hotps(uaut_rec.getVerified_hotps());
				}
				if(uaut_rec.getRoles() !=null){
				    mappedObj.setRoles(uaut_rec.getRoles());
				}
				if(uaut_rec.getUser_category() !=null){
				    mappedObj.setUser_category(uaut_rec.getUser_category());
				}
				if(uaut_rec.getUser_category_desc() !=null){
				    mappedObj.setUser_category_desc(uaut_rec.getUser_category_desc());
				}
				if(uaut_rec.getAadhaar_no() !=null){
					mappedObj.setAadhaar_no(uaut_rec.getAadhaar_no());
				}
				if(uaut_rec.getUser_district() !=null){
					mappedObj.setUser_district(uaut_rec.getUser_district());
				}
				if(uaut_rec.getBlock_name() !=null){
					mappedObj.setBlock_name(uaut_rec.getBlock_name());
				}
				if(uaut_rec.getMod_count() !=null){
					mappedObj.setMod_count(uaut_rec.getMod_count());
				}
				if(uaut_rec.getCreated_by() !=null){
					mappedObj.setCreated_by(uaut_rec.getCreated_by());
				}
				if(uaut_rec.getCreated_at() !=null){
					mappedObj.setCreated_at(sdf.format(uaut_rec.getCreated_at()));
				}
				if(uaut_rec.getLast_edited_by() !=null){
					mappedObj.setLast_edited_by(uaut_rec.getLast_edited_by());
				}
				if(uaut_rec.getLast_edited_at() !=null){
					mappedObj.setLast_edited_at(sdf.format(uaut_rec.getLast_edited_at()));
				}
				mappedArray.add(mappedObj);
		}
		return mappedArray;
	}
	
	
	
	public static ArrayList<UserDetailsObj> mapUserWalletData(PortalSession portalSession,
			ArrayList<User_wallet_details> userList){
		ArrayList<UserDetailsObj> mappedArray = new ArrayList<UserDetailsObj>();
	 	Iterator<User_wallet_details> iterator_resultList = userList.iterator();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
		
		while(iterator_resultList.hasNext()){
				User_wallet_details uaut_rec = iterator_resultList.next();
				UserDetailsObj mappedObj = new UserDetailsObj();
				if(uaut_rec.getUser_instn_Id() !=null){
				    mappedObj.setUser_instn_Id(uaut_rec.getUser_instn_Id());
				}
				if(uaut_rec.getUser_Id() !=null){
				    mappedObj.setUser_Id(uaut_rec.getUser_Id());
				}
				if(uaut_rec.getFmt_user_id() !=null){
				    mappedObj.setFmt_user_id(uaut_rec.getFmt_user_id());
				}
				if(uaut_rec.getDisable_flg() !=null){
				    mappedObj.setDisable_flg(uaut_rec.getDisable_flg());
				}
				if(uaut_rec.getU_passwd() !=null){
					mappedObj.setU_passwd(uaut_rec.getU_passwd());
				}
				if(uaut_rec.getU_passwd() !=null){
					mappedObj.setU_passwd(uaut_rec.getU_passwd());
				}
				if(uaut_rec.getPasswd_salt() !=null){
					mappedObj.setPasswd_salt(uaut_rec.getPasswd_salt());
				}
				if(uaut_rec.getT_passwd() !=null){
					mappedObj.setT_passwd(uaut_rec.getT_passwd());
				}
				if(uaut_rec.getPrimary_dev_id() !=null){
					mappedObj.setPrimary_dev_id(uaut_rec.getPrimary_dev_id());
				}
				if(uaut_rec.getLast_login_dev_type() !=null){
					mappedObj.setLast_login_dev_type(uaut_rec.getLast_login_dev_type());
				}
				if(uaut_rec.getLast_login_dev_id() !=null){
					mappedObj.setLast_login_dev_id(uaut_rec.getLast_login_dev_id());
				}
				if(uaut_rec.getLast_login_date_time() !=null){
					mappedObj.setLast_login_date_time(sdf.format(uaut_rec.getLast_login_date_time()));
				}
				if(uaut_rec.getNo_of_invalid_attempts() !=null){
					mappedObj.setNo_of_invalid_attempts(uaut_rec.getNo_of_invalid_attempts());
				}
				if(uaut_rec.getNo_of_invalid_otp_attempts() !=null){
					mappedObj.setNo_of_invalid_otp_attempts(uaut_rec.getNo_of_invalid_otp_attempts());
				}
				if(uaut_rec.getActive_from_date() !=null){
					Date active_from_date = new Date(uaut_rec.getActive_from_date().getTime()); 
					String active_date_str = sdf.format(active_from_date);
				    mappedObj.setActive_from_date(active_date_str);
				    Date current_date = new Date(System.currentTimeMillis()); 
				    if(current_date.compareTo(active_from_date)>0){
				    	if(uaut_rec.getLast_tran_date()!=null){
				    		mappedObj.setStatus(Constants.ACTIVE_USER);	
				    	}else{
				    		mappedObj.setStatus(Constants.INACTIVE_USER);
				    	}
				    }else{
				    	mappedObj.setStatus(Constants.DEACTIVATED_USER);
				    }
				}else{
					mappedObj.setStatus(Constants.DEACTIVATED_USER);
				}
				if(uaut_rec.getInactive_from_date() !=null){
					mappedObj.setInactive_from_date(sdf.format(uaut_rec.getInactive_from_date()));
				}
				if(uaut_rec.getLast_passwd_change_date() !=null){
					mappedObj.setLast_passwd_change_date(sdf.format(uaut_rec.getLast_passwd_change_date()));
				}
				if(uaut_rec.getForce_passwd_change_flag() !=null){
					mappedObj.setForce_passwd_change_flag(uaut_rec.getForce_passwd_change_flag());
				}
				if(uaut_rec.getOld_passwords() !=null){
					mappedObj.setOld_passwords(uaut_rec.getOld_passwords());
				}
				if(uaut_rec.getNew_user_flag() !=null){
					mappedObj.setNew_user_flag(uaut_rec.getNew_user_flag());
				}
				if(uaut_rec.getUser_first_name() !=null){
				    mappedObj.setUser_first_name(uaut_rec.getUser_first_name());
				}
				if(uaut_rec.getUser_last_name() !=null){
				    mappedObj.setUser_last_name(uaut_rec.getUser_last_name());
				}
				if(uaut_rec.getUser_address1() !=null){
					mappedObj.setUser_address1(uaut_rec.getUser_address1());
				}
				if(uaut_rec.getUser_address2() !=null){
					mappedObj.setUser_address2(uaut_rec.getUser_address2());
				}
				if(uaut_rec.getUser_city() !=null){
					mappedObj.setUser_city(uaut_rec.getUser_city());
				}
				if(uaut_rec.getUser_state() !=null){
					mappedObj.setUser_state(uaut_rec.getUser_state());
				}
				if(uaut_rec.getUser_country() !=null){
					mappedObj.setUser_country(uaut_rec.getUser_country());
				}
				if(uaut_rec.getUser_pincode() !=null){
					mappedObj.setUser_pincode(uaut_rec.getUser_pincode());
				}
				if(uaut_rec.getLang_code() !=null){
					mappedObj.setLang_code(uaut_rec.getLang_code());
				}
				if(uaut_rec.getMobile_num() !=null){
				    mappedObj.setMobile_num(uaut_rec.getMobile_num());
				}
				if(uaut_rec.getEmail_id() !=null){
					mappedObj.setEmail_id(uaut_rec.getEmail_id());
				}
				if(uaut_rec.getLast_login_sess_id() !=null){
					mappedObj.setLast_login_sess_id(uaut_rec.getLast_login_sess_id());
				}
				if(uaut_rec.getEnroll_date() !=null){
					mappedObj.setEnroll_date(sdf.format(uaut_rec.getEnroll_date()));
				}
				if(uaut_rec.getStore_id() !=null){
					mappedObj.setStore_id(uaut_rec.getStore_id());
				}
				if(uaut_rec.getTnc_status() !=null){
					mappedObj.setTnc_status(uaut_rec.getTnc_status());
				}
				if(uaut_rec.getLang() !=null){
					mappedObj.setLang(uaut_rec.getLang());
				}
				if(uaut_rec.getHotp_key() !=null){
					mappedObj.setHotp_key(uaut_rec.getHotp_key());
				}
				if(uaut_rec.getVerified_hotps() !=null){
					mappedObj.setVerified_hotps(uaut_rec.getVerified_hotps());
				}
				if(uaut_rec.getRoles() !=null){
				    mappedObj.setRoles(uaut_rec.getRoles());
				}
				if(uaut_rec.getUser_category() !=null){
				    mappedObj.setUser_category(uaut_rec.getUser_category());
				}
				if(uaut_rec.getUser_category_desc() !=null){
				    mappedObj.setUser_category_desc(uaut_rec.getUser_category_desc());
				}
				if(uaut_rec.getAadhaar_no() !=null){
					mappedObj.setAadhaar_no(uaut_rec.getAadhaar_no());
				}
				if(uaut_rec.getUser_district() !=null){
					mappedObj.setUser_district(uaut_rec.getUser_district());
				}
				if(uaut_rec.getBlock_name() !=null){
					mappedObj.setBlock_name(uaut_rec.getBlock_name());
				}
				if(uaut_rec.getMod_count() !=null){
					mappedObj.setMod_count(uaut_rec.getMod_count());
				}
				if(uaut_rec.getCreated_by() !=null){
					mappedObj.setCreated_by(uaut_rec.getCreated_by());
				}
				if(uaut_rec.getCreated_at() !=null){
					mappedObj.setCreated_at(sdf.format(uaut_rec.getCreated_at()));
				}
				if(uaut_rec.getLast_edited_by() !=null){
					mappedObj.setLast_edited_by(uaut_rec.getLast_edited_by());
				}
				if(uaut_rec.getLast_edited_at() !=null){
					mappedObj.setLast_edited_at(sdf.format(uaut_rec.getLast_edited_at()));
				}
				mappedArray.add(mappedObj);
		}
		return mappedArray;
	}

	public static void validateAddUserData(PortalSession portalSession, AddUserVO rec,
			CommonRequestDTO request) throws PortalException {
		CommonUtil.validateMandatoryInput(rec.getId(), TypeConstants.USER_ID_LENGTH, PortalException.USER_ID_INVALID);
		rec.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request, rec.getMerchant_id()));
		try{
			getUserDetailsOnFMTID(portalSession, rec.getMerchant_id(), rec.getId());
			throw new PortalException(PortalException.DUPLICATE_USER_ID);
		}catch(PortalException e) {
			if(e.getMessage().equals(PortalException.USER_ID_INVALID)) {
				log.debug("user id available to create");
			}else {
				throw e;
			}
		}
		CommonUtil.validateNonMandatoryInput(rec.getName(), TypeConstants.NAME_MAX_LENGTH, PortalException.NAME_INVALID);
		if(CommonUtil.isSet(rec.getMobile_no()) && !CommonUtil.validateMobile(rec.getMobile_no())) {
				throw new PortalException(PortalException.MOBILENUMBER_INVALID);
		}
		if(CommonUtil.isSet(rec.getEmail()) && !(CommonUtil.validateEmail(rec.getEmail(), TypeConstants.EMAIL_LENGTH))){
			throw new PortalException(PortalException.EMAIL_INVALID);
		}
		if(!CommonUtil.isSet(rec.getEmail()) && !CommonUtil.isSet(rec.getMobile_no())) {
			throw new PortalException(PortalException.MOBILE_NO_OR_EMAIL_MANDATORY);
		}
		rec.setSys_role(RMPUtil.fetchSysRoleFromUdfRole(portalSession, rec.getRole()));
		if(!CommonUtil.isSet(rec.getSys_role())) {
			throw new PortalException(PortalException.INVALID_ROLE);
		}
		if(CommonUtil.isSet(rec.getPassword())) {
			Boolean pass_validated = false;
			try{
				String password_policy_key = PropertyImpl.fetchProperty(portalSession, Constants.PASSWORD_POLICY); 
				ArrayList<Reference_Data_Table> rdt_data = ConfigUtil.getReferenceData(portalSession,
						Constants.PASSWORD_POLICY, password_policy_key); 
				String[] policyDetails = CommonUtil.getPasswordPolicyDetails(rdt_data);
				if(policyDetails!=null && policyDetails.length==2){
					if(CommonUtil.regexValidationCaseSensitive(rec.getPassword(), policyDetails[0])){
						log.debug("password valid");
						pass_validated =true;
					}else{
						log.debug("password invalid");
						throw new PortalException(PortalException.INVLID_PASSWORD);
					}
				}else{
					log.debug("No data setup");
				}
			}catch(PortalException e) {
				log.debug(LoggerUtil.getStackTrace(e));
				log.error("exception in fetching password policy from db");
			}catch(Exception e){
				log.error("exception in fetching password policy from db");
				log.debug(LoggerUtil.getStackTrace(e));
			}
			if(!pass_validated){
				if(CommonUtil.validatePassword(rec.getPassword())==false){
					throw new PortalException(PortalException.INVLID_PASSWORD);
				}
			}
			try{
				byte byt[] = rec.getPassword().getBytes();
	            MessageDigest mdigest;
				mdigest = MessageDigest.getInstance("SHA-1");
				for (int i = 0; i < 3; i++) {
		             byt = mdigest.digest(byt);
				}
		        String str = CommonUtil.bytesToHexString(byt);
				rec.setPassword(str);
			}catch(Exception e ) {
				log.error(LoggerUtil.getStackTrace(e));
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
		}
	}


	public static void addUser(PortalSession portalSession, AddUserVO rec,
			CommonRequestDTO request,AATMAUtil aatmaUtil) throws PortalException {

		CreateSingleUserForMerchDTO csufm= new CreateSingleUserForMerchDTO();
		csufm.setInstn_id(request.getInstn_id());
		csufm.setUser_id(request.getUser_id());
		csufm.setMerchantId_TBC(rec.getMerchant_id());
		csufm.setUser_id_TBC(rec.getId());
		csufm.setName_TBC(rec.getName());
		csufm.setMobileNo_TBC(rec.getMobile_no());
		csufm.setEmail_TBC(rec.getEmail());
		csufm.setRole_TBC(rec.getSys_role());
		csufm.setUdf_role_TBC(rec.getRole());
		csufm.setPassword_TBC(rec.getPassword());
		log.debug("creating user for data "+csufm.toString());
		try{
			aatmaUtil.createUserForMerch(portalSession, csufm);
			if(csufm.getRespCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
				return;
			}else if(csufm.getRespCode().equals(AATMAConstants.DUPLICATE_USER)){
				throw new PortalException(PortalException.DUPLICATE_USER_ID);
			}else {
				throw new PortalException(PortalException.SYSTEM_ERROR); 
			}
		}catch(PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw e;
		}
	} 
	
	public static String fetchAddUserCStructMessage(PortalSession portalSession, AddUserVO rec, CommonRequestDTO request,
			AATMAUtil aatmaUtil) throws PortalException {

		CreateSingleUserForMerchDTO csufm = new CreateSingleUserForMerchDTO();
		csufm.setInstn_id(request.getInstn_id());
		csufm.setUser_id(request.getUser_id());
		csufm.setMerchantId_TBC(rec.getMerchant_id());
		csufm.setUser_id_TBC(rec.getId());
		csufm.setName_TBC(rec.getName());
		csufm.setMobileNo_TBC(rec.getMobile_no());
		csufm.setEmail_TBC(rec.getEmail());
		csufm.setRole_TBC(rec.getSys_role());
		csufm.setUdf_role_TBC(rec.getRole());
		csufm.setPassword_TBC(rec.getPassword());
		log.debug("creating user for data " + csufm.toString());
		try {
			String addUserCMessage = aatmaUtil.getCreateUserCMessage(portalSession, csufm);
			return addUserCMessage;
		} catch (PortalException e) {
			//TODO framework level changes are required to print stacktrace. Once the changes are done this catch block can be removed
			log.error(LoggerUtil.getStackTrace(e));
			throw e;
		}
	}
}
