package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
@Component
public class CashoutProcessRecordDTO extends BatchProcessRecordDTO {
	private String acct_name;
	private String acct_number;
	private BigDecimal amount;
	private BigDecimal fee_amount;
	private String ifsc_code;
	private String bene_id;
	private String payment_reference;
	private String request_date;
	private String request_id;
	private String srl_num;
	private Character status;
	private BigDecimal total_amount;
	private String transfer_type;
	private String utr_num;
	private String mobile_no;
	private String email;
	private String remarks;
	private String addnl_info;

	public CashoutProcessRecordDTO() {
		super();
		this.acct_name="";
		this.acct_number="";
		this.amount=new BigDecimal(0.0);
		this.fee_amount=new BigDecimal(0.0);
		this.ifsc_code="";
		this.bene_id="";
		this.payment_reference="";
		this.request_date="";
		this.request_id="";
		this.status='\0';
		this.total_amount=new BigDecimal(0.0);
		this.transfer_type="";
		this.utr_num="";
		this.srl_num="";
		this.mobile_no = "";
		this.email ="";
		this.remarks = "";
		this.addnl_info = "";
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

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public BigDecimal getFee_amount() {
		return fee_amount;
	}

	public void setFee_amount(BigDecimal fee_amount) {
		this.fee_amount = fee_amount;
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

	public String getPayment_reference() {
		return payment_reference;
	}

	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}

	public String getRequest_date() {
		return request_date;
	}

	public void setRequest_date(String request_date) {
		this.request_date = request_date;
	}

	public String getRequest_id() {
		return request_id;
	}

	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}

	public String getSrl_num() {
		return srl_num;
	}

	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}

	public Character getStatus() {
		return status;
	}

	public void setStatus(Character status) {
		this.status = status;
	}

	public BigDecimal getTotal_amount() {
		return total_amount;
	}

	public void setTotal_amount(BigDecimal total_amount) {
		this.total_amount = total_amount;
	}

	public String getTransfer_type() {
		return transfer_type;
	}

	public void setTransfer_type(String transfer_type) {
		this.transfer_type = transfer_type;
	}

	public String getUtr_num() {
		return utr_num;
	}

	public void setUtr_num(String utr_num) {
		this.utr_num = utr_num;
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

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getAddnl_info() {
		return addnl_info;
	}

	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}

	
}
