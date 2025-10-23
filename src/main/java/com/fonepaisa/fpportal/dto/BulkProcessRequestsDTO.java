package com.fonepaisa.fpportal.dto;



import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("BulkProcessRequestsDTO")
public class BulkProcessRequestsDTO implements HeaderFilterInterface {
	private String instnId          = "";
	private String id		        = "";
	private String userId           = "";
	private String fmtUserId        = "";
	private String token            = "";
	private String deviceId         = "";
	private String deviceType       = "";
	private String eventId          = "";
	private String serNo         	= "";
	private String proc_id          = "";
	private String sign		        = "";
	private int totalRecords		=0;
	private int invalidInvoice		=0;
	private int successRecords		=0;
	private String resp_code 		="";
	private String resp_msg			="";
	

	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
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
	public String getDeviceId() {
		return deviceId;
	}
	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}
	public String getDeviceType() {
		return deviceType;
	}
	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
	}
	public String getEventId() {
		return eventId;
	}
	public void setEventId(String eventId) {
		this.eventId = eventId;
	}
	public String getSerNo() {
		return serNo;
	}
	public void setSerNo(String serNo) {
		this.serNo = serNo;
	}
	public String getProc_id() {
		return proc_id;
	}
	public void setProc_id(String proc_id) {
		this.proc_id = proc_id;
	}
	public String getSign() {
		return sign;
	}
	public void setSign(String sign) {
		this.sign = sign;
	}
	public int getTotalRecords() {
		return totalRecords;
	}
	public void setTotalRecords(int totalRecords) {
		this.totalRecords = totalRecords;
	}
	public int getInvalidInvoice() {
		return invalidInvoice;
	}
	public void setInvalidInvoice(int invalidInvoice) {
		this.invalidInvoice = invalidInvoice;
	}
	public int getSuccessRecords() {
		return successRecords;
	}
	public void setSuccessRecords(int successRecords) {
		this.successRecords = successRecords;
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
		return "BulkProcessRequestsDTO [instnId=" + instnId + ", id=" + id
				+ ", userId=" + userId + ", fmtUserId=" + fmtUserId
				+ ", token=" + token + ", deviceId=" + deviceId
				+ ", deviceType=" + deviceType + ", eventId=" + eventId
				+ ", serNo=" + serNo + ", proc_id=" + proc_id + ", sign="
				+ sign + ", totalRecords=" + totalRecords + ", invalidInvoice="
				+ invalidInvoice + ", successRecords=" + successRecords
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
		BulkProcessRequestsDTO process = (BulkProcessRequestsDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.userId = cookies[i].getValue();
				break;
			case "instn_id" :
				process.instnId = cookies[i].getValue();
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