package com.fonepaisa.portal.aatma.vo;

import org.springframework.stereotype.Component;
import com.fonepaisa.portal.common.CommonUtil;
@Component
public class AuthorizeMessageVO {
	private String instnId;
	private String userId;
	private String fmtUserId;
	private String deviceType;
	private String deviceId;
	private String token;
	private String msgHash;
	private String hashInput;
	
	@Override
	public String toString() {
		return "AuthorizeMessageVO [instnId=" + instnId + ", userId=" + userId
				+ ", fmtUserId=" + fmtUserId + ", deviceType=" + deviceType
				+ ", deviceId=" + deviceId + ", token=" + token + ", msgHash="
				+ msgHash + ", hashInput=" + hashInput + "]";
	}
	public String getInstnId(){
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
	public String getDeviceType() {
		return deviceType;
	}
	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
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
	public String getMsgHash() {
		return msgHash;
	}
	public void setMsgHash(String msgHash) {
		this.msgHash = msgHash;
	}
	public String getHashInput() {
		return hashInput;
	}
	public void setHashInput(String hashInput) {
		this.hashInput = hashInput;
	}
	public String getFmtUserId() {
		return fmtUserId;
	}
	public void setFmtUserId(String fmtUserId) {
		this.fmtUserId = fmtUserId;
	}
	

}
