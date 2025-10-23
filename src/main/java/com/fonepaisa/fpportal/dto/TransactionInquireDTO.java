package com.fonepaisa.fpportal.dto;

public class TransactionInquireDTO {
	private String ver="";
	private String msg_type="";
	private String date="";
	private String time="";
	private String token="";
	private String msg_hash="";
	private String instn_id="";
	private String user_id="";
	private String ref_num="";
	private String short_fp_ref_num="";
	private String fp_ref_num="";
	private String rev_fp_ref_num="";
	private String device_id="";
	private String device_type="";
	private String resp_code="";
	private String resp_msg="";
	private char status='\0';
	private double tran_amount=0.0;
	private String tran_remark="";
	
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
	public String getMsg_type() {
		return msg_type;
	}
	public void setMsg_type(String msg_type) {
		this.msg_type = msg_type;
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
	public String getRev_fp_ref_num() {
		return rev_fp_ref_num;
	}
	public void setRev_fp_ref_num(String rev_fp_ref_num) {
		this.rev_fp_ref_num = rev_fp_ref_num;
	}
	
	public double getTran_amount() {
		return tran_amount;
	}
	public void setTran_amount(double tran_amount) {
		this.tran_amount = tran_amount;
	}
	public String getTran_remark() {
		return tran_remark;
	}
	public void setTran_remark(String tran_remark) {
		this.tran_remark = tran_remark;
	}
	public String getShort_fp_ref_num() {
		return short_fp_ref_num;
	}
	public void setShort_fp_ref_num(String short_fp_ref_num) {
		this.short_fp_ref_num = short_fp_ref_num;
	}
	public char getStatus() {
		return status;
	}
	public void setStatus(char status) {
		this.status = status;
	}
	
}
