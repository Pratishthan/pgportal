package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class CapturePayData extends BatchProcessRecordDTO {
	private String invoice_id;
	private String pymt_mode;
	private String pymt_addnl_info;
	private Double amount;
	private String consumer_reference;
	private String remarks;
	private String instn_id;
	private String payment_reference;
	
	public CapturePayData() {
		super();
		pymt_mode = "";
		pymt_addnl_info = "";
		amount = 0.0;
		consumer_reference = "";
		remarks = "";
		instn_id = "";
		invoice_id = "";
		payment_reference = "";
	}

	public String getPymt_mode() {
		return pymt_mode;
	}

	public void setPymt_mode(String pymt_mode) {
		this.pymt_mode = pymt_mode;
	}

	public String getPymt_addnl_info() {
		return pymt_addnl_info;
	}

	public void setPymt_addnl_info(String pymt_addnl_info) {
		this.pymt_addnl_info = pymt_addnl_info;
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public String getConsumer_reference() {
		return consumer_reference;
	}

	public void setConsumer_reference(String consumer_reference) {
		this.consumer_reference = consumer_reference;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getInstn_id() {
		return instn_id;
	}

	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}

	public String getInvoice_id() {
		return invoice_id;
	}

	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}

	public String getPayment_reference() {
		return payment_reference;
	}

	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
}
