package com.fonepaisa.fpportal.dto;

public class LateFeeUpdateDTO {
	
	private String userId;
	private String token;
	private String instnId;
	private String exp_date;
	private String mer_incl_list;
	private String mer_excl_list;
	private String pay_ref;
	private String resp_code;
	private String resp_msg;
	
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getExp_date() {
		return exp_date;
	}
	public void setExp_date(String exp_date) {
		this.exp_date = exp_date;
	}
	public String getMer_incl_list() {
		return mer_incl_list;
	}
	public void setMer_incl_list(String mer_incl_list) {
		this.mer_incl_list = mer_incl_list;
	}
	public String getMer_excl_list() {
		return mer_excl_list;
	}
	public void setMer_excl_list(String mer_excl_list) {
		this.mer_excl_list = mer_excl_list;
	}
	public String getPay_ref() {
		return pay_ref;
	}
	public void setPay_ref(String pay_ref) {
		this.pay_ref = pay_ref;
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
	
}
