package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;


public class ReferralEarningsDTO {
	private String instnId;
	private String userId;
	private String deviceType;
	private String deviceId;
	private String token;
	private String msgHash;
	private ArrayList<Referral_credits> ReferralEarnings_list;
	private String resp_code;
	private String resp_msg;
	
	public String getMsgHash() {
		return msgHash;
	}
	public void setMsgHash(String msgHash) {
		this.msgHash = msgHash;
	}

	public ArrayList<Referral_credits> getReferralEarnings_list() {
		return ReferralEarnings_list;
	}
	public void setReferralEarnings_list(ArrayList<Referral_credits> ReferralEarnings_list) {
		this.ReferralEarnings_list = ReferralEarnings_list;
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
	@Override
	public String toString() {
		return "ReferralEarningsDTO [instnId=" + instnId + ", userId=" + userId
				+ ", deviceType=" + deviceType + ", deviceId=" + deviceId
				+ ", token=" + token + "";
	}
	
}
