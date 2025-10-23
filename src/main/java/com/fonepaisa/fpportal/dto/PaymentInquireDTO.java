package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

public class PaymentInquireDTO {
	private String ver;
	private String id;
	private String merchant_id;
	private String invoice;
	private String device_id;
	private String device_type;
	private char status;
	private String payment_reference;
	private String payment_rev_reference;
	private double invoice_amt ;
	private double fee;
	private String sign;
	private double amount;
	private String addnl_detail;
	private String error;
	private String error_msg;
	private ArrayList<PaymentDetail> payment_details;
	private String payment_date;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getInvoice() {
		return invoice;
	}
	public void setInvoice(String invoice) {
		this.invoice = invoice;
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
	public char getStatus() {
		return status;
	}
	public void setStatus(char status) {
		this.status = status;
	}
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public double getInvoice_amt() {
		return invoice_amt;
	}
	public void setInvoice_amt(double invoice_amt) {
		this.invoice_amt = invoice_amt;
	}
	public double getFee() {
		return fee;
	}
	public void setFee(double fee) {
		this.fee = fee;
	}
	public String getSign() {
		return sign;
	}
	public void setSign(String sign) {
		this.sign = sign;
	}
	public double getAmount() {
		return amount;
	}
	public void setAmount(double amount) {
		this.amount = amount;
	}
	public String getAddnl_detail() {
		return addnl_detail;
	}
	public void setAddnl_detail(String addnl_detail) {
		this.addnl_detail = addnl_detail;
	}
	public String getError() {
		return error;
	}
	public void setError(String error) {
		this.error = error;
	}
	public String getError_msg() {
		return error_msg;
	}
	public void setError_msg(String error_msg) {
		this.error_msg = error_msg;
	}
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
	}
	public String getPayment_rev_reference() {
		return payment_rev_reference;
	}
	public void setPayment_rev_reference(String payment_rev_reference) {
		this.payment_rev_reference = payment_rev_reference;
	}
	
	public ArrayList<PaymentDetail> getPayment_details() {
		return payment_details;
	}
	public void setPayment_details(ArrayList<PaymentDetail> payment_details) {
		this.payment_details = payment_details;
	}
	public String getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(String payment_date) {
		this.payment_date = payment_date;
	}
}
