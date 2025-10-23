package com.fonepaisa.fpportal.aatma.vo;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dto.PaymentInquiryDTO;
import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("activateUserVO")
public class ActivateUserVO implements HeaderFilterInterface {
	private String stan;
	private String instnId;
	private String userId;
	private String fmtUserId;
	private String deviceType;
	private String deviceId;
	private String token;
	private String txnType;
	private String hashInput;
	private String msgHash;
	private String actInstnId;
	private String actFmtUserIds;
	private String messageOrig;
	private String responseCode;
	private String responseMsg;
	public String getStan() {
		return stan;
	}
	public void setStan(String stan) {
		this.stan = stan;
	}
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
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
	public String getDeviceId() {
		return deviceId;
	}
	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getTxnType() {
		return txnType;
	}
	public void setTxnType(String txnType) {
		this.txnType = txnType;
	}
	public String getHashInput() {
		return hashInput;
	}
	public void setHashInput(String hashInput) {
		this.hashInput = hashInput;
	}
	public String getMsgHash() {
		return msgHash;
	}
	public void setMsgHash(String msgHash) {
		this.msgHash = msgHash;
	}
	public String getActInstnId() {
		return actInstnId;
	}
	public void setActInstnId(String actInstnId) {
		this.actInstnId = actInstnId;
	}
	public String getActFmtUserIds() {
		return actFmtUserIds;
	}
	public void setActFmtUserIds(String actFmtUserIds) {
		this.actFmtUserIds = actFmtUserIds;
	}
	public String getMessageOrig() {
		return messageOrig;
	}
	public void setMessageOrig(String messageOrig) {
		this.messageOrig = messageOrig;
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
		return "ActivateUserDTO [stan=" + stan + ", instnId=" + instnId
				+ ", userId=" + userId + ", fmtUserId=" + fmtUserId
				+ ", deviceId=" + deviceId + ", token=" + token + ", txnType="
				+ txnType + ", hashInput=" + hashInput + ", msgHash=" + msgHash
				+ ", actInstnId=" + actInstnId + ", actFmtUserIds="
				+ actFmtUserIds + ", messageOrig=" + messageOrig
				+ ", responseCode=" + responseCode + ", responseMsg="
				+ responseMsg + "]";
	}
	public String getDeviceType() {
		return deviceType;
	}
	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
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
		ActivateUserVO process = (ActivateUserVO)dto;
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