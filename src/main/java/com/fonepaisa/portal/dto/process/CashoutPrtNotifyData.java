package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

@Component
public class CashoutPrtNotifyData  {
	private String request_id;
	private String acct_name;
	private String acct_number;
	private String ifsc_code;
	private BigDecimal amount;
	private BigDecimal fee;
	private BigDecimal total_debit_amt;
	private String transfer_type;
	private String mobile_no;
	private String email;
	private String payment_reference;
	private String srl_num;
	private String remarks;
	private String merch_id;
	private String batch_id;
	private String status;
	private String resp_code;
	private String resp_msg;
	private String invoice_date;
	private String addnl_info;
	public CashoutPrtNotifyData() {
		request_id = "";
		acct_name = "";
		acct_number = "";
		ifsc_code = "";
		amount = new BigDecimal(0.0);
		fee = new BigDecimal(0.0);
		total_debit_amt = new BigDecimal(0.0); 
		transfer_type = "";
		mobile_no = "";
		email = "";
		payment_reference = "";
		srl_num ="";
		remarks = "";
		merch_id="";
		batch_id ="";
		status = "";
		resp_code = "";
		resp_msg = "";
		invoice_date = "";
		addnl_info = "";
	}
	public String getRequest_id() {
		return request_id;
	}
	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}
	public String getAcct_name() {
		return acct_name;
	}
	public void setAcct_name(String acct_name) {
		this.acct_name = acct_name;
	}
	public String getAcct_number() {
		return acct_number;
	}
	public void setAcct_number(String acct_number) {
		this.acct_number = acct_number;
	}
	public String getIfsc_code() {
		return ifsc_code;
	}
	public void setIfsc_code(String ifsc_code) {
		this.ifsc_code = ifsc_code;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public BigDecimal getFee() {
		return fee;
	}
	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}
	public BigDecimal getTotal_debit_amt() {
		return total_debit_amt;
	}
	public void setTotal_debit_amt(BigDecimal total_debit_amt) {
		this.total_debit_amt = total_debit_amt;
	}
	public String getTransfer_type() {
		return transfer_type;
	}
	public void setTransfer_type(String transfer_type) {
		this.transfer_type = transfer_type;
	}
	public String getMobile_no() {
		return mobile_no;
	}
	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getMerch_id() {
		return merch_id;
	}
	public void setMerch_id(String merch_id) {
		this.merch_id = merch_id;
	}
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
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
	public String getInvoice_date() {
		return invoice_date;
	}
	public void setInvoice_date(String invoice_date) {
		this.invoice_date = invoice_date;
	}
	public String getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}
	
	
}
