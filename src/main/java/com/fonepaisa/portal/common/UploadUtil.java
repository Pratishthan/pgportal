package com.fonepaisa.portal.common;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;
import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fonepaisa.portal.db.merchleads.EventsDefinition;
import com.fonepaisa.portal.db.merchleads.EvtToTmplt;
import com.fonepaisa.portal.db.merchleads.ExcelArchiveTable;
import com.fonepaisa.portal.db.merchleads.TemplateMasterTable;
import com.fonepaisa.portal.dto.UploadDTO;
import com.fonepaisa.portal.dto.UploadRecordDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.plugins.PluginConstants;
import com.fonepaisa.portal.plugins.PluginModule;
import com.opencsv.CSVReader;

public class UploadUtil {


	private static Logger log = Logger.getLogger(UploadUtil.class);
	private static String getCSVFileUploadLocation() throws PortalException
	{
		PropertyUtil propertyUtil = new PropertyUtil();
		String propertyFile = propertyUtil.getProperyValue(Constants.CSV_UPLOAD_LOCATION);
		return propertyFile;
	}
	private static byte[]  getSpecificFileByte(String fileLoc) throws IOException {
		File file = new File(fileLoc);

		byte[] fileBytes = new byte[(int) file.length()];
		FileInputStream fileInputStream = new FileInputStream(file);
		fileInputStream.read(fileBytes);
		fileInputStream.close();

		return fileBytes;
	}
	public static List<EvtToTmplt> getTemplateId(PortalSession portalSession, String instnId, String eventId ) throws PortalException{

		Query query = portalSession.getLeadsSession().createQuery("from EvtToTmplt where MERCH_ID in ('ALL',:instn_id) and EVT_ID = :event_id");
		query.setParameter("instn_id", instnId);
		query.setParameter("event_id", eventId);
		@SuppressWarnings("unchecked")
		List<EvtToTmplt> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.NOT_SETUP);
		}
		if(resultList.size() == 1) {
			log.info("No custom template so considering ALL ");
			return resultList;	
		} else {
			List<EvtToTmplt> returnList = new ArrayList<EvtToTmplt>();
			Iterator<EvtToTmplt> itr = resultList.iterator();
			while (itr.hasNext()) {
				EvtToTmplt evtToTmplt = itr.next();
				if (evtToTmplt.getMerchId().equals(instnId)) {
					returnList.add(evtToTmplt);
					return returnList;
				}
			}
		}
		throw new PortalException(PortalException.NOT_SETUP);		
	}
	public static List<TemplateMasterTable> getTemplateMasterData(PortalSession portalSession,String tmpltId) throws PortalException {
		Query query = portalSession.getLeadsSession().createQuery("from TemplateMasterTable where TMPLT_ID = :tmpltId");
		query.setParameter("tmpltId", tmpltId);
		@SuppressWarnings("unchecked")
		List<TemplateMasterTable> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		return resultList;
	}
	public static List<EventsDefinition> getEventDefinition(PortalSession portalSession,String evtId) throws PortalException {
		Query query = portalSession.getLeadsSession().createQuery("from EventsDefinition where EVT_ID = :evtId");
		query.setParameter("evtId", evtId);
		@SuppressWarnings("unchecked")
		List<EventsDefinition> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		return resultList;
	}
	private final static  List<String> ListcsvFiles(String directory) {
		List<String> csvFiles = new ArrayList<String>();
		File dir = new File(directory);
		for (File file : dir.listFiles()) {
			if (file.getName().endsWith((".csv"))) {
				csvFiles.add(file.getName());
			}
		}
		return csvFiles;
	}

	public static void transferCSVFile(PortalSession portalSession, HttpServletRequest request,String eventId, UploadDTO uploadDto) throws Exception {

		return;
	}
	public void archiveExcel(PortalSession portalSession,String eventId,String templateId,UploadDTO uploadDto) throws IOException {
		java.sql.Date date = new java.sql.Date(System.currentTimeMillis());

		ExcelArchiveTable eaTable = new ExcelArchiveTable();
		eaTable.setMerchId(uploadDto.getMerchant_id());
		eaTable.setInstnId(uploadDto.getInstn_id());
		eaTable.setUploadTime(uploadDto.getUpload_time());
		eaTable.setLastModified(new Timestamp(new java.util.Date().getTime()));
		eaTable.setRecordCount(uploadDto.getRecord_count());
		eaTable.setSuccessCount(uploadDto.getSuccess_count());
		eaTable.setFailureCount(uploadDto.getError_count());
		eaTable.setStatus(Constants.EXCEL_ARCHIVE_STAT_CREATED);
		eaTable.setFileName(uploadDto.getFile_name());
		eaTable.setDelFlag("N");
		eaTable.setTmpltId(templateId);
		eaTable.setEvtTId(eventId);
		eaTable.setMod_count(0);
		eaTable.setCreated_at(date);
		eaTable.setCreated_by(CommonUtil.getCurrentUser(uploadDto));
		eaTable.setOrigExcelFile(getSpecificFileByte(uploadDto.getFile_location() + uploadDto.getFile_name()));
		portalSession.getLeadsSession().save(eaTable);
		uploadDto.setSequence(eaTable.getSerNo());
	}
	@SuppressWarnings("unchecked")
	public static JSONArray fetchfileContent(HttpServletRequest request,
			PortalSession portalSession, String event, String instn_id) throws PortalException {
		/*1. Is request valid */
		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		MultipartFile multipartFile = multipartRequest.getFile("file");
		if (multipartFile == null){
			throw new PortalException(PortalException.INVALID_FILE);
		}

		//validate file extension
		if(multipartFile.getContentType() == null){
			log.info("No file has been chosen");
			throw new PortalException(PortalException.FILE_NOT_FIND);
		}else if(
				CommonUtil.validate_mime_type_of_file(ConfigUtil.getReferenceData(portalSession,Constants.DOC_MIME_TYPE, Constants.DOC_REF_CODE),multipartFile.getContentType()) == false){
			throw new PortalException(PortalException.INVALID_MIME_TYPE);
		}

		/*2. if xls, xlsx, csv then convert to json array */
		JSONObject fileContents=FileHandlerUtil.getContent(portalSession,multipartRequest,event,instn_id);
		/*3. get file schema to the for the fields and map to message*/
		JSONArray recordsArray = FileHandlerUtil.mapContentToMessage(portalSession,fileContents,event,instn_id);



		/*4. set file contents to portal session */
		portalSession.storeObject(UploadConstants.FILE_NAME,fileContents.get(UploadConstants.FILE_NAME).toString());
		portalSession.storeObject(UploadConstants.UPLOAD_TIME, new Timestamp(new java.util.Date().getTime()));
		portalSession.storeObject(UploadConstants.CONTENT_TYPE,fileContents.get(UploadConstants.CONTENT_TYPE));
		portalSession.storeObject(UploadConstants.SIZE,fileContents.get(UploadConstants.SIZE));
		portalSession.storeObject(UploadConstants.FILEMETA,CommonUtil.compress(((JSONObject)fileContents.get(UploadConstants.FILEMETA)).toJSONString()));
		portalSession.storeObject(UploadConstants.RECORDS,CommonUtil.compress(((JSONArray)fileContents.get(UploadConstants.RECORDS)).toJSONString()));
		portalSession.storeObject(UploadConstants.INDEX_MAP,fileContents.get(UploadConstants.INDEX_MAP));	
		/*5. return arrayList*/
		return recordsArray;
	}
	

}
