package com.fonepaisa.fpportal.dto;


public class CommonDTO {
	private String ver;
	private String msg_ver;
	private String id;
	private String sign;
	private String instn_id;
	private String device_id;
	private String device_type;
	private String user_id;
	private String fmt_user_id;
	private String token;
	private String merchant_id;
	private String resp_code;
	private String resp_msg;
	
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
	}
	public String getMsg_ver() {
		return msg_ver;
	}
	public void setMsg_ver(String msg_ver) {
		this.msg_ver = msg_ver;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getSign() {
		return sign;
	}
	public void setSign(String sign) {
		this.sign = sign;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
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
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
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
	@Override
	public String toString() {
		return "CommonDTO [ver=" + ver + ", msg_ver=" + msg_ver + ", id=" + id
				+ ", sign=" + sign + ", instn_id=" + instn_id + ", device_id="
				+ device_id + ", device_type=" + device_type + ", user_id="
				+ user_id + ", fmt_user_id=" + fmt_user_id + ", token=" + token
				+ ", merchant_id=" + merchant_id + ", resp_code=" + resp_code
				+ ", resp_msg=" + resp_msg + "]";
	}
}
