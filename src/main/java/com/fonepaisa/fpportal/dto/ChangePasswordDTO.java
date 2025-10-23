package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("changePasswordDTO")
public class ChangePasswordDTO implements HeaderFilterInterface {
	private String userId;
	private String instnId;
	private String token;
	private String deviceType;
	private String fmtUserId;
	private String currPassword;
	private String newPassword;
	private String date;
	private String time;
	private String stan;
	private String RRN;
	private String deviceId;
	private String txnType;
	private String txnSubtype;
	private String msgHash;
	private String secQn1;
	private String secAns1;
	private String secQn2;
	private String secAns2;
	private String secQn3;
	private String secAns3;
	private String responseCode;
	private String responseMessage;
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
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
	public String getFmtUserId() {
		return fmtUserId;
	}
	public void setFmtUserId(String fmtUserId) {
		this.fmtUserId = fmtUserId;
	}
	public String getCurrPassword() {
		return currPassword;
	}
	public void setCurrPassword(String currPassword) {
		this.currPassword = currPassword;
	}
	public String getNewPassword() {
		return newPassword;
	}
	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public String getTime() {
		return time;
	}
	public void setTime(String time) {
		this.time = time;
	}
	public String getStan() {
		return stan;
	}
	public void setStan(String stan) {
		this.stan = stan;
	}
	public String getRRN() {
		return RRN;
	}
	public void setRRN(String rRN) {
		RRN = rRN;
	}
	public String getDeviceId() {
		return deviceId;
	}
	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}
	public String getTxnType() {
		return txnType;
	}
	public void setTxnType(String txnType) {
		this.txnType = txnType;
	}
	public String getTxnSubtype() {
		return txnSubtype;
	}
	public void setTxnSubtype(String txnSubtype) {
		this.txnSubtype = txnSubtype;
	}
	public String getMsgHash() {
		return msgHash;
	}
	public void setMsgHash(String msgHash) {
		this.msgHash = msgHash;
	}
	public String getSecQn1() {
		return secQn1;
	}
	public void setSecQn1(String secQn1) {
		this.secQn1 = secQn1;
	}
	public String getSecAns1() {
		return secAns1;
	}
	public void setSecAns1(String secAns1) {
		this.secAns1 = secAns1;
	}
	public String getSecQn2() {
		return secQn2;
	}
	public void setSecQn2(String secQn2) {
		this.secQn2 = secQn2;
	}
	public String getSecAns2() {
		return secAns2;
	}
	public void setSecAns2(String secAns2) {
		this.secAns2 = secAns2;
	}
	public String getSecQn3() {
		return secQn3;
	}
	public void setSecQn3(String secQn3) {
		this.secQn3 = secQn3;
	}
	public String getSecAns3() {
		return secAns3;
	}
	public void setSecAns3(String secAns3) {
		this.secAns3 = secAns3;
	}
	public String getResponseCode() {
		return responseCode;
	}
	public void setResponseCode(String responseCode) {
		this.responseCode = responseCode;
	}
	public String getResponseMessage() {
		return responseMessage;
	}
	public void setResponseMessage(String responseMessage) {
		this.responseMessage = responseMessage;
	}
	@Override
	public String toString() {
		return "ChangePasswordDTO [userId=" + userId + ", instnId=" + instnId
				+ ", token=" + token + ", deviceType=" + deviceType
				+ ", fmtUserId=" + fmtUserId + ", currPassword=" + currPassword
				+ ", newPassword=" + newPassword + ", date=" + date + ", time="
				+ time + ", stan=" + stan + ", RRN=" + RRN + ", deviceId="
				+ deviceId + ", txnType=" + txnType + ", txnSubtype="
				+ txnSubtype + ", msgHash=" + msgHash + ", secQn1=" + secQn1
				+ ", secAns1=" + secAns1 + ", secQn2=" + secQn2 + ", secAns2="
				+ secAns2 + ", secQn3=" + secQn3 + ", secAns3=" + secAns3
				+ ", responseCode=" + responseCode + ", responseMessage="
				+ responseMessage + "]";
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
		ChangePasswordDTO process = (ChangePasswordDTO)dto;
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