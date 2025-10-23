package com.fonepaisa.portal.common;

import java.io.FileWriter;
import java.io.IOException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.portal.db.core.PDT;
import com.fonepaisa.portal.db.core.RPT;
import com.fonepaisa.portal.dto.InquireResultRecDTO;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.interfaces.ReportInterface;
import com.ibm.icu.util.Calendar;

public class ReportHanderUtil {
	public static Logger log = Logger.getLogger(ReportHanderUtil.class);	

	public static String getFilePath(PortalSession portalSession, String instn_id, String event_id,Object obj, 
			String format, String ref_str) {
		log.debug(" fetching params ");
		String path = "/reports/system/";
		if(portalSession!=null) {
			try {
				path = PropertyImpl.fetchProperty(portalSession,ReportConstants.REPORT_PATH);
				log.debug("found custom path "+path);
			} catch (Exception e) {
				log.debug("no custom path");
			}
			try{
				if(CommonUtil.isSet(event_id)) {
					log.debug("fetching File name");
					PDT pdtData = PdtUtil.getInquireMetadataByMerch(portalSession, instn_id, event_id,ref_str);
					JSONObject jsonData = CommonUtil.createJsonObjFromObj(pdtData.getMeta_data());
					if(jsonData.containsKey(ReportConstants.DOWNLOAD)) {
						JSONObject downloadData = (JSONObject) jsonData.get(ReportConstants.DOWNLOAD);
						if(downloadData.containsKey(ReportConstants.FILE_NAME_PATTERN)) {
							String pattern = (String) downloadData.get(ReportConstants.FILE_NAME_PATTERN);
							log.debug("found pattern "+pattern);
							if (CommonUtil.isSet(pattern)){
								return path+FileHandlerUtil.getFileName(pattern, CommonUtil.createJsonObjFromObj(obj))+"."+format;
							}
						}
					}
				}
			}catch(Exception e ) {
				log.error(LoggerUtil.getStackTrace(e));
			}
		}
		log.debug("no custom file name so generating random and appending to path");
		return path+CommonUtil.generateId(20)+"."+format;
	}

	public static Boolean createIbxAndRepData(PortalSession portalSession, 
			InquiryRequestDTO ioMsg, String msgName, InquiryRequestInterface inquiryRequestInterface) {
		try{
			log.debug(" create report data");
			RPT rptData = new RPT();
			rptData.setSeq_no(ioMsg.getDownload_ref());
			rptData.setType(msgName);
			rptData.setStart_time(new Date(DBUtil.getDBDate(portalSession).getTime()));
			rptData.setStatus_flg(ReportConstants.START_STATUS);
			rptData.setFile_path(getFilePath(portalSession, ioMsg.getInstn_id(), msgName, ioMsg,
					ioMsg.getDownload_format(),ioMsg.getDownload_ref_str()));
			try{    
				FileWriter fw=new FileWriter(rptData.getFile_path());    
				fw.write("");
				fw.close();
			}catch(Exception e){
				log.error(LoggerUtil.getStackTrace(e));
				return false;
			}    
			rptData.setInquiry_params(CommonUtil.createJsonStrFromObj(ioMsg));
			rptData.setFile_type(ioMsg.getDownload_format());
			rptData.setResp_code(PortalException.getCode(PortalException.PROCESSING));
			rptData.setResp_msg(PortalException.getDescription(PortalException.PROCESSING));
			rptData.setCreated_by(CommonUtil.getCurrentUser(ioMsg));
			rptData.setCreated_at(new Date(System.currentTimeMillis()));
			rptData.setLast_edited_by(CommonUtil.getCurrentUser(ioMsg));
			rptData.setLast_edited_at(new Date(System.currentTimeMillis()));
			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, rptData, Constants.INSERT);
			return UserInboxUtil.createInboxReq(portalSession, ioMsg, ioMsg.getDownload_subject(), 
					ioMsg.getDownload_ref(), UserInboxConstants.INDIVIDUAL_USER_TYPE, ioMsg.getUser_id(), 
					UserInboxConstants.REPORT_REQ_TYPE, ioMsg.getInbox_ref());
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			return false;
		}
	}
	public static RPT getReportData(PortalSession portalSession, String seq_no) {
		Query query = portalSession.getCoreSession().createQuery("from RPT where seq_no =:seq_no");
		query.setParameter("seq_no", seq_no);
		return (RPT) query.uniqueResult();
	}
	public static String getFilePath(PortalSession portalSession,Object obj,String format) {
		log.debug(" fetching params ");
		String path = "/reports/system/";
		if(portalSession!=null) {
			try {
				path = PropertyImpl.fetchProperty(portalSession,ReportConstants.REPORT_PATH);
				log.debug("found custom path "+path);
			} catch (Exception e) {
				log.debug("no custom path");
			}
			try{
				JSONObject metaData = portalSession.getMetaData();
				if(metaData.containsKey(ReportConstants.DOWNLOAD)) {
					JSONObject downloadData = (JSONObject) metaData.get(ReportConstants.DOWNLOAD);
					if(downloadData.containsKey(ReportConstants.FILE_NAME_PATTERN)) {
						String pattern = (String) downloadData.get(ReportConstants.FILE_NAME_PATTERN);
						log.debug("found pattern "+pattern);
						if (CommonUtil.isSet(pattern)){
							return path+FileHandlerUtil.getFileName(pattern, CommonUtil.createJsonObjFromObj(obj))+"."+format;
						}
					}
				}

			}catch(Exception e ) {
				log.error(LoggerUtil.getStackTrace(e));
			}
		}
		log.debug("no custom file name so generating random and appending to path");
		return path+CommonUtil.generateId(20)+"."+format;
	}
	public static void setReportProperties(PortalSession portalSession,Object obj,String format) throws IOException, PortalException {
		String filePath=getFilePath(portalSession,obj,format);
		FileManager fileManager=new FileManager(filePath);
		portalSession.getAttributes().put(PortalSession.DOWNLOAD_FILE_PATH, filePath);
		portalSession.getAttributes().put(PortalSession.FILE_MANAGER, fileManager);
		JSONObject metaData = portalSession.getMetaData();
		if(metaData == null){
			throw new PortalException(PortalException.SYSTEM_ERROR);	
		}
		String subject=(String) metaData.get(ReportConstants.SUBJECT);
		if(metaData.containsKey(ReportConstants.DOWNLOAD)) {
			JSONObject downloadData = (JSONObject) metaData.get(ReportConstants.DOWNLOAD);
			String keys=(String) downloadData.get(ReportConstants.KEYS);
			String headers=(String) downloadData.get(ReportConstants.HEADERS);
			if (keys == null || headers == null){
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
			String[] keySetStrArr   =  keys.split(Pattern.quote(","));
			JSONArray keySetJsonArr = new JSONArray();
			for(int i=0;i< keySetStrArr.length;i++) {
				keySetJsonArr.add(keySetStrArr[i]);
			}
			portalSession.getAttributes().put(PortalSession.RPT_KEYS, keySetJsonArr);
			portalSession.getAttributes().put(PortalSession.RPT_HEADER, headers);
			String expNoOfDays=(String) downloadData.get(ReportConstants.EXPIRY);
			portalSession.getAttributes().put(PortalSession.RPT_EXPIRY,expNoOfDays);
		}
		portalSession.getAttributes().put(PortalSession.SUBJECT,subject);
		return;
	}

	public static String prepareStringForRecord(PortalSession portalSession,
			InquireResultRecDTO rec) throws PortalException {
		JSONArray reportKeys = (JSONArray) portalSession.getAttributes().get(PortalSession.RPT_KEYS);
		try {
			return CommonUtil.createCSVRecordData(reportKeys, CommonUtil.createJsonObjFromObj(rec));
		}
		catch (Exception e) {
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}

	public static void writeHeader(PortalSession portalSession) throws PortalException {
		try {
			FileManager fileManager=(FileManager) portalSession.getAttributes().get(PortalSession.FILE_MANAGER);
			if(fileManager!=null){
				String headers=(String) portalSession.getAttributes().get(PortalSession.RPT_HEADER);
				if(headers != null){
					String firstLine=headers+"\n";
					fileManager.push(firstLine);
				}
			}
		}
		catch(Exception e){
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}

	public static Boolean createIbxAndRepData(PortalSession portalSession,
			InquiryRequestDTO ioMsg, String msgName,
			ReportInterface reportInterface) {
		try{
			log.debug(" create report data");
			RPT rptData = new RPT();
			rptData.setSeq_no(ioMsg.getDownload_ref());
			rptData.setType(msgName);
			rptData.setStart_time(new Date(DBUtil.getDBDate(portalSession).getTime()));
			rptData.setStatus_flg(ReportConstants.START_STATUS);
			rptData.setFile_path((String)portalSession.getAttributes().get(PortalSession.DOWNLOAD_FILE_PATH));
			rptData.setInquiry_params(CommonUtil.createJsonStrFromObj(ioMsg));
			rptData.setFile_type(ioMsg.getDownload_format());
			rptData.setResp_code(PortalException.getCode(PortalException.PROCESSING));
			rptData.setResp_msg(PortalException.getDescription(PortalException.PROCESSING));
			rptData.setCreated_by(CommonUtil.getCurrentUser(ioMsg));
			rptData.setCreated_at(new Date(System.currentTimeMillis()));
			rptData.setLast_edited_by(CommonUtil.getCurrentUser(ioMsg));
			rptData.setLast_edited_at(new Date(System.currentTimeMillis()));
			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, rptData, Constants.INSERT);
			return UserInboxUtil.createInboxReq(portalSession, ioMsg,ioMsg.getDownload_ref(), UserInboxConstants.INDIVIDUAL_USER_TYPE, ioMsg.getUser_id(), UserInboxConstants.REPORT_REQ_TYPE, ioMsg.getInbox_ref());
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			return false;
		}
	}
	public static Boolean updateIbxAndRepData(PortalSession portalSession,
			InquiryRequestDTO req, String msgName,Character status,String respCode,String respMsg,
			ReportInterface reportInterface) {
		RPT rptData = ReportHanderUtil.getReportData(portalSession,req.getDownload_ref());
		rptData.setCreation_time(new Date(DBUtil.getDBDate(portalSession).getTime()));

		int exp_no_of_days = 5;
		String expNoOfDays=(String) portalSession.getAttributes().get(PortalSession.RPT_EXPIRY);
		if(CommonUtil.isSet(expNoOfDays)){
			exp_no_of_days=Integer.valueOf(expNoOfDays);
		}
		else {
			try {
				String exp_time_str = PropertyImpl.fetchProperty(portalSession, ReportConstants.EXPIRY_TIME);
				if(CommonUtil.isSet(exp_time_str)) {
					exp_no_of_days = Integer.valueOf(exp_time_str);
				}
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
			}
		}
		rptData.setStatus_flg(status);
		rptData.setResp_code(respCode);
		rptData.setResp_msg(respMsg);
		java.util.Date curdate = DBUtil.getDBDate(portalSession);
		Calendar cal = Calendar.getInstance();
		cal.setTime(curdate);
		cal.add(Calendar.DATE, exp_no_of_days);
		rptData.setDownload_flg(ReportConstants.DOWNLOAD_NOT_DONE_FLG);
		rptData.setExpiry_time(new Date(CommonUtil.setDateEnd(cal.getTime()).getTime()));
		rptData.setCreation_time(new Date(DBUtil.getDBDate(portalSession).getTime()));
		rptData.setResp_code(req.getResp_code());
		rptData.setResp_msg(req.getResp_msg());
		rptData.setLast_edited_at(new Date(System.currentTimeMillis()));
		rptData.setLast_edited_by(CommonUtil.getCurrentUser(req));
		try {
			log.debug("updating rpt data");
			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, rptData, Constants.INSERT);
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
		return true;
	}

}
