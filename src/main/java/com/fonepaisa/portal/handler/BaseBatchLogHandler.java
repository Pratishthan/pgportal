package com.fonepaisa.portal.handler;

import java.io.IOException;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.LockOptions;
import org.hibernate.Query;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.db.core.BRL;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.ibm.icu.text.SimpleDateFormat;

@Component
@Transactional(propagation=Propagation.REQUIRES_NEW)
public class BaseBatchLogHandler {
	private static final int HIGH_NUMBER=999999;
	static Logger log = Logger.getLogger(BaseBatchLogHandler.class);
	private static final String REQUEST_ID = "request_id";
	private static final String ID="id";
	private static final String DEVICE_ID="device_id";
	private static final String USER_ID="user_id";
	private static final String RESP_CODE="resp_code";
	private static final String RESP_MSG="resp_msg";
	private static final String RECORD_COUNT="record_count";
	private static final String ERROR_COUNT="error_count";
	private static final String SUCCESS_COUNT="success_count";
	private static final String INSTN_ID = "instn_id";
	private static final String MERCHANT_ID = "merchant_id";
	/*	
	private String session_id;
	private String batch_id;
	private String event_id;
	private String id;
	private String instn_id;
	private String device_id;
	private String user_id;
	private String note;
	private Character status_flg;

	private Blob message_log;
	private Character upload_flg;
	private Character action_flg;
	private String validation_summary;
	private String edit_summary;
	private String process_summary;

	private Integer mod_count;
	private String created_by;
	private String last_edited_by;

	 * */
		private static String fetchSummary(JSONObject batchIOMsg) {
		Long record_count=(Long) batchIOMsg.get(RECORD_COUNT);
		Long error_count=(Long) batchIOMsg.get(ERROR_COUNT);
		Long success_count=(Long) batchIOMsg.get(SUCCESS_COUNT);
		return record_count+","+success_count+","+error_count;
	}

	@SuppressWarnings("unchecked")
	public void create(PortalSession portalSession, Character status, boolean toBeVerified,String businessEntity, String messageString, Date date) throws PortalException, ParseException, IOException{

		JSONObject batchIOMsg;
		batchIOMsg = (JSONObject) new JSONParser().parse(messageString);
		
		String requestId=(String)batchIOMsg.get(BaseBatchLogHandler.REQUEST_ID);
		if (CommonUtil.isSet(requestId)==false){

			return;
		}
		
		String action=(String)portalSession.getAttributes().get(PortalSession.ACTION);
		if (CommonUtil.isSet(action)==false){
			return;
		}
		BRL rec= new BRL();
		String session_id=(new Long(System.currentTimeMillis())).toString()+new Integer(new Double(Math.random()*100).intValue());
		String merchantId="";
		if(CommonUtil.isSet(businessEntity)==false){
			merchantId=(String) batchIOMsg.get(MERCHANT_ID);
			rec.setBusiness_entity(merchantId);
		}
		else {
			rec.setBusiness_entity(businessEntity);
			
		}
		rec.setSession_id(session_id);
		rec.setBatch_id(requestId);
		rec.setEvent_id((String)portalSession.getAttributes().get(PortalSession.MESSAGE_NAME));
		rec.setId((String)batchIOMsg.get(BaseBatchLogHandler.ID));
		rec.setInstn_id((String)batchIOMsg.get(BaseBatchLogHandler.INSTN_ID));
		rec.setDevice_id((String)batchIOMsg.get(BaseBatchLogHandler.DEVICE_ID));
		rec.setUser_id((String)batchIOMsg.get(BaseBatchLogHandler.USER_ID));
		rec.setNote(portalSession.getRemarks());
		rec.setStatus_flg(status);
		String makerRequired="N";
		if (toBeVerified){
			makerRequired = (String) portalSession.getAttributes().get(PortalSession.MAKER_REQUIRED);
			if(makerRequired != null && ((String)makerRequired).equalsIgnoreCase(Constants.YES)) {
				rec.setVerify_flg(ActionConstants.MAKER_STATUS_NEEDED);
			}
			else {
				rec.setVerify_flg(ActionConstants.VERIFY_STATUS_NEEDED);
			}
		}
		if (action.equalsIgnoreCase(ActionConstants.ADD)){
			rec.setAction_flg(BatchConstants.ACTION_ADD);
		}
		else if (action.equalsIgnoreCase(ActionConstants.EXECUTE)){
			rec.setAction_flg(BatchConstants.ACTION_EXECUTE);
		}
		else if (action.equalsIgnoreCase(ActionConstants.PROCESS)){
			rec.setAction_flg(BatchConstants.ACTION_PROCESS);
		}
		else if (action.equalsIgnoreCase(ActionConstants.MODIFY)){
			rec.setAction_flg(BatchConstants.ACTION_MODIFY);
		}
		JSONObject messageLogJson= new JSONObject();
		messageLogJson.put(String.valueOf(status), CommonUtil.compress(messageString));
		
		boolean isUpload=(boolean) portalSession.getAttributes().get(ActionConstants.UPLOAD);
		if (isUpload){
			rec.setUpload_flg(Constants.Y);
			messageLogJson.put(UploadConstants.FILE_NAME, portalSession.getObject(UploadConstants.FILE_NAME));
			Timestamp uploadTime=(Timestamp) portalSession.getObject(UploadConstants.UPLOAD_TIME);
			if (uploadTime !=null){
			messageLogJson.put(UploadConstants.UPLOAD_TIME, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(uploadTime));
			}
			messageLogJson.put(UploadConstants.CONTENT_TYPE, portalSession.getObject(UploadConstants.CONTENT_TYPE));
			Long size=(Long) portalSession.getObject(UploadConstants.SIZE);
			messageLogJson.put(UploadConstants.SIZE,String.valueOf(size));
			messageLogJson.put(UploadConstants.FILEMETA, portalSession.getObject(UploadConstants.FILEMETA));
			messageLogJson.put(UploadConstants.RECORDS, portalSession.getObject(UploadConstants.RECORDS));
			messageLogJson.put(UploadConstants.INDEX_MAP, portalSession.getObject(UploadConstants.INDEX_MAP));
			messageLogJson.put(UploadConstants.MAKER_NEEDED, makerRequired);
						
		}
		else{
			rec.setUpload_flg(Constants.N);
		}
		rec.setMessage_log(CommonUtil.createMessageBlob(portalSession, messageLogJson.toString()));
		if (status==BatchConstants.STATUS_POST_VALIDATE){
			rec.setValidation_summary(fetchSummary(batchIOMsg));
		}
		if (status==BatchConstants.STATUS_POST_EDIT){
			rec.setEdit_summary(fetchSummary(batchIOMsg));
		}
		if (status==BatchConstants.STATUS_POST_PROCESS){
			rec.setProcess_summary(fetchSummary(batchIOMsg));
		}
		
		rec.setCreated_by(rec.getInstn_id()+Constants.HYPHEN+rec.getUser_id());
		rec.setLast_edited_by(rec.getInstn_id()+Constants.HYPHEN+rec.getUser_id());
		rec.setCreated_at(date);
		rec.setLast_edited_at(date);
		rec.setMod_count(0);
	
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,rec,Constants.INSERT);
		portalSession.getAttributes().put(PortalSession.LOG_SESSION,session_id);
		
		return;
	}

	public void update(PortalSession portalSession, Character status, String messageString, Date date) throws ParseException, PortalException{
		
		log.debug("BRLUPD: brl update ");
		JSONObject batchIOMsg;
		batchIOMsg = (JSONObject) new JSONParser().parse(messageString);
		if(CommonUtil.isSet((String)batchIOMsg.get(REQUEST_ID))==false){
			return;
		}
		String sessionId=(String) portalSession.getAttributes().get(PortalSession.LOG_SESSION);;
		int counter = HIGH_NUMBER; 
		/* As in the first request post startup we have delay in execution, 
		 * updates fail as create as not happened*/
		while((CommonUtil.isSet(sessionId)==false) && (counter > 0)){
			sessionId=(String) portalSession.getAttributes().get(PortalSession.LOG_SESSION);
			log.debug("Didn't get session id in the first instance, hence trying again :"+counter);
			counter--;
		}
		
		BRL rec=null;
		String action=(String)portalSession.getAttributes().get(PortalSession.ACTION);
		if (CommonUtil.isSet(action)==false){
			log.debug("BRLUPD: brl update failed as action is blank "+action);
			return;
		}
		
		Query query = portalSession.getCoreSession().createQuery(
				"from BRL where session_id = :session_id ");
		query.setParameter("session_id", sessionId);
		rec=(BRL) query.uniqueResult();
		
		counter=HIGH_NUMBER;
		while(rec ==null && counter > 0){
			log.debug(" didnt get record, fetch again coding for concurrency:-"+status+" count:"+counter);
			rec=(BRL) query.uniqueResult();
			counter --;
		}
		
		portalSession.getCoreSession().refresh(rec, LockOptions.UPGRADE);
		log.debug(" BRLUPD: record found "+rec.getBatch_id());
		
		String messageStr=CommonUtil.createMessageString(portalSession, rec.getMessage_log());
		JSONObject messageLogJson;
		messageLogJson = (JSONObject) new JSONParser().parse(messageStr);
		messageLogJson.put(String.valueOf(status),CommonUtil.compress(messageString));
		rec.setMessage_log(CommonUtil.createMessageBlob(portalSession, messageLogJson.toString()));
		rec.setLast_edited_by(rec.getInstn_id()+Constants.HYPHEN+rec.getUser_id());
		rec.setLast_edited_at(date);
		rec.setMod_count(rec.getMod_count()+1);

		log.debug(" rec.getStatus_flg()"+rec.getStatus_flg()+"Status"+status);
		
		if (canUpdateStatus(rec.getStatus_flg(),status)){
			log.debug("Update status");
			rec.setStatus_flg(status);	
		}
		else {
			log.debug("Dont update  status");
		}
		
		if (status==BatchConstants.STATUS_POST_VALIDATE){
			rec.setValidation_summary(fetchSummary(batchIOMsg));
			if(rec.getVerify_flg()!=null) {
				if(((Long) batchIOMsg.get(RECORD_COUNT)!= (Long) batchIOMsg.get(ERROR_COUNT))){
					if(rec.getVerify_flg().equals(ActionConstants.VERIFY_STATUS_NEEDED)) {
						rec.setVerify_flg(ActionConstants.VERIFY_STATUS_PENDING);
					}
					else if(!rec.getVerify_flg().equals(ActionConstants.MAKER_STATUS_NEEDED)) {
						rec.setVerify_flg(null);						
					}
				}
				else {
					rec.setVerify_flg(null);
				}
			}
		}
		if (status==BatchConstants.STATUS_POST_EDIT){
			rec.setEdit_summary(fetchSummary(batchIOMsg));
		}
		if (status==BatchConstants.STATUS_POST_PROCESS){
			rec.setProcess_summary(fetchSummary(batchIOMsg));
		}
		
		return;
	}
	
	public void updateMaker(PortalSession portalSession,String sessionId, CommonRequestDTO ioMsg, Date date) throws ParseException, PortalException{
		
		log.debug("BRLUPD: brl update ");
		int counter = HIGH_NUMBER; 
		/* As in the first request post startup we have delay in execution, 
		 * updates fail as create as not happened*/
		BRL rec=null;
		Query query = portalSession.getCoreSession().createQuery(
				"from BRL where session_id = :session_id ");
		query.setParameter("session_id", sessionId);
		rec=(BRL) query.uniqueResult();
		while(rec ==null && counter > 0){
			rec=(BRL) query.uniqueResult();
			counter --;
		}
		portalSession.getCoreSession().refresh(rec, LockOptions.UPGRADE);
		log.debug(" BRLUPD: record found "+rec.getBatch_id());
		rec.setInstn_id(ioMsg.getInstn_id());
		rec.setUser_id(ioMsg.getUser_id());
		rec.setLast_edited_by(ioMsg.getInstn_id()+Constants.HYPHEN+ioMsg.getUser_id());
		rec.setLast_edited_at(date);
		rec.setMod_count(rec.getMod_count()+1);
		rec.setVerify_flg(ActionConstants.VERIFY_STATUS_PENDING);
		return;
	}
	private boolean canUpdateStatus(Character currStatus, Character reqStatus) {
		
		if(reqStatus==BatchConstants.STATUS_POST_VALIDATE){
			if (currStatus == BatchConstants.STATUS_POST_PROCESS){
				return false;
			}
			if (currStatus == BatchConstants.STATUS_POST_EDIT){
				return false;
			}
		}
		else if(reqStatus==BatchConstants.STATUS_POST_EDIT){
			if (currStatus == BatchConstants.STATUS_POST_PROCESS){
				return false;
			}
		}
		else if(reqStatus==BatchConstants.STATUS_POST_PROCESS){
			//final state, so no further action.
		}	
		return true;
	}

	private void updateChecker(PortalSession portalSession,String sessionId, CommonRequestDTO ioMsg,Character verifyFlg, Date date) throws ParseException, PortalException{
		portalSession.getAttributes().put(PortalSession.LOG_SESSION,sessionId);
		BRL rec=null;
		Query query = portalSession.getCoreSession().createQuery(
				"from BRL where session_id = :session_id ");
		query.setParameter("session_id", sessionId);
		rec=(BRL) query.uniqueResult();

		if (rec==null){
			return;
		}
		rec.setVerify_flg(verifyFlg);
		rec.setChecked_by_instn(ioMsg.getInstn_id());
		rec.setChecked_by(ioMsg.getUser_id());
		rec.setLast_edited_by(rec.getInstn_id()+Constants.HYPHEN+rec.getUser_id());
		rec.setLast_edited_at(date);
		rec.setMod_count(rec.getMod_count()+1);
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,rec,Constants.MODIFY);
	
		return;
	}
	public void verify(PortalSession portalSession, String sessionId,CommonRequestDTO ioMsg, Date date) throws ParseException, PortalException{
		this.updateChecker(portalSession, sessionId,ioMsg, ActionConstants.VERIFY_STATUS_VERIFIED, date);
		return;
	}
	public void reject(PortalSession portalSession, String sessionId,CommonRequestDTO ioMsg, Date date) throws ParseException, PortalException{
		this.updateChecker(portalSession, sessionId,ioMsg, ActionConstants.VERIFY_STATUS_REJECTED, date);
		return;
	}
	
}
