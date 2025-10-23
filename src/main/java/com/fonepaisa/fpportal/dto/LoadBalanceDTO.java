package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

public class LoadBalanceDTO {
	private String amount;
	private String mobile_no;
	private String instn_id;
	private String resp_code;
	private String resp_msg;
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public String getMobile_no() {
		return mobile_no;
	}
	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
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
		return "LoadBalanceDTO [amount=" + amount + ", mobile_no=" + mobile_no
				+ ", instn_id=" + instn_id + ", resp_code=" + resp_code
				+ ", resp_msg=" + resp_msg + "]";
	}
	
}
