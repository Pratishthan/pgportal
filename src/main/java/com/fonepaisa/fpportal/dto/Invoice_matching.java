package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

public class Invoice_matching {
	private String balance;
	private String sum_matched;
	private String mobile_no;
	private String instn_id;
	private ArrayList<Invoice_match_list> invoices_to_be_matched;
	private String resp_code;
	private String resp_msg;
	
	public String getBalance() {
		return balance;
	}
	public void setBalance(String balance) {
		this.balance = balance;
	}
	public String getSum_matched() {
		return sum_matched;
	}
	public void setSum_matched(String sum_matched) {
		this.sum_matched = sum_matched;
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
	public ArrayList<Invoice_match_list> getInvoices_to_be_matched() {
		return invoices_to_be_matched;
	}
	public void setInvoices_to_be_matched(
			ArrayList<Invoice_match_list> invoices_to_be_matched) {
		this.invoices_to_be_matched = invoices_to_be_matched;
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
		return "Invoice_matching [balance=" + balance + ", sum_matched="
				+ sum_matched + ", mobile_no=" + mobile_no + ", instn_id="
				+ instn_id + ", invoices_to_be_matched="
				+ invoices_to_be_matched + ", resp_code=" + resp_code
				+ ", resp_msg=" + resp_msg + "]";
	}
	
	
}
