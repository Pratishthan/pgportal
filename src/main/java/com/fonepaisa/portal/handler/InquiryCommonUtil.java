package com.fonepaisa.portal.handler;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Clob;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Set;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.FileUtils;
import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.XML;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.ConfigUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FileHandlerUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.UserInboxConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PdtUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.ReportConstants;
import com.fonepaisa.portal.common.ReportHanderUtil;
import com.fonepaisa.portal.db.core.PDT;
import com.fonepaisa.portal.db.core.RPT;
import com.fonepaisa.portal.db.core.Reference_Data_Table;
import com.fonepaisa.portal.db.core.UIT;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;
import com.ibm.icu.util.Calendar;

public class InquiryCommonUtil {

	public static Logger log = Logger.getLogger(InquiryCommonUtil.class);	
	
	public static void processInquire(PortalSession portalSession, InquiryRequestInterface inquiryRequestInterface, 
			Object ioMsg,String msgName,String action,String format, HttpServletResponse response) {
		log.info(LoggerUtil.getEventMessage(LoggerUtil.PROCESS, "", portalSession));
		try {
			inquiryRequestInterface.inquire(portalSession,(InquiryRequestDTO)ioMsg);
		} catch (PortalException e) {
			portalSession.setData(ioMsg);
			log.info(LoggerUtil.getErrorMessage(e, portalSession));
			inquiryRequestInterface.setResponseMsg(portalSession,(InquiryRequestDTO)ioMsg,e);
			respondAfterProcess(portalSession, msgName, action, format, ((InquiryRequestDTO)ioMsg), inquiryRequestInterface,response);
			return;
		}
		catch (Exception e){
			portalSession.setData(ioMsg);
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			respondAfterProcess(portalSession, msgName, action, format, ((InquiryRequestDTO)ioMsg), inquiryRequestInterface,response);
			return;
		}
		if(!CommonUtil.isSet(((InquiryRequestDTO)ioMsg).getResp_code())   ){
			((InquiryRequestDTO)ioMsg).setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
		}
		if(!CommonUtil.isSet(((InquiryRequestDTO)ioMsg).getResp_msg())){
			((InquiryRequestDTO)ioMsg).setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}
		if (log.isDebugEnabled()){
			portalSession.setData(ioMsg);	
			log.debug(LoggerUtil.getEventMessage(LoggerUtil.COMPLETED, "", portalSession));
		}	
		respondAfterProcess(portalSession, msgName, action, format, ((InquiryRequestDTO)ioMsg), inquiryRequestInterface,response);
	}
	
	
	
	public static void respondAfterProcess(PortalSession portalSession, String msgName,String action,String format,
			InquiryRequestDTO ioMsg,InquiryRequestInterface inquiryRequestInterface,
			HttpServletResponse response){
		if(CommonUtil.isSet(ioMsg.getDownload_flg()) && ioMsg.getDownload_flg().equals(Constants.YES)) {
			return;
		}else {
			respond(portalSession, msgName, action, format, ioMsg, inquiryRequestInterface, response);
		}
		
	}
	public static void respond(PortalSession portalSession, String msgName,String action,String format,
			InquiryRequestDTO ioMsg,InquiryRequestInterface inquiryRequestInterface,
			HttpServletResponse response){
		String responseString= prepareResponse(portalSession, msgName, action, format, ((InquiryRequestDTO)ioMsg), inquiryRequestInterface,response);
		log.info("FORMAT--->" + format);
		try {
			response.setStatus(HttpServletResponse.SC_OK);
			response.getWriter().write(responseString);
			response.getWriter().flush();
			response.getWriter().close();
		} catch (IOException e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
	}
	public static void respond(PortalSession portalSession, String msgName,String action,
			InquiryRequestDTO ioMsg,
			HttpServletResponse response){

		try {
			ObjectMapper mapper = new ObjectMapper();
			response.setStatus(HttpServletResponse.SC_OK);
			response.getWriter().write(mapper.writeValueAsString(ioMsg));
			response.getWriter().flush();
			response.getWriter().close();
		} catch (IOException e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
	}
	
	@SuppressWarnings({ "null", "unchecked" })
	public static String prepareResponse(PortalSession portalSession, String msgName,
			String action,String format,InquiryRequestDTO ioMsg,
			InquiryRequestInterface inquiryRequestInterface,HttpServletResponse response){
		if (format.equalsIgnoreCase("json")){
			ObjectMapper mapper = new ObjectMapper();
			try {
				return mapper.writeValueAsString(ioMsg);
			} catch (JsonProcessingException e) {
				log.error(LoggerUtil.getStackTrace(e));
			}	
		}
		else if (format.equalsIgnoreCase("csv")){
			try{
				ArrayList<?> resultSet= inquiryRequestInterface.fetchResultSet(portalSession,(InquiryRequestDTO)ioMsg);
				InquireMetaVO inqMeta = inquiryRequestInterface.getMetaInfo(portalSession);
				String csvFileName = null;
				String[] keysAndHeaders=new String[2];

				if (inqMeta != null || inqMeta.getRefType() != null ){
					try {
						org.json.simple.JSONObject jsonObj= CommonUtil.createJsonObjFromObj(ioMsg);
						String entityKey="";
						if (inqMeta.getBusinessEntity()!=null){
							entityKey=inqMeta.getBusinessEntity();
						}

						String entity=CommonUtil.getValueFromJSONObject(jsonObj,entityKey);
						ArrayList<Reference_Data_Table> refData = ConfigUtil.getReferenceData(portalSession,entity,inqMeta.getRefType());
						if(refData!=null && refData.size() > 0){
							Reference_Data_Table inqData=refData.get(0);
							if (inqData !=null){
								if (null != inqData.getReference_value()){
									Clob clob = inqData.getReference_value();
									String clob_json = clob.getSubString(1, (int) inqData.getReference_value().length());
									org.json.simple.JSONObject json = (org.json.simple.JSONObject) new JSONParser().parse(clob_json);
									String pattern=(String) json.get("file_pattern");
									if (CommonUtil.isSet(pattern)){
										csvFileName=FileHandlerUtil.getFileName(pattern, CommonUtil.createJsonObjFromObj(ioMsg))+".csv";
									}
									else {
										csvFileName = CommonUtil.generateId(14)+".csv";
									}
									String keys=(String) json.get("keys");
									String headers=(String) json.get("headers");
									if (CommonUtil.isSet(keys)&&CommonUtil.isSet(headers)){
										keysAndHeaders[0]=keys;
										keysAndHeaders[1]=headers;
									}
									else {
										keysAndHeaders= inquiryRequestInterface.fetchResultSetKeysAndHeaders(portalSession,(InquiryRequestDTO)ioMsg);
									}
								}
							}
						}
						else{
							keysAndHeaders= inquiryRequestInterface.fetchResultSetKeysAndHeaders(portalSession,(InquiryRequestDTO)ioMsg);
							csvFileName = CommonUtil.generateId(14)+".csv";
						}
					}catch (Exception e) {
						log.info(LoggerUtil.getStackTrace(e, portalSession));
						return null;
					}
				}
				else {
					keysAndHeaders= inquiryRequestInterface.fetchResultSetKeysAndHeaders(portalSession,(InquiryRequestDTO)ioMsg);
					csvFileName = CommonUtil.generateId(14)+".csv";
				}
				response.setContentType("text/csv");
				String headerKey = "Content-Disposition";
				String headerValue = String.format("attachment; filename=\"%s\"",
						csvFileName);
				response.setHeader(headerKey, headerValue); 
				if (resultSet != null && resultSet.isEmpty()==false) {
					ObjectMapper mapper = new ObjectMapper();
					String resultSetString= mapper.writeValueAsString(resultSet);
					JSONArray responseJson = CommonUtil.readJsonArrayString(resultSetString);
					return JSONtoStringWithSpecificNames(responseJson,keysAndHeaders);
				}else{
					return ioMsg.getResp_msg();
				}
			}catch(Exception e){
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				return "";
			}
		}
		else if (format.equalsIgnoreCase("pdf")){

		}
		else if (format.equalsIgnoreCase("xml")){
			ObjectMapper mapper = new ObjectMapper();
			try {
				String responseJsonString=mapper.writeValueAsString(ioMsg);
				org.json.JSONObject responseJson = new org.json.JSONObject(responseJsonString);
				return XML.toString(responseJson);
			} catch (JsonProcessingException e) {
				log.error(LoggerUtil.getStackTrace(e));
			}
			catch (JSONException e) {
				log.error(LoggerUtil.getStackTrace(e));
			}	
		}
		else if (format.equalsIgnoreCase("xls")){

		}
		JSONObject defaultResponse = new JSONObject(); 
		try {
			defaultResponse.put("error_code","7999");
			defaultResponse.put("error_desc","Unable to respond.");
		}catch (JSONException e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
		return defaultResponse.toString();
	}

	
	public static String JSONtoStringWithSpecificNames(JSONArray ja, String[] keysAndHeaders)  {
		if(ja!=null && ja.size()>0){
			StringBuffer resultSet = new StringBuffer();
			StringBuffer headerSet = new StringBuffer();
			JSONArray headerNames = fetchHeaderNames(ja, keysAndHeaders);
			resultSet = createResultSet(ja, keysAndHeaders,headerNames);
			headerSet = createHeaderSet(ja, keysAndHeaders, headerNames);
			String finalResult = headerSet.append(resultSet).toString();  
			return finalResult;
		}
		return null;
	}
	
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static JSONArray fetchHeaderNames(JSONArray ja, String[] keysAndHeaders)  {
		JSONObject json					 	= (JSONObject) ja.get(0);
		Set keySet 						 	= json.keySet();
		JSONArray headerNames 			 	= new JSONArray();
		JSONArray finalHeaderNames 			= new JSONArray();
		java.util.Iterator<String> keySetItr  = keySet.iterator();
		while(keySetItr.hasNext()){
			String header = keySetItr.next();
			if(header.startsWith("_")){
				continue;
			}else if(header.equals(Constants.RESP_CODE) || header.equals(Constants.RESP_MSG)){
				finalHeaderNames.add(header);
			}else{
				headerNames.add(header);
			}
		}
		for(int i=0;i<finalHeaderNames.size();i++){
			headerNames.add(finalHeaderNames.get(i));
		}
		return headerNames;
	}
	@SuppressWarnings({ "unchecked" })
	public static StringBuffer createResultSet(JSONArray ja, String[] keysAndHeaders,JSONArray headerNames)  {
		StringBuffer resultSet = new StringBuffer();
		try{
			if(keysAndHeaders!=null && keysAndHeaders.length>=1 && CommonUtil.isSet(keysAndHeaders[0])){
				String[] keySetStrArr   =  keysAndHeaders[0].split(Pattern.quote(","));
				JSONArray keySetJsonArr = new JSONArray();
				for(int i=0;i< keySetStrArr.length;i++) {
					keySetJsonArr.add(keySetStrArr[i]);
				}
				resultSet = CommonUtil.createCSVRecordsData(keySetJsonArr, ja);
			}else{
				resultSet = CommonUtil.createCSVRecordsData(headerNames, ja);
			}
		}catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e));
			resultSet = CommonUtil.createCSVRecordsData(headerNames, ja);
		}
		return resultSet;
	}
	@SuppressWarnings({ "unchecked" })
	public static StringBuffer createHeaderSet(JSONArray ja, String[] keysAndHeaders,JSONArray headerNames)  {
		StringBuffer headerSet = new StringBuffer();
		try{
			
			if(keysAndHeaders!=null && keysAndHeaders.length>=2 && CommonUtil.isSet(keysAndHeaders[1])){
				String[] headerSetStrArr   =  keysAndHeaders[1].split(Pattern.quote(","));
				JSONArray headerSetJsonArr = new JSONArray();
				for(int i=0;i< headerSetStrArr.length;i++) {
					headerSetJsonArr.add(headerSetStrArr[i]);
				}
				headerSet = CommonUtil.createCSVHeaderData(headerSetJsonArr);
			}else{
				headerSet =  CommonUtil.createCSVHeaderData(headerNames);
			}
		}catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e));
			headerSet = CommonUtil.createCSVHeaderData(headerNames);
		}
		return headerSet;
	}
	public static void processAndCreateRecords(PortalSession portalSession, InquiryRequestInterface inquiryRequestInterface, 
			Object ioMsg,String msgName,String action,Boolean status, String format, HttpServletResponse response) {
		InquiryRequestDTO req= (InquiryRequestDTO) ioMsg;
		if(status) {
			log.debug(" fetching rpt data");
			RPT rptData = ReportHanderUtil.getReportData(portalSession,req.getDownload_ref());
			if(req.getResp_code().equals(PortalException.getCode(PortalException.SUCCESSFUL))) {
				log.debug(" found success message so fetch record set");
				ArrayList<?> resultSet = inquiryRequestInterface.fetchResultSet(portalSession,(InquiryRequestDTO)ioMsg);
				if(resultSet.size()>0) {
					log.debug("records exist so preparing file");
					String[] keysAndHeaders = fetchKeysAndHeaders(portalSession, req, msgName);
					if(prepareFile(portalSession, inquiryRequestInterface, req,  rptData.getFile_path(), msgName,keysAndHeaders,resultSet,true)) {
						log.debug("prepared file success with first data now check if more data exists if it exists query again and again until the last enquiry is done");
						if(req.getMore_exists().equals(Constants.YES)) {
							loopInInquiryAndAddToFile(portalSession, inquiryRequestInterface, ioMsg, msgName, action,
									format, response, keysAndHeaders,  rptData.getFile_path());
						}else {
							log.debug("no more data exists so inserting into table");
						}
						rptData.setStatus_flg(ReportConstants.SUCCESS_STATUS);	
					}else {
						log.error("Failed to generate file");
						req.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
						req.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
						rptData.setStatus_flg(ReportConstants.FAILED_STATUS);
					}
				}else {
					log.error(" No records to download");
					req.setResp_code(PortalException.getCode(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA));
					req.setResp_msg(PortalException.getDescription(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA));
					rptData.setStatus_flg(ReportConstants.FAILED_STATUS);
				}
			}else {
				log.error(" Failure in inquiry");
				req.setResp_code(req.getResp_code());
				req.setResp_msg(req.getResp_msg());
				rptData.setStatus_flg(ReportConstants.FAILED_STATUS);	
			}
			rptData.setCreation_time(new Date(DBUtil.getDBDate(portalSession).getTime()));
			int exp_no_of_days = 5;
			try {
				String exp_time_str = PropertyImpl.fetchProperty(portalSession, ReportConstants.EXPIRY_TIME);
				if(CommonUtil.isSet(exp_time_str)) {
					exp_no_of_days = Integer.valueOf(exp_time_str);
				}
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
			}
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
		}
		log.debug("insering inbox record");
	}
	
	public static void loopInInquiryAndAddToFile(PortalSession portalSession, InquiryRequestInterface inquiryRequestInterface, 
			Object ioMsg,String msgName,String action,String format, HttpServletResponse response,String[] keysAndHeaders
			,String filePath) {
		while(true) {
			
			InquiryRequestDTO req = (InquiryRequestDTO) ioMsg;
			inquiryRequestInterface.clearResultSet(portalSession,req);
			processInquire(portalSession, inquiryRequestInterface, ioMsg, msgName, action, format, response);
			if(req.getResp_code().equals(PortalException.getCode(PortalException.SUCCESSFUL))) {
				log.debug(" found success message so fetch record set");
				ArrayList<?> resultSet = inquiryRequestInterface.fetchResultSet(portalSession,req);
				if(resultSet.size()>0) {
					log.debug("records exist so preparing file");
					if(prepareFile(portalSession, inquiryRequestInterface, req,  filePath, msgName,keysAndHeaders,resultSet,false)) {
						log.debug("prepared file success with first data now check if more data exists if it exists query again and again until the last enquiry is done");
						if(req.getMore_exists().equals(Constants.YES)) {
							continue;
						}
						log.debug("No more data exists");
					}else {
						log.error("Failed to append file");
					}
				}else {
					log.error(" No records to append");
				}
			}else {
				log.error(" Failure in inquiry");
			}
			break;
		}
	}
	public static boolean prepareFile(PortalSession portalSession, InquiryRequestInterface inquiryRequestInterface, 
			InquiryRequestDTO ioMsg,String filePath,String msgName,String[] keysAndHeaders,ArrayList<?> resultSet,Boolean startFile) {
		inquiryRequestInterface.massageResultSetForDownload(portalSession,(InquiryRequestDTO)ioMsg);
		JSONArray responseJson = CommonUtil.createJsonArrFromObj(resultSet);
		String data = "";
		if(startFile) {
			log.debug("start file so adding with headers");
			data =  JSONtoStringWithSpecificNames(responseJson, keysAndHeaders);
		}else {
			JSONArray headerNames = fetchHeaderNames(responseJson, keysAndHeaders);
			String dataToAppend  = createResultSet(responseJson, keysAndHeaders, headerNames).toString();
			data = dataToAppend;
			log.debug("formed data set "+data);
		}
		if (ioMsg.getDownload_format().equalsIgnoreCase("csv")){
			try{    
				
					File file =  new File(filePath);
					FileUtils.writeStringToFile(file, data, true);
				return true;
		    }catch(Exception e){
		    	log.error(LoggerUtil.getStackTrace(e));
		    } 
		}
		
		return false;
	}
	public static String[] fetchKeysAndHeaders(PortalSession portalSession,InquiryRequestDTO ioMsg,String msgName) {
		String[] keysAndHeaders = new String[2];
		log.info("preparing file");
		try{
			PDT pdtData = PdtUtil.getInquireMetadataByMerch(portalSession, ioMsg.getInstn_id(), msgName,ioMsg.getDownload_ref_str());
			if(pdtData!=null) {
				log.debug("PDT data found");
				JSONObject jsonData = CommonUtil.createJsonObjFromObj(pdtData.getMeta_data());
				if(jsonData.containsKey(ReportConstants.DOWNLOAD)) {
					JSONObject downloadData = (JSONObject) jsonData.get(ReportConstants.DOWNLOAD);
					String keys=(String) downloadData.get(ReportConstants.KEYS);
					String headers=(String) downloadData.get(ReportConstants.HEADERS);
					log.debug("keys "+keys+" and headers "+headers);
					if (CommonUtil.isSet(keys) && CommonUtil.isSet(headers)){
						keysAndHeaders[0]=keys;
						keysAndHeaders[1]=headers;
					}else if(CommonUtil.isSet(keys)){
						keysAndHeaders[0]=keys;
						keysAndHeaders[1]="";
					}else if(CommonUtil.isSet(headers)){
						keysAndHeaders[0]="";
						keysAndHeaders[1]=headers;
					}
				}
			}
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
		return keysAndHeaders;
	}
}