package com.fonepaisa.fpportal.dto;

public class ResendMessageDTO {
	private String ver;
	private String userId;
	private String instnId;
	private String token;
	private String paymentReference;
	private char status;
	private String txnType;
	private String mobileNo;
	private String email;
	private String respCode;
	private String respMsg;
	private String resendMessageData;
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
	}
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
	public String getPaymentReference() {
		return paymentReference;
	}
	public void setPaymentReference(String paymentReference) {
		this.paymentReference = paymentReference;
	}
	public char getStatus() {
		return status;
	}
	public void setStatus(char status) {
		this.status = status;
	}
	public String getTxnType() {
		return txnType;
	}
	public void setTxnType(String txnType) {
		this.txnType = txnType;
	}
	public String getMobileNo() {
		return mobileNo;
	}
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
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
	public String getResendMessageData() {
		return resendMessageData;
	}
	public void setResendMessageData(String resendMessageData) {
		this.resendMessageData = resendMessageData;
	}
	@Override
	public String toString() {
		return "ResendMessageDTO [ver=" + ver + ", userId=" + userId
				+ ", instnId=" + instnId + ", token=" + token
				+ ", paymentReference=" + paymentReference + ", status="
				+ status + ", txnType=" + txnType + ", mobileNo=" + mobileNo
				+ ", email=" + email + ", respCode=" + respCode + ", respMsg="
				+ respMsg + ", resendMessageData=" + resendMessageData + "]";
	}
	


}
