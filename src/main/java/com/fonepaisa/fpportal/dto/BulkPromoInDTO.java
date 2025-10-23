package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("bulkPromoInDTO")
public class BulkPromoInDTO implements HeaderFilterInterface {
	private String eventKey;
	private String eventId;
	private String token;
	private String deviceType;
	private String instnId;
	private String tranDateLL;
	private String tranDateUL;
	private String eventType;
	private String userId;
	private String developerId;
	private double userCreditsLL = 0.0;
	private double userCreditsUL = 99999999.0;
	private String referType;
	private String processedStatus; //TODO remove this variable and its dependencies
	private int totalRecords = 0;
	private int successRecords = 0;
	private int errorRecords = 0;
	
	public String getEventKey() {
		return eventKey;
	}
	public void setEventKey(String eventKey) {
		this.eventKey = eventKey;
	}
	public String getEventId() {
		return eventId;
	}
	public void setEventId(String eventId) {
		this.eventId = eventId;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getDeviceType() {
		return deviceType;
	}
	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
	}
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getTranDateLL() {
		return tranDateLL;
	}
	public void setTranDateLL(String tranDateLL) {
		this.tranDateLL = tranDateLL;
	}
	public String getTranDateUL() {
		return tranDateUL;
	}
	public void setTranDateUL(String tranDateUL) {
		this.tranDateUL = tranDateUL;
	}
	public String getEventType() {
		return eventType;
	}
	public void setEventType(String eventType) {
		this.eventType = eventType;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public double getUserCreditsLL() {
		return userCreditsLL;
	}
	public void setUserCreditsLL(double userCreditsLL) {
		this.userCreditsLL = userCreditsLL;
	}
	public double getUserCreditsUL() {
		return userCreditsUL;
	}
	public void setUserCreditsUL(double userCreditsUL) {
		this.userCreditsUL = userCreditsUL;
	}
	public String getReferType() {
		return referType;
	}
	public void setReferType(String referType) {
		this.referType = referType;
	}
	public String getProcessedStatus() {
		return processedStatus;
	}
	public void setProcessedStatus(String processedStatus) {
		this.processedStatus = processedStatus;
	}
	public String getDeveloperId() {
		return developerId;
	}
	public void setDeveloperId(String developerId) {
		this.developerId = developerId;
	}
	
	public int getTotalRecords() {
		return totalRecords;
	}
	public void setTotalRecords(int totalRecords) {
		this.totalRecords = totalRecords;
	}
	public int getSuccessRecords() {
		return successRecords;
	}
	public void setSuccessRecords(int successRecords) {
		this.successRecords = successRecords;
	}
	
	public int getErrorRecords() {
		return errorRecords;
	}
	public void setErrorRecords(int errorRecords) {
		this.errorRecords = errorRecords;
	}
	@Override
	public String toString() {
		return "BulkPromoInDTO [eventKey=" + eventKey + ", eventId=" + eventId
				+ ", token=" + token + ", deviceType=" + deviceType
				+ ", instnId=" + instnId + ", tranDateLL=" + tranDateLL
				+ ", tranDateUL=" + tranDateUL + ", eventType=" + eventType
				+ ", userId=" + userId + ", developerId=" + developerId
				+ ", userCreditsLL=" + userCreditsLL + ", userCreditsUL="
				+ userCreditsUL + ", referType=" + referType
				+ ", processedStatus=" + processedStatus + "]";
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
		BulkPromoInDTO process = (BulkPromoInDTO)dto;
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
				break;
			default:
				;
			}
		}
		return process;
	}
	
}