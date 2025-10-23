package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;
import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.Constants;

@Component
public class CashoutGroupNotifyData {
	private String acct_name;
	private String acct_number;
	private String ifsc_code;
	private BigDecimal total_amount;
	private BigDecimal total_fee;
	private BigDecimal total_debit_amt;
	private String transfer_type;
	private String mobile_no;
	private String email;
	private String payment_reference_list;
	private String remarks;
	private String req_id_list;
	private String merch_id;
	private String merch_name;
	private String batch_id;
	private String utr_number;
	private String bank_ref;
	private String bank_resp_msg;
	private String notif_flg;
	private String status;
	private String resp_code;
	private String resp_msg;
	private String invoice_date;
	private ArrayList<CashoutPrtNotifyData> requests;
	public CashoutGroupNotifyData() {
		acct_name = "";
		acct_number = "";
		ifsc_code = "";
		total_amount = new BigDecimal(0.0);
		total_fee = new BigDecimal(0.0);
		total_debit_amt = new BigDecimal(0.0); 
		transfer_type = "";
		mobile_no = "";
		email = "";
		payment_reference_list = "";
		remarks = "";
		req_id_list ="";
		merch_id = "";
		merch_name = "";
		batch_id = "";
		utr_number = "";
		bank_ref = "";
		bank_resp_msg = "";
		notif_flg = Constants.NO;
		status = "";
		resp_code = "";
		resp_msg = "";
		invoice_date = "";
		requests = new ArrayList<CashoutPrtNotifyData>();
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
	public BigDecimal getTotal_amount() {
		return total_amount;
	}
	public void setTotal_amount(BigDecimal total_amount) {
		this.total_amount = total_amount;
	}
	public BigDecimal getTotal_fee() {
		return total_fee;
	}
	public void setTotal_fee(BigDecimal total_fee) {
		this.total_fee = total_fee;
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
	public String getPayment_reference_list() {
		return payment_reference_list;
	}
	public void setPayment_reference_list(String payment_reference_list) {
		this.payment_reference_list = payment_reference_list;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getReq_id_list() {
		return req_id_list;
	}
	public void setReq_id_list(String req_id_list) {
		this.req_id_list = req_id_list;
	}
	public String getMerch_id() {
		return merch_id;
	}
	public void setMerch_id(String merch_id) {
		this.merch_id = merch_id;
	}
	public String getMerch_name() {
		return merch_name;
	}
	public void setMerch_name(String merch_name) {
		this.merch_name = merch_name;
	}
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	public String getUtr_number() {
		return utr_number;
	}
	public void setUtr_number(String utr_number) {
		this.utr_number = utr_number;
	}
	public String getBank_ref() {
		return bank_ref;
	}
	public void setBank_ref(String bank_ref) {
		this.bank_ref = bank_ref;
	}
	public String getBank_resp_msg() {
		return bank_resp_msg;
	}
	public void setBank_resp_msg(String bank_resp_msg) {
		this.bank_resp_msg = bank_resp_msg;
	}
	public String getNotif_flg() {
		return notif_flg;
	}
	public void setNotif_flg(String notif_flg) {
		this.notif_flg = notif_flg;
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
	public ArrayList<CashoutPrtNotifyData> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<CashoutPrtNotifyData> requests) {
		this.requests = requests;
	}
	
	
	
}
