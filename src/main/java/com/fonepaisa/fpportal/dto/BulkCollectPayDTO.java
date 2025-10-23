package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("bulkCollectPayDTO")
public class BulkCollectPayDTO implements HeaderFilterInterface {
	private String name="";
	private String token="";
	private String user_id="";
	private String deviceType="";
	private String instnId="";
	private String mobile="";
	private String dueDateLL="";
	private String dueDateUL="";
	private double amountLL;
	private double amountUL;
	private String emailId="";
	private String addnlInfo="";
	private int totalRecords=0;
	private int invalidInvoice=0;
	private int successRecords=0;
	private String responseCode="";
	private String responseMsg="";
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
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
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	public String getDueDateLL() {
		return dueDateLL;
	}
	public void setDueDateLL(String dueDateLL) {
		this.dueDateLL = dueDateLL;
	}
	public String getDueDateUL() {
		return dueDateUL;
	}
	public void setDueDateUL(String dueDateUL) {
		this.dueDateUL = dueDateUL;
	}
	public double getAmountLL() {
		return amountLL;
	}
	public void setAmountLL(double amountLL) {
		this.amountLL = amountLL;
	}
	public double getAmountUL() {
		return amountUL;
	}
	public void setAmountUL(double amountUL) {
		this.amountUL = amountUL;
	}
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	public String getAddnlInfo() {
		return addnlInfo;
	}
	public void setAddnlInfo(String addnlInfo) {
		this.addnlInfo = addnlInfo;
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
	public int getInvalidInvoice() {
		return invalidInvoice;
	}
	public void setInvalidInvoice(int invalidInvoice) {
		this.invalidInvoice = invalidInvoice;
	}
	public String getResponseCode() {
		return responseCode;
	}
	public void setResponseCode(String responseCode) {
		this.responseCode = responseCode;
	}
	public String getResponseMsg() {
		return responseMsg;
	}
	public void setResponseMsg(String responseMsg) {
		this.responseMsg = responseMsg;
	}
	@Override
	public String toString() {
		return "BulkCollectPayDTO [name=" + name + ", token=" + token
				+ ", user_id=" + user_id + ", deviceType=" + deviceType
				+ ", instnId=" + instnId + ", mobile=" + mobile
				+ ", dueDateLL=" + dueDateLL + ", dueDateUL=" + dueDateUL
				+ ", amountLL=" + amountLL + ", amountUL=" + amountUL
				+ ", emailId=" + emailId + ", addnlInfo=" + addnlInfo
				+ ", totalRecords=" + totalRecords + ", invalidInvoice="
				+ invalidInvoice + ", successRecords=" + successRecords
				+ ", responseCode=" + responseCode + ", responseMsg="
				+ responseMsg + "]";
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
		BulkCollectPayDTO process = (BulkCollectPayDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.user_id = cookies[i].getValue();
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