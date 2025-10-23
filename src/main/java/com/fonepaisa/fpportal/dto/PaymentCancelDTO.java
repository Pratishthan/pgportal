package com.fonepaisa.fpportal.dto;

public class PaymentCancelDTO {
	private String ver;
	private String id;
	private String merchant_id;
	private String invoice;
	private char status;
	private String payment_reference;
	private String payment_rev_reference;
	private String sign;
	private String addnl_detail;
	private String error;
	private String error_msg;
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
	public String getPayment_rev_reference() {
		return payment_rev_reference;
	}
	public void setPayment_rev_reference(String payment_rev_reference) {
		this.payment_rev_reference = payment_rev_reference;
	}
	public String getSign() {
		return sign;
	}
	public void setSign(String sign) {
		this.sign = sign;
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
}
