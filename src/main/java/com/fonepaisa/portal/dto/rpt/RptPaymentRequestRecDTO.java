package com.fonepaisa.portal.dto.rpt;

import java.io.Serializable;
import java.sql.Blob;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fonepaisa.portal.dto.InquireResultRecDTO;

public class RptPaymentRequestRecDTO extends InquireResultRecDTO implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 6645509563242911820L;
	private String status_date;
	private String invoice_id;
	private String invoice_date;
	private double invoice_amt;
	private String payment_ref;
	private String store_id;
	private String user_id;
	private String consumer_id;
	private String fund_src;
	private String addnl_data;
	private String notes;
	private String short_session;
	@JsonIgnore
	private String originatingMsg;
	public RptPaymentRequestRecDTO(){
		status_date="";
		invoice_id="";
		invoice_date="";
		invoice_amt=0.00;
		payment_ref="";
		store_id="";
		user_id="";
		consumer_id="";
		fund_src="";
		addnl_data="";
		notes="";
		short_session="";
		originatingMsg="";
			
	}
	public String getStatus_date() {
		return status_date;
	}
	public void setStatus_date(String status_date) {
		this.status_date = status_date;
	}
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}
	public String getInvoice_date() {
		return invoice_date;
	}
	public void setInvoice_date(String invoice_date) {
		this.invoice_date = invoice_date;
	}
	public double getInvoice_amt() {
		return invoice_amt;
	}
	public void setInvoice_amt(double invoice_amt) {
		this.invoice_amt = invoice_amt;
	}
	public String getPayment_ref() {
		return payment_ref;
	}
	public void setPayment_ref(String payment_ref) {
		this.payment_ref = payment_ref;
	}
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getConsumer_id() {
		return consumer_id;
	}
	public void setConsumer_id(String consumer_id) {
		this.consumer_id = consumer_id;
	}
	public String getFund_src() {
		return fund_src;
	}
	public void setFund_src(String fund_src) {
		this.fund_src = fund_src;
	}
	public String getAddnl_data() {
		return addnl_data;
	}
	public void setAddnl_data(String addnl_data) {
		this.addnl_data = addnl_data;
	}
	public String getNotes() {
		return notes;
	}
	public void setNotes(String notes) {
		this.notes = notes;
	}
	public String getShort_session() {
		return short_session;
	}
	public void setShort_session(String short_session) {
		this.short_session = short_session;
	}
	public String getOriginatingMsg() {
		return originatingMsg;
	}
	public void setOriginatingMsg(String originatingMsg) {
		this.originatingMsg = originatingMsg;
	}
	
}
