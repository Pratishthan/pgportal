package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;
import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
@Component
public class CashoutGroupedRecordDTO extends BatchProcessRecordDTO {
	private String acct_name;
	private String acct_number;
	private String ifsc_code;
	private String bene_id;
	@JsonIgnore
	private ArrayList<CashoutProcessRecordDTO> requests;
	@JsonIgnore
	private BigDecimal total_amount;
	@JsonIgnore
	private BigDecimal total_fee;
	@JsonIgnore
	private BigDecimal total_debit_amt;
	private String status;
	private String transfer_type;
	private String mobile_no;
	private String email;
	private String payment_reference;
	private String utr_num;
	private String srl_num;
	public CashoutGroupedRecordDTO() {
		super();
		acct_name = "";
		acct_number = "";
		ifsc_code = "";
		bene_id = "";
		requests = new ArrayList<CashoutProcessRecordDTO>();
		total_amount = new BigDecimal(0.0);
		total_fee = new BigDecimal(0.0);
		total_debit_amt = new BigDecimal(0.0); 
		status = "";
		transfer_type = "";
		mobile_no = "";
		email = "";
		payment_reference = "";
		utr_num = "";
		srl_num ="";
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
	public String getBene_id() {
		return bene_id;
	}
	public void setBene_id(String bene_id) {
		this.bene_id = bene_id;
	}
	public ArrayList<CashoutProcessRecordDTO> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<CashoutProcessRecordDTO> requests) {
		this.requests = requests;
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
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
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
	public String getUtr_num() {
		return utr_num;
	}
	public void setUtr_num(String utr_num) {
		this.utr_num = utr_num;
	}
	public String getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}

	
	
	
}
