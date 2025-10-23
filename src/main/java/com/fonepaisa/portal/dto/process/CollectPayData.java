package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class CollectPayData extends BatchProcessRecordDTO {
	private String srl_num;
	private String payer_name;
	private String payer_mobile;
	private String email_id;
	private Double amount;
	private String remarks;
	private String agent_mobile;
	private String consumer_reference;
	private String expiry_date;
	private String invoice_id;
	private String addnl_dtl1;
	private String addnl_dtl2;
	private String addnl_dtl3;
	private String payment_reference;
	private String payment_url;
	
	public CollectPayData() {
		super();
		srl_num="";
		payer_name="";
		payer_mobile="";
		email_id="";
		amount=0.0;
		remarks="";
		agent_mobile="";
		consumer_reference="";
		expiry_date="";
		invoice_id="";
		addnl_dtl1="";
		addnl_dtl2="";
		addnl_dtl3="";
		payment_reference="";
		payment_url="";
	}
	
	public String getPayer_name() {
		return payer_name;
	}
	public void setPayer_name(String payer_name) {
		this.payer_name = payer_name;
	}
	public String getPayer_mobile() {
		return payer_mobile;
	}
	public void setPayer_mobile(String payer_mobile) {
		this.payer_mobile = payer_mobile;
	}
	public String getEmail_id() {
		return email_id;
	}
	public void setEmail_id(String email_id) {
		this.email_id = email_id;
	}
	public Double getAmount() {
		return amount;
	}
	public void setAmount(Double amount) {
		this.amount = amount;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getAgent_mobile() {
		return agent_mobile;
	}
	public void setAgent_mobile(String agent_mobile) {
		this.agent_mobile = agent_mobile;
	}
	public String getConsumer_reference() {
		return consumer_reference;
	}
	public void setConsumer_reference(String consumer_reference) {
		this.consumer_reference = consumer_reference;
	}
	public String getExpiry_date() {
		return expiry_date;
	}
	public void setExpiry_date(String expiry_date) {
		this.expiry_date = expiry_date;
	}
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}
	public String getAddnl_dtl1() {
		return addnl_dtl1;
	}
	public void setAddnl_dtl1(String addnl_dtl1) {
		this.addnl_dtl1 = addnl_dtl1;
	}
	public String getAddnl_dtl2() {
		return addnl_dtl2;
	}
	public void setAddnl_dtl2(String addnl_dtl2) {
		this.addnl_dtl2 = addnl_dtl2;
	}
	public String getAddnl_dtl3() {
		return addnl_dtl3;
	}
	public void setAddnl_dtl3(String addnl_dtl3) {
		this.addnl_dtl3 = addnl_dtl3;
	}

	public String getSrl_num() {
		return srl_num;
	}

	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}

	public String getPayment_reference() {
		return payment_reference;
	}

	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}

	public String getPayment_url() {
		return payment_url;
	}

	public void setPayment_url(String payment_url) {
		this.payment_url = payment_url;
	}
}
