package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("BulkCreateUsersDTO")
public class BulkCreateUsersDTO implements HeaderFilterInterface {
	private String eventKey;
	private String eventId;
	private String token;
	private String deviceType;
	private String instnId;
	private String tranDateLL;
	private String tranDateUL;
	private String userId;
	private int totalRecords = 0;
	private int successRecords = 0;
	private int errorRecords = 0;
	private Long file_ser_no ;
	private String respCode;
	private String respMsg;
	private String act_usr;
	private String add_wallet;
	private String add_tag;
	private String generate_otp_TBC;
	
	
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

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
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

	public Long getFile_ser_no() {
		return file_ser_no;
	}

	public void setFile_ser_no(Long file_ser_no) {
		this.file_ser_no = file_ser_no;
	}

	public String getRespCode() {
		return respCode;
	}

	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}

	public String getRespMsg() {
		return respMsg;
	}

	public void setRespMsg(String respMsg) {
		this.respMsg = respMsg;
	}

	public String getAct_usr() {
		return act_usr;
	}

	public void setAct_usr(String act_usr) {
		this.act_usr = act_usr;
	}

	public String getAdd_wallet() {
		return add_wallet;
	}

	public void setAdd_wallet(String add_wallet) {
		this.add_wallet = add_wallet;
	}

	public String getAdd_tag() {
		return add_tag;
	}

	public void setAdd_tag(String add_tag) {
		this.add_tag = add_tag;
	}

	public String getGenerate_otp_TBC() {
		return generate_otp_TBC;
	}

	public void setGenerate_otp_TBC(String generate_otp_TBC) {
		this.generate_otp_TBC = generate_otp_TBC;
	}

	
	@Override
	public String toString() {
		return "BulkCreateUsersDTO [eventKey=" + eventKey + ", eventId=" + eventId + ", token=" + token
				+ ", deviceType=" + deviceType + ", instnId=" + instnId + ", tranDateLL=" + tranDateLL + ", tranDateUL="
				+ tranDateUL + ", userId=" + userId + ", totalRecords=" + totalRecords + ", successRecords="
				+ successRecords + ", errorRecords=" + errorRecords + ", file_ser_no=" + file_ser_no + ", respCode="
				+ respCode + ", respMsg=" + respMsg + ", act_usr=" + act_usr + ", add_wallet=" + add_wallet
				+ ", add_tag=" + add_tag + ", generate_otp_TBC=" + generate_otp_TBC + "]";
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
		BulkCreateUsersDTO process = (BulkCreateUsersDTO)dto;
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