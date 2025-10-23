package com.fonepaisa.fpportal.dto;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("merchantLoggerDTO")
public class MerchantLoggerDTO implements HeaderFilterInterface {
	private String instnId          = "";
	private String merchId          = "";
	private String fileLoc          = "";
	private String fileName         = "";
	private Timestamp uploadTime;
	private String msg_hash = "";
	private String rrn = "";
	private String date ="";
	private String auth_enabled = "";
	private String resp_code 		= "";
	private String resp_msg			= "";
	
	public String getAuthEnabled(){
		return this.auth_enabled;
	}
	public void setAuthEnabled(String auth){
		this.auth_enabled = auth;
	}
	public String getRrn(){
		return this.rrn;
	}
	public void setRrn(String rrn){
		this.rrn = rrn;
	}
	public void setDate(String date){
		this.date = date;
	}
	public void setTheDate(){
		Calendar calendar = Calendar.getInstance();
	    SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM");

	    this.date =dateFormat.format(calendar.getTime()).toString();
	}
	public String getDate(){
		return this.date;
	}
	public String getInstnId(){
		return instnId;
	}
	
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	
	public String getMsgHash(){
		return this.msg_hash;
	}
	
	public void setMsgHash(String msg_hash){
		this.msg_hash = msg_hash;
	}
	
	public String getMerchId() {
		return merchId;
	}
	
	public void setMerchId(String merchId) {
		this.merchId = merchId;
	}
	
	public String getFileLoc() {
		return fileLoc;
	}
	public void setFileLoc(String fileLoc) {
		this.fileLoc = fileLoc;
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
		return "MerchantLoggerDTO [instnId=" + instnId
				+ ", merchId=" + merchId
				+ ", fileLoc=" + fileLoc
				+ ", fileName=" + fileName
				+ ", rrn=" + rrn
				+ ", date=" + date
				+ ", uploadTime=" + uploadTime
				+ ", resp_code=" + resp_code
				+ ", resp_msg="	+ resp_msg + "]";
	}
	
	@Override
	public boolean validateHeader(HttpServletRequest request) throws PortalException {
		// TODO Auto-generated method stub
		return false;
	}
	
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		
		return (MerchantLoggerDTO)dto;
	}
	
	
}