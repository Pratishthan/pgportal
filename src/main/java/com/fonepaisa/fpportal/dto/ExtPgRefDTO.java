package com.fonepaisa.fpportal.dto;

import java.math.BigDecimal;
import java.util.HashMap;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("extPgRefDTO")
public class ExtPgRefDTO implements HeaderFilterInterface {
	private String ver;
	private String msgVer;
	private String instnId;
	private String deviceId;
	private String userId;
	private String fmtUserId;
	private String token;
	private String sessionId;
	private String responseMsg;
	private String ResponseCode;
	private String reference;
	private String instrument_detail;
	private String instrument_type;
	private BigDecimal total;
	private HashMap<String,String> responseData; 
	public HashMap<String, String> getResponseData() {
		return responseData;
	}
	public void setResponseData(HashMap<String, String> responseData) {
		this.responseData = responseData;
	}
	public BigDecimal getTotal() {
		return total;
	}
	public void setTotal(BigDecimal total) {
		this.total = total;
	}
	public String getReference() {
		return reference;
	}
	public void setReference(String reference) {
		this.reference = reference;
	}
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
	}
	public String getMsgVer() {
		return msgVer;
	}
	public void setMsgVer(String msgVer) {
		this.msgVer = msgVer;
	}
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getDeviceId() {
		return deviceId;
	}
	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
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
	public String getResponseMsg() {
		return responseMsg;
	}
	public void setResponseMsg(String responseMsg) {
		this.responseMsg = responseMsg;
	}
	public String getResponseCode() {
		return ResponseCode;
	}
	public void setResponseCode(String responseCode) {
		ResponseCode = responseCode;
	}
	public String getSessionId() {
		return sessionId;
	}
	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}
	
	public String getInstrument_detail() {
		return instrument_detail;
	}
	public void setInstrument_detail(String instrument_detail) {
		this.instrument_detail = instrument_detail;
	}
	
	public String getInstrument_type() {
		return instrument_type;
	}
	public void setInstrument_type(String instrument_type) {
		this.instrument_type = instrument_type;
	}
	
	@Override
	public String toString() {
		return "ExtPgRefDTO [ver=" + ver + ", msgVer=" + msgVer + ", instnId="
				+ instnId + ", deviceId=" + deviceId + ", userId=" + userId
				+ ", fmtUserId=" + fmtUserId + ", token=" + token
				+ ", sessionId=" + sessionId + ", responseMsg=" + responseMsg
				+ ", ResponseCode=" + ResponseCode + ", reference=" + reference
				+ ", instrument_detail=" + instrument_detail
				+ ", instrument_type=" + instrument_type + ", total=" + total
				+ ", responseData=" + responseData + "]";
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
		ExtPgRefDTO process = (ExtPgRefDTO)dto;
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
