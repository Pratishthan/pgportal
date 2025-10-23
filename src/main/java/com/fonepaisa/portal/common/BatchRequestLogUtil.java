package com.fonepaisa.portal.common;

import java.sql.Blob;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.JSONException;
import org.json.XML;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import com.fonepaisa.portal.db.core.BRL;
import com.fonepaisa.portal.dto.inquiry.BRLBlobDataFetchDTO;
import com.fonepaisa.portal.dto.inquiry.BRLFetchData;
import com.fonepaisa.portal.dto.inquiry.BRLListDTO;
import com.fonepaisa.portal.dto.process.RequestReconcileDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

public class BatchRequestLogUtil {
	static Logger log = Logger.getLogger(BatchRequestLogUtil.class);

	public static List<BRL> list(PortalSession portalSession,
			Character currentUserFetch, 
			String sessionId,
			String eventId, 
			String batchId,
			String instnId,
			String userId,
			Character statusFlg,
			Character verifyFlg,
			String merchantId,
			String fromDate , 
			String toDate,
			String checkedByInstn,
			String checkedBy,
			Character actionFlag, 
			Character uploadFlag) throws ParseException, PortalException{

		String hbmQuery=  " from BRL where ";
		hbmQuery += " 1 = 1 ";

		/*user and instn id */
		if (currentUserFetch !=null){
			if (currentUserFetch == 'I'){
				if (CommonUtil.isSet(userId)){
					hbmQuery += " and ( user_id != :user_id or instn_id != :user_instn_id) ";	
				}
			}
			else if (currentUserFetch == 'C'){
				if (CommonUtil.isSet(userId) ){
					hbmQuery += " and ( user_id = :user_id and instn_id = :user_instn_id) ";	
				}
			}	
		}


		if (CommonUtil.isSet(instnId)){
			hbmQuery += " and INSTN_ID = :instn_id ";	
		}

		if (CommonUtil.isSet(merchantId)){ 
			hbmQuery += " and business_entity = :merchant_id ";	
		}

		if (CommonUtil.isSet(sessionId)){
			hbmQuery += " and session_id = :session_id ";	
		}

		if (CommonUtil.isSet(eventId)){
			hbmQuery += " and event_id = :event_id ";	
		}
		if (statusFlg != null){
			hbmQuery += " and status_flg = :status_flg ";	
		}
		if (verifyFlg != null){
			hbmQuery += " and verify_flg = :verify_flg ";	
		}
		if (CommonUtil.isSet(fromDate)){
			hbmQuery+=" and created_at >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if (CommonUtil.isSet(toDate)){
			hbmQuery+=" and created_at <= TO_DATE(:to_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if (CommonUtil.isSet(checkedByInstn)){
			hbmQuery+=" and checked_by_instn = :checked_by_instn ";	
		}
		if (CommonUtil.isSet(checkedBy)){
			hbmQuery+=" and checked_by = :checked_by ";	
		}
		if (CommonUtil.isSet(batchId)){
			hbmQuery += " and batch_id = :batch_id ";	
		}
		if (actionFlag!=null){
			hbmQuery += " and action_flg = :action_flg ";	
		}
		if (uploadFlag!=null){
			hbmQuery += " and upload_flg = :uplaod_flg ";	
		}
		hbmQuery += " order by created_at desc  ";

		Query query = portalSession.getCoreSession().createQuery(hbmQuery);

		if (currentUserFetch !=null){
			if (currentUserFetch == 'I' || currentUserFetch == 'C'){
				query.setParameter("user_id", userId);
				query.setParameter("user_instn_id", instnId);

			}
		}

		if (CommonUtil.isSet(instnId) ){
			query.setParameter("instn_id", instnId);
		}

		if (CommonUtil.isSet(merchantId)){ 
			query.setParameter("merchant_id", merchantId);
		}

		if (CommonUtil.isSet(sessionId)){
			query.setParameter("session_id", sessionId);		
		}

		if (CommonUtil.isSet(eventId)){
			query.setParameter("event_id", eventId);	
		}
		if (statusFlg != null){
			query.setParameter("status_flg", statusFlg);		
		}
		if (verifyFlg != null){
			query.setParameter("verify_flg", verifyFlg);		
		}
		if (CommonUtil.isSet(fromDate)){
			query.setParameter("from_date",fromDate);	
		}
		if (CommonUtil.isSet(toDate)){
			query.setParameter("to_date",toDate);		
		}
		if (CommonUtil.isSet(checkedByInstn)){
			query.setParameter("checked_by_instn",checkedByInstn);	
		}
		if (CommonUtil.isSet(checkedBy)){
			query.setParameter("checked_by",checkedBy);
		}
		if (CommonUtil.isSet(batchId)){
			query.setParameter("batch_id",batchId);
		}
		if (actionFlag!=null){
			query.setParameter("action_flg",actionFlag);
		}
		if (uploadFlag!=null){
			query.setParameter("uplaod_flg",uploadFlag);
		}
		List<BRL> resultList = query.list();
		if(resultList == null || resultList.isEmpty()){
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		return resultList;
	}



	public static String fetchEntityFromBRL(PortalSession portalSession, 
			String session_id) {
		try{
			Query query = portalSession.getCoreSession().createSQLQuery("select business_entity from BRL "
					+ "where session_id = :session_id ")
					.setParameter("session_id", session_id);
			List<Object> txns =  query.list();
			for(Object row : txns) {
				return (String)row;
			}
			log.debug("no row fetched");
		}catch(Exception e){
			e.printStackTrace();
			LoggerUtil.getStackTrace(e, portalSession);
		}
		log.debug("no row fetched so returning null");
		return null;
	}
	public static JSONObject fetchBlobData(PortalSession portalSession, 
			String session_id,
			String batch_id, String event_id) {
		try{
			Query query = portalSession.getCoreSession().createSQLQuery("select message_log from BRL "
					+ "where session_id = :session_id and batch_id= :batch_id"
					+ " and event_id = :event_id ")
					.setParameter("session_id", session_id)
					.setParameter("batch_id", batch_id)
					.setParameter("event_id", event_id);
			List<Object> txns =  query.list();
			for(Object row : txns) {
				log.info("parsing blob");
				Blob blob_data;
				byte bMessage[];
				blob_data = (Blob)row;
				log.info(blob_data);
				if(blob_data != null){
					bMessage = blob_data.getBytes(1,(int)blob_data.length());
					log.info(bMessage);
					JSONObject json = (JSONObject) new JSONParser().parse(new String(bMessage));
					return json;
				}
			}
			log.debug("no blob data fetched");
		}catch(Exception e){
			e.printStackTrace();
			LoggerUtil.getStackTrace(e, portalSession);
		}
		log.debug("no blob data fetched so returning null");
		return null;
	}
	public static String getMessageStringForVerify(PortalSession portalSession,
			BRL rec) throws PortalException {
		String messageStr=CommonUtil.createMessageString(portalSession, rec.getMessage_log());
		JSONObject messageLogJson;
		try {
			messageLogJson = (JSONObject) new JSONParser().parse(messageStr);
			portalSession.storeObject(UploadConstants.FILE_NAME, messageLogJson.get(UploadConstants.FILE_NAME));
			JSONObject messageJSON= CommonUtil.decompressJSONObject(messageLogJson.get(String.valueOf(BatchConstants.STATUS_POST_VALIDATE)));
			return messageJSON.toJSONString();
		} catch (ParseException e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}
	public static String getMessageStringForBatchRecord(PortalSession portalSession,BRL rec) throws ParseException, PortalException{

		String messageStr=CommonUtil.createMessageString(portalSession, rec.getMessage_log());
		JSONObject json= (JSONObject) new JSONParser().parse(messageStr);
		if (json == null){
			throw new PortalException(PortalException.NOT_SETUP);
		}

		JSONObject subJson = null;
		if(json.containsKey(BatchConstants.STATUS_POST_EDIT.toString())){
			subJson = CommonUtil.decompressJSONObject(json.get(BatchConstants.STATUS_POST_EDIT.toString()));
		}else if(json.containsKey(BatchConstants.STATUS_POST_VALIDATE.toString())){
			subJson = CommonUtil.decompressJSONObject(json.get(BatchConstants.STATUS_POST_VALIDATE.toString()));
		}else{
			throw new PortalException(PortalException.NO_RECORDS);

		}
		return subJson.toJSONString();
	}
	public static ArrayList<BRLFetchData> mapFetchData(ArrayList<BRL> brlList,BRLListDTO request, PortalSession portalSession){
		Iterator<BRL> itr = brlList.iterator();
		ArrayList<BRLFetchData> mappedData = new ArrayList<BRLFetchData>();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT); 
		while(itr.hasNext()){
			BRL brl  = itr.next();
			
			BRLFetchData brlfetchedData = new BRLFetchData();
			if(CommonUtil.isSet(brl.getSession_id())){
				brlfetchedData.setSession_id(brl.getSession_id());
			}
			if(CommonUtil.isSet(brl.getBatch_id())){
				brlfetchedData.setBatch_id(brl.getBatch_id());
			}
			if(CommonUtil.isSet(brl.getEvent_id())){
				brlfetchedData.setEvent_id(brl.getEvent_id());
			}
			if(CommonUtil.isSet(brl.getInstn_id())){
				brlfetchedData.setInstn_id(brl.getInstn_id());
			}
			if(CommonUtil.isSet(brl.getDevice_id())){
				brlfetchedData.setDevice_id(brl.getDevice_id());
			}
			if(CommonUtil.isSet(brl.getUser_id())){
				brlfetchedData.setUser_id(brl.getUser_id());
			}
			if(CommonUtil.isSet(brl.getInstn_id()) && CommonUtil.isSet(brl.getUser_id())){
				try {
					brlfetchedData.setFmt_user_id(UserUtil.getFmtUserId(portalSession, brl.getInstn_id(),
							brl.getUser_id()));
				} catch (PortalException e) {
					log.error(LoggerUtil.getStackTrace(e, portalSession));
				}
			}
			if(CommonUtil.isSet(brl.getNote())){
				brlfetchedData.setNote(brl.getNote());
			}
			if(CommonUtil.isSet(brl.getValidation_summary())){
				brlfetchedData.setValidation_summary(brl.getValidation_summary());
			}
			if(CommonUtil.isSet(brl.getEdit_summary())){
				brlfetchedData.setEdit_summary(brl.getEdit_summary());
			}
			if(CommonUtil.isSet(brl.getProcess_summary())){
				brlfetchedData.setProcess_summary(brl.getProcess_summary());
			}
			if(brl.getStatus_flg()!=null){
				brlfetchedData.setStatus_flg(brl.getStatus_flg());
			}
			if(brl.getVerify_flg()!=null){
				brlfetchedData.setVerify_flg(brl.getVerify_flg());
			}
			if(brl.getMod_count()!=null){
				brlfetchedData.setMod_count(brl.getMod_count());
			}
			if(CommonUtil.isSet(brl.getCreated_by())){
				brlfetchedData.setCreated_by(brl.getCreated_by());
			}
			if(brl.getCreated_at()!=null){
				brlfetchedData.setCreated_at(sdf.format(brl.getCreated_at()));
			}
			if(CommonUtil.isSet(brl.getLast_edited_by())){
				brlfetchedData.setLast_edited_by(brl.getLast_edited_by());
			}
			if(brl.getLast_edited_at()!=null){
				brlfetchedData.setLast_edited_at(sdf.format(brl.getLast_edited_at()));
			}
			if(CommonUtil.isSet(brl.getChecked_by())){
				brlfetchedData.setChecked_by(brl.getChecked_by());
			}
			if(CommonUtil.isSet(brl.getChecked_by_instn())){
				brlfetchedData.setChecked_by_instn(brl.getChecked_by_instn());
			}
			if(CommonUtil.isSet(brl.getChecked_by_instn()) && CommonUtil.isSet(brl.getChecked_by())){
				try {
					brlfetchedData.setChecked_by_fmt_user_id(UserUtil.getFmtUserId(portalSession,
							brl.getChecked_by_instn(),brl.getChecked_by()));
				} catch (PortalException e) {
					log.error(LoggerUtil.getStackTrace(e, portalSession));
				}
			}

			if(CommonUtil.isSet(brl.getBusiness_entity())){
				brlfetchedData.setBusiness_entity(brl.getBusiness_entity());
			}

			mappedData.add(brlfetchedData);
		}
		return mappedData;
	}




	@SuppressWarnings("unchecked")
	public static String prepareBlobResponse(PortalSession portalSession,
			String format, BRLBlobDataFetchDTO request, BatchProcessRequestInterface batchRequestInterface) throws PortalException {
		//log.debug("json fetched "+json);

		BRLData brlData = getResponseResult(batchRequestInterface, portalSession,request);

		if (format.equalsIgnoreCase("json")){
			JSONObject responseObj=new JSONObject();
			responseObj.put("session_id",request.getSession_id());
			responseObj.put("event_id",request.getEvent_id());
			responseObj.put("batch_id",request.getBatch_id());
			responseObj.put("id",request.getId());
			responseObj.put("instn_id",request.getInstn_id());
			responseObj.put("device_id",request.getDevice_id());
			responseObj.put("token",request.getToken());
			responseObj.put("sign",request.getSign());
			responseObj.put("fmt_user_id",request.getFmt_user_id());
			responseObj.put("user_id",request.getUser_id());
			responseObj.put("time",request.getTime());
			responseObj.put("resp_code",PortalException.getCode(PortalException.SUCCESSFUL));
			responseObj.put("resp_msg",PortalException.getDescription(PortalException.SUCCESSFUL));
			responseObj.put("requests",brlData.responseResult);
			return responseObj.toJSONString();
		}else if (format.equalsIgnoreCase("csv")){
			if(brlData == null){
				log.error(" BRL DATA does not exist");
			}
			if (brlData.indexMapFlag!=null && false==brlData.indexMapFlag){
				if (brlData.recordsFlag){
					if(brlData.headers!=null){
						brlData.headers.add("response code");
						brlData.headers.add("response message");
					}
					else if (brlData.fileMeta !=null){
						BatchRequestLogUtil.addHeaderToMeta(brlData.fileMeta,"response code");
						BatchRequestLogUtil.addHeaderToMeta(brlData.fileMeta,"response message");
					}
				}else {
					brlData.headers 			 		 = new JSONArray();
					JSONObject rec					 	 = brlData.resultSetHeader;
					Set keySet 						 	 = rec.keySet();
					JSONArray finalHeaderNames 			 = new JSONArray();
					java.util.Iterator<String> keySetItr = keySet.iterator();
					while(keySetItr.hasNext()){
						String header = keySetItr.next();
						if(header.startsWith("_")){
							continue;
						}else if(header.equals(Constants.RESP_CODE) || header.equals(Constants.RESP_MSG)){
							finalHeaderNames.add(header);
						}else{
							brlData.headers.add(header);
						}
					}
					for(int i=0;i<finalHeaderNames.size();i++){
						brlData.headers.add(finalHeaderNames.get(i));
					}

				}
			}else {
				if (brlData.recordsFlag){
					if(brlData.headers!=null){
						brlData.headers.add("response code");
						brlData.headers.add("response message");
						brlData.headers.add("group response code");
						brlData.headers.add("group response message");
					}
					else if (brlData.fileMeta !=null){
						BatchRequestLogUtil.addHeaderToMeta(brlData.fileMeta,"response code");
						BatchRequestLogUtil.addHeaderToMeta(brlData.fileMeta,"response message");
						BatchRequestLogUtil.addHeaderToMeta(brlData.fileMeta,"group response code");
						BatchRequestLogUtil.addHeaderToMeta(brlData.fileMeta,"group response message");
					}
					
				}else {
					brlData.headers 			 	= new JSONArray();
					JSONObject rec					 	= brlData.resultSetHeader;
					Set keySet 						 	= rec.keySet();
					JSONArray finalHeaderNames 			= new JSONArray();
					java.util.Iterator<String> keySetItr  = keySet.iterator();
					while(keySetItr.hasNext()){
						String header = keySetItr.next();
						if(header.startsWith("_")){
							continue;
						}else if(header.equals(Constants.RESP_CODE) || header.equals(Constants.RESP_MSG)){
							finalHeaderNames.add(header);
						}else{
							brlData.headers.add(header);
						}
					}

					for(int i=0;i<finalHeaderNames.size();i++){
						brlData.headers.add(finalHeaderNames.get(i));
					}
				}
			}
			if(brlData.headers !=null){
				return CommonUtil.createCSV(brlData.headers,brlData.responseResult);
			}
			else {
				return CommonUtil.createCSV(brlData.fileMeta,brlData.responseResult);
			}
		}
		else if (format.equalsIgnoreCase("xml")){
			JSONObject responseObj=new JSONObject();
			responseObj.put("session_id",request.getSession_id());
			responseObj.put("event_id",request.getEvent_id());
			responseObj.put("batch_id",request.getBatch_id());
			responseObj.put("id",request.getId());
			responseObj.put("instn_id",request.getInstn_id());
			responseObj.put("device_id",request.getDevice_id());
			responseObj.put("token",request.getToken());
			responseObj.put("sign",request.getSign());
			responseObj.put("fmt_user_id",request.getFmt_user_id());
			responseObj.put("user_id",request.getUser_id());
			responseObj.put("time",request.getTime());
			responseObj.put("resp_code",PortalException.getCode(PortalException.SUCCESSFUL));
			responseObj.put("resp_msg",PortalException.getDescription(PortalException.SUCCESSFUL));
			responseObj.put("requests",brlData.responseResult);
			return XML.toString(responseObj);
		}
		else {
			JSONObject defaultResponse = new JSONObject(); 
			try {
				defaultResponse.put("error_code","7999");

				defaultResponse.put("error_desc","Unable to respond.");
			}catch (JSONException e) {
				log.error(LoggerUtil.getStackTrace(e));
			}
			return defaultResponse.toString();
		}

	}


	private static BRLData getResponseResult( BatchProcessRequestInterface batchRequestInterface, PortalSession portalSession, 
			BRLBlobDataFetchDTO request) throws PortalException {
		BRLData brlData = new BRLData();
		/*1. Fetch data from brl table*/
		JSONObject json = fetchBlobData(portalSession, request.getSession_id(),
				request.getBatch_id(), request.getEvent_id());
		log.debug("json fetched "+json);
		if (json == null){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		/*2. Get the json object from the result set*/
		JSONObject subJson = null;
		if(json.containsKey(BatchConstants.STATUS_POST_PROCESS.toString())){
			subJson = CommonUtil.decompressJSONObject(json.get(BatchConstants.STATUS_POST_PROCESS.toString()));
		}else if(json.containsKey(BatchConstants.STATUS_POST_EDIT.toString())){
			subJson = CommonUtil.decompressJSONObject(json.get(BatchConstants.STATUS_POST_EDIT.toString()));
		}else if(json.containsKey(BatchConstants.STATUS_POST_VALIDATE.toString())){
			subJson = CommonUtil.decompressJSONObject(json.get(BatchConstants.STATUS_POST_VALIDATE.toString()));
		}else{
			throw new PortalException(PortalException.NO_RECORDS);
		}
		log.info("after decmpressing data");
		if (subJson == null){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		/*3. fetch Meta Info to get the field name for the resultSet*/
		BatchProcessMetaVO batchProcessMeta=batchRequestInterface.getMetaInfo(portalSession);
		if (batchProcessMeta==null){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		String resultSetKey=batchProcessMeta.getRequestField();
		if (CommonUtil.isSet(resultSetKey)==false){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		JSONArray resultSet = (JSONArray) subJson.get(resultSetKey);
		if (resultSet == null || resultSet.isEmpty()){
			throw new PortalException(PortalException.NO_RECORDS);
		}
		brlData.resultSetHeader = (JSONObject) resultSet.get(0);
		/*4. Get the headers */
		if(json.containsKey(UploadConstants.HEADERS)){
			brlData.headers=CommonUtil.decompressJSONArray(json.get(UploadConstants.HEADERS));
			brlData.fileMeta=null;
		}
		else if (json.containsKey(UploadConstants.FILEMETA)) {
			brlData.headers=null;
			brlData.fileMeta=CommonUtil.decompressJSONObject(json.get(UploadConstants.FILEMETA));
		}
		else {
			/*API Calls*/
		}
		/*5. Have additional headers if downlaod key is set */
		JSONObject addnlHeaders = new JSONObject();
		try {
			JSONObject pdtData = PdtUtil.getBatchProgramMetaData(portalSession, fetchEntityFromBRL(portalSession,request.getSession_id()), request.getEvent_id());
			if(pdtData.containsKey(BatchConstants.DOWNLOAD)) {
				JSONObject downloadData = (JSONObject) pdtData.get(BatchConstants.DOWNLOAD);
				if(downloadData.containsKey(UploadConstants.COMPRESS)) {
					portalSession.getAttributes().put(UploadConstants.COMPRESS,downloadData.get(UploadConstants.COMPRESS));
				}
				if(downloadData.containsKey(BatchConstants.ADDNL_HEADERS)) {
					addnlHeaders			 			 = (JSONObject) downloadData.get(BatchConstants.ADDNL_HEADERS);
					
					Set keySet 						 	 = addnlHeaders.keySet();
					java.util.Iterator<String> keySetItr = keySet.iterator();
					while(keySetItr.hasNext()){
						String key=(String) addnlHeaders.get(keySetItr.next());
						if(brlData.headers != null){
							brlData.headers.add(key);
						}
						else if(brlData.fileMeta !=null){
							addHeaderToMeta(brlData.fileMeta,key);
						}
					}
					log.debug("addnl headers added and data is "+brlData.headers.toJSONString());
				}else {
					log.debug("no addnl headers");
				}
			}else {
				log.debug("no download data");
			}
		}catch(Exception e) {
			log.info("No extra headers available");
		}
		JSONArray records=CommonUtil.decompressJSONArray(json.get(UploadConstants.RECORDS));
		brlData.responseResult=null;
		JSONObject indexMap=(JSONObject) json.get(UploadConstants.INDEX_MAP);
		if ((brlData.headers != null || brlData.fileMeta !=null) && records != null){
			brlData.recordsFlag =true;
			/*use upload logic*/
			if (indexMap == null){
				brlData.responseResult=fetchFileRecordResult(portalSession,records,resultSet,addnlHeaders);
				brlData.indexMapFlag=false;
			}else{
				//TODO Addnl Header map for sub group data need to be checked 
				brlData.indexMapFlag=true;
				brlData.responseResult=fetchFileRecordResult(portalSession,records,subJson,indexMap);
			}
		}else {
			brlData.recordsFlag =false;
			/*use api logic*/
			brlData.responseResult=resultSet;
		}

		return brlData;
	}
	private static void addHeaderToMeta(JSONObject fileMeta, String key) {
		JSONArray sheets=(JSONArray) fileMeta.get(UploadConstants.SHEETS);
		if(sheets != null){
			for ( int i=0; i < sheets.size();i++){
				JSONObject sheetInfo=(JSONObject) sheets.get(i);
				JSONArray headers=(JSONArray) sheetInfo.get(UploadConstants.HEADERS);
				if(headers !=null){
					headers.add(key);
				}
			}
		}
		
	}




	private static JSONArray fetchFileRecordResult(PortalSession portalSession,
			JSONArray records, JSONObject request, JSONObject indexMap) {
		JSONObject resultSet;

		try {
			resultSet = FileHandlerUtil.getResultSet(request, indexMap);
			JSONArray responseSet=FileHandlerUtil.mergeFileRecords(records, indexMap, resultSet);
			return responseSet;
		} catch (PortalException | java.text.ParseException e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
		}
		catch(Exception e){
			log.info(LoggerUtil.getStackTrace(e, portalSession));
		}
		return fetchDfltRecordResult(records);

	}
	private static JSONArray fetchDfltRecordResult(JSONArray records){
		JSONArray responseSet= new JSONArray();

		if (records != null){
			for (int i=0; i < records.size(); i++){
				JSONObject record=(JSONObject) records.get(i);
				String indxStr=(String) record.get(UploadConstants.RECORD_INDEX);
				Integer indx=Integer.valueOf(indxStr);
				if (indx == UploadConstants.IGNORE_RECORD){
					record.put("response code","7999");
					record.put("response message","Record Ignored");
				}
				else {
					record.put("response code","");
					record.put("response message","");
				}
				responseSet.add(record);
			}	
		}
		return responseSet;

	}

	private static JSONArray fetchFileRecordResult(PortalSession portalSession,
			JSONArray records, JSONArray resultSet, JSONObject addnlHeaders) {
		JSONArray responseSet= new JSONArray();
		try {
			for (int i=0; i < records.size(); i++){
				JSONObject record=(JSONObject) records.get(i);
				String indxStr=(String) record.get(UploadConstants.RECORD_INDEX);
				Integer indx=Integer.valueOf(indxStr);
				if (indx == UploadConstants.IGNORE_RECORD){
					record.put("response code","7999");
					record.put("response message","Record Ignored");
				}
				else {
					JSONObject resultRec=(JSONObject) resultSet.get(indx);
					record.put("response code",resultRec.get(Constants.RESP_CODE));
					record.put("response message",resultRec.get(Constants.RESP_MSG));
					Set keySet 						 	 = addnlHeaders.keySet();
					java.util.Iterator<String> keySetItr = keySet.iterator();
					while(keySetItr.hasNext()){
						String key = keySetItr.next();
						if(resultRec.containsKey(key)) {
							record.put(addnlHeaders.get(key),resultRec.get(key));
						}
					}
				}
				responseSet.add(record);
			}
			return responseSet;
		}
		catch(Exception e){
			log.info(LoggerUtil.getStackTrace(e, portalSession));
		}
		return fetchDfltRecordResult(records);
	}




	public static String getBatchIdForUploadedFile(PortalSession portalSession,String inpId,String inpFileName,int inpNumOfDays) {
		try{
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.DATE, -1*inpNumOfDays); 
			SimpleDateFormat s = new SimpleDateFormat(Constants.DATE_REQ_FORMAT); // you can specify your format here...
			StringBuilder strBuilder = new StringBuilder();
			strBuilder.append("select message_log,batch_id from BRL ");
			strBuilder.append("where id = :id and created_at >= to_date(:from_date,'YYYY-MM-DD') ");
			strBuilder.append("and upload_flg = :yes ");
			strBuilder.append("order by created_at desc ");
			Query query = portalSession.getCoreSession().createSQLQuery(strBuilder.toString())
					.setParameter("id", inpId)
					.setParameter("yes", Constants.YES)
					.setParameter("from_date", s.format(new Date(cal.getTimeInMillis())));
			@SuppressWarnings("unchecked")
			List<Object[]> txns =  query.list();
			for(Object[] row:txns) {
				log.info("parsing blob");
				Blob blob_data;
				byte bMessage[];
				blob_data = (Blob) row[0];
				String batch_id=(String) row[1];
				log.info(blob_data);
				if(blob_data != null){
					bMessage = blob_data.getBytes(1,(int)blob_data.length());
					log.info(bMessage);
					try{
						log.info("String--->"+new String(bMessage));
						JSONObject json = (JSONObject) new JSONParser().parse(new String(bMessage));
						String fileName=(String) json.get(UploadConstants.FILE_NAME);
						log.info("FileName--->"+fileName);
						
						if(fileName.equalsIgnoreCase(inpFileName)){
							return batch_id;
						}
					}
					catch(Exception e){
						e.printStackTrace();
						continue;
					}

				}
			}
			log.debug("no blob data fetched");
		}catch(Exception e){
			e.printStackTrace();
			LoggerUtil.getStackTrace(e, portalSession);
		}
		log.debug("no blob data fetched so returning null");
		return null;

	}
}

class BRLData{
	JSONArray responseResult;
	Boolean indexMapFlag;
	JSONArray headers;
	JSONObject fileMeta;
	JSONObject resultSetHeader;
	String businessEntity;
	Boolean recordsFlag;
}

