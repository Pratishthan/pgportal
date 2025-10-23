package com.fonepaisa.fpportal.dto;

import java.sql.Timestamp;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.db.merchleads.EvtToTmplt;
import com.fonepaisa.portal.db.merchleads.TemplateMasterTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("bulkUploadDTO")
public class BulkUploadDTO implements HeaderFilterInterface {
	private String instnId          = "";
	private String merchId          = "";
	private String userId           = "";
	private String fmtUserId        = "";
	private String token            = "";
	private Timestamp lastModified;
	private String eventId          = "";
	private String fileLoc          = "";
	private String tmpltId          = "";
	private String fileName         = "";
	private Timestamp uploadTime;
	private int recordCnt           = 0;
	private int successCnt          = 0;
	private int errorCnt            = 0;
	private String status           = "U";
	private String delFlag          = "N";
	private String reqType          = Constants.OLD_BULK_UPLOAD_DATA;
	private String insertType       = Constants.INSERT_INTO_TABLE;
	private String schemaName       = Constants.INSERT_INTO_MERCHLEADS;
	private Long sequence;
	private EvtToTmplt evtToTmpltLst;
	private TemplateMasterTable tmptMasterLst;
	private String resp_code 		="";
	private String resp_msg			="";
	
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getMerchId() {
		return merchId;
	}
	public void setMerchId(String merchId) {
		this.merchId = merchId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getFmtUserId() {
		return fmtUserId;
	}
	public void setFmtUserId(String fmtUserId) {
		this.fmtUserId = fmtUserId;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public Timestamp getLastModified() {
		return lastModified;
	}
	public void setLastModified(Timestamp lastModified) {
		this.lastModified = lastModified;
	}
	public String getEventId() {
		return eventId;
	}
	public void setEventId(String eventId) {
		this.eventId = eventId;
	}
	public String getFileLoc() {
		return fileLoc;
	}
	public void setFileLoc(String fileLoc) {
		this.fileLoc = fileLoc;
	}
	public String getTmpltId() {
		return tmpltId;
	}
	public void setTmpltId(String tmpltId) {
		this.tmpltId = tmpltId;
	}
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	public Timestamp getUploadTime() {
		return uploadTime;
	}
	public void setUploadTime(Timestamp uploadTime) {
		this.uploadTime = uploadTime;
	}
	public int getRecordCnt() {
		return recordCnt;
	}
	public void setRecordCnt(int recordCnt) {
		this.recordCnt = recordCnt;
	}
	public int getSuccessCnt() {
		return successCnt;
	}
	public void setSuccessCnt(int successCnt) {
		this.successCnt = successCnt;
	}
	public int getErrorCnt() {
		return errorCnt;
	}
	public void setErrorCnt(int errorCnt) {
		this.errorCnt = errorCnt;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getDelFlag() {
		return delFlag;
	}
	public void setDelFlag(String delFlag) {
		this.delFlag = delFlag;
	}
	public String getReqType() {
		return reqType;
	}
	public void setReqType(String reqType) {
		this.reqType = reqType;
	}
	public String getInsertType() {
		return insertType;
	}
	public void setInsertType(String insertType) {
		this.insertType = insertType;
	}
	public Long getSequence() {
		return sequence;
	}
	public void setSequence(Long sequence) {
		this.sequence = sequence;
	}
	public EvtToTmplt getEvtToTmpltLst() {
		return evtToTmpltLst;
	}
	public void setEvtToTmpltLst(EvtToTmplt evtToTmpltLst) {
		this.evtToTmpltLst = evtToTmpltLst;
	}
	public TemplateMasterTable getTmptMasterLst() {
		return tmptMasterLst;
	}
	public void setTmptMasterLst(TemplateMasterTable tmptMasterLst) {
		this.tmptMasterLst = tmptMasterLst;
	}
	public String getSchemaName() {
		return schemaName;
	}
	public void setSchemaName(String schemaName) {
		this.schemaName = schemaName;
	}
	public String getResp_code() {
		return resp_code;
	}
	public void setResp_code(String resp_code) {
		this.resp_code = resp_code;
	}
	public String getResp_msg() {
		return resp_msg;
	}
	public void setResp_msg(String resp_msg) {
		this.resp_msg = resp_msg;
	}
	@Override
	public String toString() {
		return "BulkUploadDTO [instnId=" + instnId + ", merchId=" + merchId
				+ ", userId=" + userId + ", fmtUserId=" + fmtUserId
				+ ", token=" + token + ", lastModified=" + lastModified
				+ ", eventId=" + eventId + ", fileLoc=" + fileLoc
				+ ", tmpltId=" + tmpltId + ", fileName=" + fileName
				+ ", uploadTime=" + uploadTime + ", recordCnt=" + recordCnt
				+ ", successCnt=" + successCnt + ", errorCnt=" + errorCnt
				+ ", status=" + status + ", delFlag=" + delFlag + ", reqType="
				+ reqType + ", insertType=" + insertType + ", schemaName="
				+ schemaName + ", sequence=" + sequence + ", evtToTmpltLst="
				+ evtToTmpltLst + ", tmptMasterLst=" + tmptMasterLst
				+ ", resp_code=" + resp_code + ", resp_msg=" + resp_msg + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		BulkUploadDTO process = (BulkUploadDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.userId = cookies[i].getValue();
				break;
			case "instn_id" :
				process.instnId = cookies[i].getValue();
				process.merchId = process.instnId;
				break;
			case "token" :
				process.token = cookies[i].getValue();
				break;
			case "fmt_user_id" :
				process.fmtUserId = cookies[i].getValue();
				break;
			default:
				;
			}
		}
		return process;
	}
	
	
}