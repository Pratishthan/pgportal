package com.fonepaisa.fpportal.dto;

import java.io.Serializable;

public class WalletCashOutDTO implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 4208692722179346096L;
	private String ver;
	private String token;
	private String msg_type;
	private String date;
	private String time;
	private String msg_hash;
	private String instn_id;
	private String user_id;
	private String account_id;
	private String device_id;
	private String device_type;
	private double cashout_amt;
	private double bal;
	private String bal_ind;
	private String ref_num;
	private String fp_ref_num;
	private String resp_code;
	private String resp_msg;
	private String auth_type;
	private String auth_details;
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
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
	public String getAccount_id() {
		return account_id;
	}
	public void setAccount_id(String account_id) {
		this.account_id = account_id;
	}
	public String getResp_code() {
		return resp_code;
	}
	public void setResp_code(String resp_code) {
		this.resp_code = resp_code;
	}
	
	public double getCashout_amt() {
		return cashout_amt;
	}
	public void setCashout_amt(double cashout_amt) {
		this.cashout_amt = cashout_amt;
	}
	public String getResp_msg() {
		return resp_msg;
	}
	public void setResp_msg(String resp_msg) {
		this.resp_msg = resp_msg;
	}
	public String getMsg_type() {
		return msg_type;
	}
	public void setMsg_type(String msg_type) {
		this.msg_type = msg_type;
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
	public double getBal() {
		return bal;
	}
	public void setBal(double bal) {
		this.bal = bal;
	}
	public String getRef_num() {
		return ref_num;
	}
	public void setRef_num(String ref_num) {
		this.ref_num = ref_num;
	}
	public String getFp_ref_num() {
		return fp_ref_num;
	}
	public void setFp_ref_num(String fp_ref_num) {
		this.fp_ref_num = fp_ref_num;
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
	public String getAuth_type() {
		return auth_type;
	}
	public void setAuth_type(String auth_type) {
		this.auth_type = auth_type;
	}
	public String getAuth_details() {
		return auth_details;
	}
	public void setAuth_details(String auth_details) {
		this.auth_details = auth_details;
	}
	public String getBal_ind() {
		return bal_ind;
	}
	public void setBal_ind(String bal_ind) {
		this.bal_ind = bal_ind;
	}
}
