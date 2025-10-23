package com.fonepaisa.portal.common;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import com.fonepaisa.portal.db.core.UIT;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.inquiry.UserInboxData;
import com.fonepaisa.portal.exception.PortalException;


public class UserInboxUtil {
	
	public static Logger log = Logger.getLogger(UserInboxUtil.class);	
	@SuppressWarnings("unchecked")
	public static ArrayList<UIT> getReportData(PortalSession portalSession, String user_id,
			String instn_id,Character user_type,String last_index,Integer max_records,String seq_no,String from_date,String to_date)
					throws PortalException {
		//TODO should implement conditional fetch (uit.report_data as rpt with uit.req_type  

		String hbmQuery= "from UIT as uit left outer join fetch "
				+ " uit.report_data as rpt"
				+ " where 1=1 ";
			if(CommonUtil.isSet(user_id)) {
				hbmQuery += " and user_id = :user_id ";
			}
			if(user_type!=null) {
				hbmQuery += " and user_type = :user_type";
			}
			if(CommonUtil.isSet(instn_id)) {
				hbmQuery += " and instn_id = :instn_id ";
			}
			if(CommonUtil.isSet(last_index)) {
				hbmQuery += " and uit.seq_no < :last_seq_no ";
			}
			if(CommonUtil.isSet(seq_no)) {
				hbmQuery += " and uit.seq_no = :seq_no ";
			}
			if(CommonUtil.isSet(seq_no)) {
				hbmQuery += " and uit.seq_no = :seq_no ";
			}
			if(CommonUtil.isSet(from_date)) {
				hbmQuery+=" and msg_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ";
			}
			if(CommonUtil.isSet(to_date)) {
				hbmQuery+=" and msg_date <= TO_DATE(:to_date,'YYYY-MM-DD HH24:MI:SS') ";
			}
			hbmQuery += " order by msg_date desc";
			Query query = portalSession.getCoreSession().createQuery(hbmQuery);
			if(CommonUtil.isSet(user_id)) {
				query.setParameter("user_id",user_id);
			}
			if(user_type!=null) {
				query.setParameter("user_type",user_type);
			}
			if(CommonUtil.isSet(instn_id)) {
				query.setParameter("instn_id",instn_id);
			}
			if(CommonUtil.isSet(last_index)) {
				query.setParameter("last_seq_no",last_index);
			}
			if(CommonUtil.isSet(seq_no)) {
				query.setParameter("seq_no",seq_no);
			}
			if(CommonUtil.isSet(from_date)) {
				query.setParameter("from_date",from_date);
			}
			if(CommonUtil.isSet(to_date)) {
				query.setParameter("to_date",to_date);
			}
			if(max_records!=null) {
				query.setMaxResults(max_records);
			}
			ArrayList<UIT> resultList = (ArrayList<UIT>) query.list();
			if(resultList == null || resultList.isEmpty()){
				throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			}
			return resultList;
	}

	public static ArrayList<UserInboxData> getMappedData(ArrayList<UIT> resList,PortalSession portalSession){
		Iterator<UIT> itr = resList.iterator();
		ArrayList<UserInboxData> mappedData = new ArrayList<UserInboxData>();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT); 
		while(itr.hasNext()){
			UIT uit  = itr.next();
			UserInboxData userInboxData = new UserInboxData();
			if(CommonUtil.isSet(uit.getSeq_no())){
				userInboxData.setSeq_no(uit.getSeq_no());
			}
			if(uit.getUser_type()!=null){
				userInboxData.setUser_type(uit.getUser_type());
			}
			if(CommonUtil.isSet(uit.getUser_id())){
				userInboxData.setUser_id(uit.getUser_id());
			}
			if(uit.getReq_type()!=null){
				userInboxData.setReq_type(uit.getReq_type());
			}
			if(CommonUtil.isSet(uit.getReq_ref())){
				userInboxData.setReq_ref(uit.getReq_ref());
			}
			if(uit.getMsg_date()!=null){
				userInboxData.setMsg_date(sdf.format(uit.getMsg_date()));
			}
			if(uit.getStatus_flg()!=null){
				userInboxData.setStatus_flg(uit.getStatus_flg());
			}
			if(uit.getSubject()!=null){
				userInboxData.setSubject(uit.getSubject());
			}
			if(CommonUtil.isSet(uit.getInstn_id())){
				userInboxData.setInstn_id(uit.getInstn_id());
			}
			if(uit.getCreated_at()!=null){
				userInboxData.setCreated_at(sdf.format(uit.getCreated_at()));
			}
			if(CommonUtil.isSet(uit.getCreated_by())){
				userInboxData.setCreated_by(uit.getCreated_by());
			}
			if(uit.getLast_edited_at()!=null){
				userInboxData.setLast_edited_at(sdf.format(uit.getLast_edited_at()));
			}
			if(CommonUtil.isSet(uit.getLast_edited_by())){
				userInboxData.setLast_edited_by(uit.getLast_edited_by());
			}
			if(uit.getMod_count()!=null){
				userInboxData.setMod_count(uit.getMod_count());
			}
			if(uit.getReq_type() !=null && uit.getReq_type().equals(UserInboxConstants.REPORT_REQ_TYPE)) {
				if(uit.getReport_data()!=null) {
					if(CommonUtil.isSet(uit.getReport_data().getType())){
						userInboxData.setType(uit.getReport_data().getType());
					}
					if(uit.getReport_data().getStart_time()!=null){
						userInboxData.setStart_time(sdf.format(uit.getReport_data().getStart_time()));
					}
					if(uit.getReport_data().getCreation_time()!=null){
						userInboxData.setCreation_time(sdf.format(uit.getReport_data().getCreation_time()));
					}
					if(uit.getReport_data().getExpiry_time()!=null){
						userInboxData.setExpiry_time(sdf.format(uit.getReport_data().getExpiry_time()));
					}
					if(uit.getReport_data().getStatus_flg()!=null){
						userInboxData.setReq_status_flg(uit.getReport_data().getStatus_flg());
					}
					if(uit.getReport_data().getDownload_flg()!=null){
						userInboxData.setDownload_flg(uit.getReport_data().getDownload_flg());
					}
					if(CommonUtil.isSet(uit.getReport_data().getFile_path())){
						userInboxData.setFile_path(uit.getReport_data().getFile_path());
					}
					if(CommonUtil.isSet(uit.getReport_data().getInquiry_params())){
						userInboxData.setInquiry_params(uit.getReport_data().getInquiry_params());
					}
					if(CommonUtil.isSet(uit.getReport_data().getFile_type())){
						userInboxData.setFile_type(uit.getReport_data().getFile_type());
					}
					if(CommonUtil.isSet(uit.getReport_data().getResp_code())){
						userInboxData.setResp_code(uit.getReport_data().getResp_code());
					}
					if(CommonUtil.isSet(uit.getReport_data().getResp_msg())){
						userInboxData.setResp_msg(uit.getReport_data().getResp_msg());
					}
				}
			}
			mappedData.add(userInboxData);
		}
		return mappedData;
	}

	public static Boolean createInboxReq(PortalSession portalSession,CommonRequestDTO req,String subject,String refNum
			,Character userType,String userId,Character reqType,String seqNo) {
		try{
			UIT uitData = new UIT();
			if(CommonUtil.isSet(seqNo)) {
				uitData.setSeq_no(seqNo);
			}else {
				uitData.setSeq_no(DBUtil.getSequenceNum(portalSession,FrameWorkConstants.CORE_SESSION_FACTORY, 
					UserInboxConstants.UIT_SEQUENCE).toString());
			}
			uitData.setUser_type(userType);
			uitData.setUser_id(userId);
			uitData.setReq_ref(refNum);
			uitData.setMsg_date(new Date(DBUtil.getDBDate(portalSession).getTime()));
			uitData.setInstn_id(req.getInstn_id());
			uitData.setCreated_by(CommonUtil.getCurrentUser(req));
			uitData.setCreated_at(new Date(System.currentTimeMillis()));
			uitData.setLast_edited_by(CommonUtil.getCurrentUser(req));
			uitData.setLast_edited_at(new Date(System.currentTimeMillis()));
			uitData.setReq_type(reqType);
			uitData.setSubject(subject);
			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, uitData, Constants.INSERT);
			return true;
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			return false;
		}
	}
	public static Boolean createInboxReq(PortalSession portalSession,CommonRequestDTO req,String refNum
			,Character userType,String userId,Character reqType,String seqNo) {
		try{
			UIT uitData = new UIT();
			if(CommonUtil.isSet(seqNo)) {
				uitData.setSeq_no(seqNo);
			}else {
				uitData.setSeq_no(DBUtil.getSequenceNum(portalSession,FrameWorkConstants.CORE_SESSION_FACTORY, 
					UserInboxConstants.UIT_SEQUENCE).toString());
			}
			uitData.setUser_type(userType);
			uitData.setUser_id(userId);
			uitData.setReq_ref(refNum);
			uitData.setMsg_date(new Date(DBUtil.getDBDate(portalSession).getTime()));
			uitData.setInstn_id(req.getInstn_id());
			uitData.setCreated_by(CommonUtil.getCurrentUser(req));
			uitData.setCreated_at(new Date(System.currentTimeMillis()));
			uitData.setLast_edited_by(CommonUtil.getCurrentUser(req));
			uitData.setLast_edited_at(new Date(System.currentTimeMillis()));
			uitData.setReq_type(reqType);
			uitData.setSubject((String)portalSession.getAttributes().get(PortalSession.SUBJECT));
			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, uitData, Constants.INSERT);
			return true;
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			return false;
		}
	}
}