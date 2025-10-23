package com.fonepaisa.fpportal.dto;


import org.springframework.stereotype.Service;


@Service("UpdateFeeReqDataDTO")
public class UpdateFeeReqDataDTO{
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String device_id;
	private String device_type;
	private String token;
	private String msg_hash;
	private String merchant_id;
	private String status;
	private String status_msg;
	private String pay_ref;
	private String pay_mode;
    private String  respCode;
	private String  respMsg;
	
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
	}
	public String getDevice_type() {
		return device_type;
	}
	public void setDevice_type(String device_type) {
		this.device_type = device_type;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getMsg_hash() {
		return msg_hash;
	}
	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getStatus_msg() {
		return status_msg;
	}
	public void setStatus_msg(String status_msg) {
		this.status_msg = status_msg;
	}
	public String getPay_ref() {
		return pay_ref;
	}
	public void setPay_ref(String pay_ref) {
		this.pay_ref = pay_ref;
	}
	public String getPay_mode() {
		return pay_mode;
	}
	public void setPay_mode(String pay_mode) {
		this.pay_mode = pay_mode;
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
	@Override
	public String toString() {
		return "UpdateFeeReqDataDTO [instn_id=" + instn_id + ", user_id="
				+ user_id + ", fmt_user_id=" + fmt_user_id + ", device_id="
				+ device_id + ", device_type=" + device_type + ", token="
				+ token + ", msg_hash=" + msg_hash + ", merchant_id="
				+ merchant_id + ", status=" + status + ", status_msg="
				+ status_msg + ", pay_ref=" + pay_ref + ", pay_mode="
				+ pay_mode + ", respCode=" + respCode + ", respMsg=" + respMsg
				+ "]";
	}
	
	
	
}
