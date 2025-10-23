package com.fonepaisa.portal.common;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.db.core.ADT;
import com.fonepaisa.portal.db.core.EPM;
import com.fonepaisa.portal.db.core.VFT;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.inquiry.VFTFetchedData;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

public class AuditUtil {
	static Logger log = Logger.getLogger(AuditUtil.class);
	private static final String MESSAGE_KEY="msg";
	private static final String ID="id";
	private static final String DEVICE_ID="device_id";
	private static final String USER_ID="user_id";
	private static final String INSTN_ID = "instn_id";

	public static boolean isVerificationReqdForEvent(
			PortalSession portalSession, String msgName, String action,
			CommonRequestDTO processDto, ProcessRequestInterface processRequestInterface) {
		log.info("isVerificationRequired");
		try {
			ProcessMetaVO processMetaVO=processRequestInterface.getMetaInfo(portalSession);
			if (processMetaVO == null){
				return false;
			}
			if (processMetaVO.isToAudit()==false){
				return false;
			}
		} catch (PortalException e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
			return false;
		}
		
		String instnId=processDto.getInstn_id();
		log.info("isVerificationRequired - EPGM"+msgName+"-"+instnId);
		EPM crit = new EPM();
		crit.setEvent_id(msgName);
		crit.setInstn_id(instnId);
		EPM epm=(EPM)portalSession.getCoreSession().get(EPM.class,crit);
		if(epm != null){
			if (epm.getVerify_reqd() == Constants.Y){
				return true;
			}
		}
		crit.setInstn_id("ALL");
		log.info("isVerificationRequired - EPGM"+msgName+"-"+"ALL");
		epm=(EPM)portalSession.getCoreSession().get(EPM.class,crit);
		if(epm != null){
			if (epm.getVerify_reqd() == Constants.Y){
				return true;
			}
		}
		log.info("isVerificationRequired");
		return false;
	}
	
	
	@SuppressWarnings("unchecked")
	public static void createVerificationRec(PortalSession portalSession,Character action,Character status, String messageString,ProcessMetaVO processMetaVO, Date date) throws PortalException, ParseException {
		log.info("createVerificationRec");
		JSONObject ioMsg;
		ioMsg = (JSONObject) new JSONParser().parse(messageString);
		VFT rec = new VFT();
		String session_id=(new Long(System.currentTimeMillis())).toString()+new Integer(new Double(Math.random()*100).intValue());
		rec.setSession_id(session_id);
		rec.setEvent_id((String)portalSession.getAttributes().get(PortalSession.MESSAGE_NAME));
		rec.setEntity_key(getEntityKey(portalSession,ioMsg,processMetaVO));
		rec.setBusiness_entity(getBusinessKey(portalSession,ioMsg,processMetaVO));
		rec.setId((String)ioMsg.get(ID));
		rec.setInstn_id((String)ioMsg.get(INSTN_ID));
		rec.setDevice_id((String)ioMsg.get(DEVICE_ID));
		rec.setUser_id((String)ioMsg.get(USER_ID));
		rec.setVerify_flg(ActionConstants.VERIFY_STATUS_PENDING);
		rec.setAction_flg(action);
		rec.setInitiated_date(date);
		JSONObject messageLogJson= new JSONObject();
		messageLogJson.put(PortalSession.FORMAT,portalSession.getAttributes().get(PortalSession.FORMAT));
		messageLogJson.put(PortalSession.ACTION,portalSession.getAttributes().get(PortalSession.ACTION));
		messageLogJson.put(MESSAGE_KEY, ioMsg);
		rec.setIo_msg(CommonUtil.createMessageBlob(portalSession, messageLogJson.toString()));
		rec.setCreated_by(rec.getInstn_id()+Constants.HYPHEN+rec.getUser_id());
		rec.setLast_edited_by(rec.getInstn_id()+Constants.HYPHEN+rec.getUser_id());
		rec.setCreated_at(date);
		rec.setLast_edited_at(date);
		rec.setMod_count(0);
	
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,rec,Constants.INSERT);
		log.info("createVerificationRec");
		return;

	}
	@SuppressWarnings("unchecked")
	public static void createAuditRec(PortalSession portalSession,Character action,Character status, String messageString,ProcessMetaVO processMetaVO, Date date) throws PortalException, ParseException {
		log.info("createAuditRec");
		JSONObject ioMsg;
		ioMsg = (JSONObject) new JSONParser().parse(messageString);
		ADT rec = new ADT();
		String session_id=(new Long(System.currentTimeMillis())).toString()+new Integer(new Double(Math.random()*100).intValue());
		/*
	private String checked_note;
	*/
		rec.setSession_id(session_id);
		rec.setEvent_id((String)portalSession.getAttributes().get(PortalSession.MESSAGE_NAME));
		rec.setEntity_key(getEntityKey(portalSession,ioMsg,processMetaVO));
		rec.setBusiness_entity(getBusinessKey(portalSession,ioMsg,processMetaVO));
		rec.setId((String)ioMsg.get(ID));
		rec.setInstn_id((String)ioMsg.get(INSTN_ID));
		rec.setDevice_id((String)ioMsg.get(DEVICE_ID));
		rec.setUser_id((String)ioMsg.get(USER_ID));
		rec.setStatus_flg(status);
		rec.setAction_flg(action);
		rec.setInitiated_date(date);
		JSONObject messageLogJson= new JSONObject();
		messageLogJson.put(PortalSession.FORMAT,portalSession.getAttributes().get(PortalSession.FORMAT));
		messageLogJson.put(PortalSession.ACTION,portalSession.getAttributes().get(PortalSession.ACTION));
		messageLogJson.put(MESSAGE_KEY, ioMsg);
		rec.setIo_msg(CommonUtil.createMessageBlob(portalSession, messageLogJson.toString()));
		rec.setCreated_by(rec.getInstn_id()+Constants.HYPHEN+rec.getUser_id());
		rec.setLast_edited_by(rec.getInstn_id()+Constants.HYPHEN+rec.getUser_id());
		rec.setCreated_at(date);
		rec.setLast_edited_at(date);
		rec.setMod_count(0);
		Character verifyFlg=(Character) portalSession.getAttributes().get(PortalSession.VERIFY);
		if (verifyFlg == Constants.Y){
			CommonRequestDTO vfyMsg=(CommonRequestDTO) portalSession.getAttributes().get(PortalSession.VERIFIER_MSG);
			rec.setVfy_session_id((String)portalSession.getAttributes().get(PortalSession.VERIFY_SESSION));
			rec.setVerify_flg(verifyFlg);
			rec.setChecked_by_id(vfyMsg.getId());
			rec.setChecked_by_instn(vfyMsg.getInstn_id());
			rec.setChecked_by(vfyMsg.getUser_id());
			rec.setChecked_date(date);
		}
		rec.setLast_edited_by(rec.getInstn_id()+Constants.HYPHEN+rec.getUser_id());
		rec.setLast_edited_at(date);
		rec.setMod_count(rec.getMod_count()+1);
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,rec,Constants.INSERT);
		log.info("createAuditRec");
		return;

	}
	private static String getBusinessKey(PortalSession portalSession,
			JSONObject ioMsg, ProcessMetaVO processMetaVO) {
		return (String) ioMsg.get(processMetaVO.getBusinessEntity());
		
	}
	private static String getEntityKey(PortalSession portalSession, JSONObject ioMsg,
			ProcessMetaVO processMetaVO) {
		String entityKey=null;
		for (String key : processMetaVO.getEntityKeyFields()){
			Object entityKeyObj= ioMsg.get(key);
			String keyStr;
			if (entityKeyObj instanceof String){
				keyStr=(String)entityKeyObj;
			}
			else {
				keyStr=String.valueOf(entityKeyObj);
			}
			if (entityKey==null){
				entityKey=keyStr;
			}
			else {
				entityKey+=Constants.PIPE_DELIM+keyStr;
			}
		}
		return entityKey;
	}
	
	public static List<VFT> vfyList(PortalSession portalSession,
			Character currentUserFetch, 
			String sessionId,
			String eventIdList, 
			String batchId,
			String instnId,
			String userId,
			Character verifyFlg,
			String merchantId,
			String fromDate , 
			String toDate,
			String checkedByInstn,
			String checkedBy) throws ParseException, PortalException{

		String hbmQuery=  " from VFT where ";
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
		
		
		if (CommonUtil.isSet(instnId) && PropertyImpl.isOperations(portalSession, instnId)==false){
			hbmQuery += " and business_entity = :instn_id ";	
		}
		
		if (CommonUtil.isSet(merchantId)){ 
			hbmQuery += " and business_entity = :merchant_id ";	
		}
		
		if (CommonUtil.isSet(sessionId)){
			hbmQuery += " and session_id = :session_id ";	
		}
		
		if (CommonUtil.isSet(eventIdList)){
			hbmQuery += " and event_id in (:event_id) ";	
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
		hbmQuery += " order by created_at desc  ";

		Query query = portalSession.getCoreSession().createQuery(hbmQuery);

		if (currentUserFetch !=null){
			if (currentUserFetch == 'I' || currentUserFetch == 'C'){
				query.setParameter("user_id", userId);
				query.setParameter("user_instn_id", instnId);
			
			}
		}
		
		if (CommonUtil.isSet(instnId) && PropertyImpl.isOperations(portalSession, instnId)==false){
			query.setParameter("instn_id", instnId);
		}
		
		if (CommonUtil.isSet(merchantId)){ 
			query.setParameter("merchant_id", merchantId);
		}
		
		if (CommonUtil.isSet(sessionId)){
			query.setParameter("session_id", sessionId);		
		}
		
		if (CommonUtil.isSet(eventIdList)){
			String[] eventList = eventIdList.split(Pattern.quote(","));
			query.setParameterList("event_id", eventList);	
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
		
		List<VFT> resultList = query.list();
		if(resultList == null || resultList.isEmpty()){
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		return resultList;
	}
	
	public static List<ADT> auditList(PortalSession portalSession,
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
			String checkedBy) throws ParseException, PortalException{

		String hbmQuery=  " from ADT where ";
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
		
		
		if (CommonUtil.isSet(instnId) && PropertyImpl.isOperations(portalSession, instnId)==false){
			hbmQuery += " and business_entity = :instn_id ";	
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
		hbmQuery += " order by created_at desc  ";

		Query query = portalSession.getCoreSession().createQuery(hbmQuery);

		if (currentUserFetch !=null){
			if (currentUserFetch == 'I' || currentUserFetch == 'C'){
				query.setParameter("user_id", userId);
				query.setParameter("user_instn_id", instnId);
			
			}
		}
		
		if (CommonUtil.isSet(instnId) && PropertyImpl.isOperations(portalSession, instnId)==false){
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
		
		List<ADT> resultList = query.list();
		if(resultList == null || resultList.isEmpty()){
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		return resultList;
	}


	@SuppressWarnings("unchecked")
	public static void setVfyDataInSession(PortalSession portalSession,
			VFT vft, CommonRequestDTO vfyMsg,ProcessRequestInterface processRequestInterface) throws PortalException {
		log.info("setVfyDataInSession");
		portalSession.getAttributes().put(PortalSession.VERIFY,Constants.Y);
		portalSession.getAttributes().put(PortalSession.VERIFIER_MSG,vfyMsg);
		portalSession.getAttributes().put(PortalSession.VERIFY_SESSION,vft.getSession_id());
		String messageStr=CommonUtil.createMessageString(portalSession, vft.getIo_msg());
		JSONObject messageLogJson;
		try {
			messageLogJson = (JSONObject) new JSONParser().parse(messageStr);
			JSONObject messageJSON= (JSONObject) messageLogJson.get(MESSAGE_KEY);
			ProcessMetaVO processMetaVO=processRequestInterface.getMetaInfo(portalSession); 
			ObjectMapper objectMapper= new ObjectMapper();
			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			portalSession.getAttributes().put(PortalSession.ACTION,messageLogJson.get(PortalSession.ACTION));
			portalSession.getAttributes().put(PortalSession.FORMAT,messageLogJson.get(PortalSession.FORMAT));
			portalSession.getAttributes().put(PortalSession.MESSAGE_NAME,vft.getEvent_id());
			try {
				Object makerMsg = objectMapper.readValue(messageJSON.toJSONString(),processMetaVO.getMessageClass());
				portalSession.getAttributes().put(PortalSession.MAKER_MSG,makerMsg);
			} catch (IOException e) {
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
		} catch (ParseException | PortalException e) {
			
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		log.info("setVfyDataInSession"); 
		
	}

	private static void updateChecker(PortalSession portalSession,Character verifyFlg,Date date) throws PortalException{
		String sessionId=(String) portalSession.getAttributes().get(PortalSession.VERIFY_SESSION);
		VFT rec=null;
		log.info("updateChecker"+verifyFlg);
		Query query = portalSession.getCoreSession().createQuery(
				"from VFT where session_id = :session_id ");
		query.setParameter("session_id", sessionId);
		rec=(VFT) query.uniqueResult();
		if (rec==null){
			return;
		}
		CommonRequestDTO ioMsg=(CommonRequestDTO) portalSession.getAttributes().get(PortalSession.VERIFIER_MSG);
		rec.setChecked_date(date);
		rec.setVerify_flg(verifyFlg);
		rec.setChecked_by_id(ioMsg.getId());
		rec.setChecked_by_instn(ioMsg.getInstn_id());
		rec.setChecked_by(ioMsg.getUser_id());
		rec.setLast_edited_by(rec.getInstn_id()+Constants.HYPHEN+rec.getUser_id());
		rec.setLast_edited_at(date);
		rec.setMod_count(rec.getMod_count()+1);
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,rec,Constants.MODIFY);
		log.info("updateChecker"+verifyFlg);
	}
	
	public static void reject(PortalSession portalSession, Date date) throws PortalException {
		updateChecker(portalSession,  ActionConstants.VERIFY_STATUS_REJECTED, date);
		return;
		
	}
	public static void verify(PortalSession portalSession,Date date) throws PortalException {
		updateChecker(portalSession, ActionConstants.VERIFY_STATUS_VERIFIED, date);
		return;
		
	}
	
	
	public static ArrayList<VFTFetchedData> mapFetchData(ArrayList<VFT> vftList,PortalSession portalSession){
		Iterator<VFT> itr = vftList.iterator();
		ArrayList<VFTFetchedData> mappedData = new ArrayList<VFTFetchedData>();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT); 
		while(itr.hasNext()){
			VFT vft  = itr.next();
			VFTFetchedData vftfetchedData = new VFTFetchedData();
			if(CommonUtil.isSet(vft.getSession_id())){
				vftfetchedData.setSession_id(vft.getSession_id());
			}
			/*if(CommonUtil.isSet(vft.getBatch_id())){
				brlfetchedData.setBatch_id(vft.getBatch_id());
			}*/
			if(CommonUtil.isSet(vft.getEvent_id())){
				vftfetchedData.setEvent_id(vft.getEvent_id());
			}
			if(CommonUtil.isSet(vft.getInstn_id())){
				vftfetchedData.setInstn_id(vft.getInstn_id());
			}
			if(CommonUtil.isSet(vft.getDevice_id())){
				vftfetchedData.setDevice_id(vft.getDevice_id());
			}
			if(CommonUtil.isSet(vft.getUser_id())){
				vftfetchedData.setUser_id(vft.getUser_id());
			}
			if(CommonUtil.isSet(vft.getInstn_id()) && CommonUtil.isSet(vft.getUser_id())){
				try {
					vftfetchedData.setFmt_user_id(UserUtil.getFmtUserId(portalSession, vft.getInstn_id(),
							vft.getUser_id()));
				} catch (PortalException e) {
					log.error(LoggerUtil.getStackTrace(e, portalSession));
				}
			}
			if(vft.getVerify_flg()!=null){
				vftfetchedData.setVerify_flg(vft.getVerify_flg());
			}
			if(vft.getMod_count()!=null){
				vftfetchedData.setMod_count(vft.getMod_count());
			}
			if(CommonUtil.isSet(vft.getCreated_by())){
				vftfetchedData.setCreated_by(vft.getCreated_by());
			}
			if(vft.getCreated_at()!=null){
				vftfetchedData.setCreated_at(sdf.format(vft.getCreated_at()));
			}
			if(CommonUtil.isSet(vft.getLast_edited_by())){
				vftfetchedData.setLast_edited_by(vft.getLast_edited_by());
			}
			if(vft.getLast_edited_at()!=null){
				vftfetchedData.setLast_edited_at(sdf.format(vft.getLast_edited_at()));
			}
			if(CommonUtil.isSet(vft.getChecked_by())){
				vftfetchedData.setChecked_by(vft.getChecked_by());
			}
			if(CommonUtil.isSet(vft.getChecked_by_instn())){
				vftfetchedData.setChecked_by_instn(vft.getChecked_by_instn());
			}
			if(CommonUtil.isSet(vft.getChecked_by_instn()) && CommonUtil.isSet(vft.getChecked_by())){
				try {
					vftfetchedData.setChecked_by_fmt_user_id(UserUtil.getFmtUserId(portalSession,
							vft.getChecked_by_instn(),vft.getChecked_by()));
				} catch (PortalException e) {
					log.error(LoggerUtil.getStackTrace(e, portalSession));
				}
			}
			
			if(CommonUtil.isSet(vft.getBusiness_entity())){
				vftfetchedData.setBusiness_entity(vft.getBusiness_entity());
			}
			if(vft.getIo_msg()!=null){
				byte bMessage[];
				try {
					bMessage = vft.getIo_msg().getBytes(1,(int)vft.getIo_msg().length());
					log.debug(bMessage);
					JSONObject json = (JSONObject) new JSONParser().parse(new String(bMessage));
					vftfetchedData.setData(json);
				} catch (SQLException | ParseException e) {
					log.info(LoggerUtil.getStackTrace(e, portalSession));
				}
				
			}
			mappedData.add(vftfetchedData);
		}
		return mappedData;
	}


	public static boolean isVerificationReqdForEvent(
			PortalSession portalSession, String msgName, String action,
			CommonRequestDTO processDto, FileMaintenanceInterface fileMaintenanceInterface) {
		log.info("isVerificationRequired");
		try {
			ProcessMetaVO processMetaVO=fileMaintenanceInterface.getMetaInfo(portalSession);
			if (processMetaVO == null){
				return false;
			}
			if (processMetaVO.isToAudit()==false){
				return false;
			}
		} catch (PortalException e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
			return false;
		}
		
		String instnId=processDto.getInstn_id();
		log.info("isVerificationRequired - EPGM"+msgName+"-"+instnId);
		EPM crit = new EPM();
		crit.setEvent_id(msgName);
		crit.setInstn_id(instnId);
		EPM epm=(EPM)portalSession.getCoreSession().get(EPM.class,crit);
		if(epm != null){
			if (epm.getVerify_reqd() == Constants.Y){
				return true;
			}
		}
		crit.setInstn_id("ALL");
		log.info("isVerificationRequired - EPGM"+msgName+"-"+"ALL");
		epm=(EPM)portalSession.getCoreSession().get(EPM.class,crit);
		if(epm != null){
			if (epm.getVerify_reqd() == Constants.Y){
				return true;
			}
		}
		log.info("isVerificationRequired");
		return false;
	}


	@SuppressWarnings("unchecked")
	public static void setVfyDataInSession(PortalSession portalSession,
			VFT vft, CommonRequestDTO vfyMsg,
			FileMaintenanceInterface fileMaintenanceInterface) throws PortalException {
		log.info("setVfyDataInSession");
		portalSession.getAttributes().put(PortalSession.VERIFY,Constants.Y);
		portalSession.getAttributes().put(PortalSession.VERIFIER_MSG,vfyMsg);
		portalSession.getAttributes().put(PortalSession.VERIFY_SESSION,vft.getSession_id());
		String messageStr=CommonUtil.createMessageString(portalSession, vft.getIo_msg());
		JSONObject messageLogJson;
		try {
			messageLogJson = (JSONObject) new JSONParser().parse(messageStr);
			JSONObject messageJSON= (JSONObject) messageLogJson.get(MESSAGE_KEY);
			ProcessMetaVO processMetaVO=fileMaintenanceInterface.getMetaInfo(portalSession); 
			ObjectMapper objectMapper= new ObjectMapper();
			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			portalSession.getAttributes().put(PortalSession.ACTION,messageLogJson.get(PortalSession.ACTION));
			portalSession.getAttributes().put(PortalSession.FORMAT,messageLogJson.get(PortalSession.FORMAT));
			portalSession.getAttributes().put(PortalSession.MESSAGE_NAME,vft.getEvent_id());
			try {
				Object makerMsg = objectMapper.readValue(messageJSON.toJSONString(),processMetaVO.getMessageClass());
				portalSession.getAttributes().put(PortalSession.MAKER_MSG,makerMsg);
			} catch (IOException e) {
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
		} catch (ParseException | PortalException e) {
			
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		log.info("setVfyDataInSession"); 		
	}

}
