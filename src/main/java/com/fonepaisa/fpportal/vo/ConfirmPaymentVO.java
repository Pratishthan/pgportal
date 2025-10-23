package com.fonepaisa.fpportal.vo;

public class ConfirmPaymentVO {
private String amount;
private String merchant_display;
private String invoice;
private String merchant_id;
private String payment_reference;
private String addnl_detail;
private String addnl_info;
private String paymentTypes;
private String error;
private String status;
private String payment_detail;
private String payment_type;

public String getAmount() {
	return amount;
}
public void setAmount(String amount) {
	this.amount = amount;
}
public String getMerchant_display() {
	return merchant_display;
}
public void setMerchant_display(String merchant_display) {
	this.merchant_display = merchant_display;
}
public String getInvoice() {
	return invoice;
}
public void setInvoice(String invoice) {
	this.invoice = invoice;
}
public String getMerchant_id() {
	return merchant_id;
}
public void setMerchant_id(String merchant_id) {
	this.merchant_id = merchant_id;
}
public String getPayment_reference() {
	return payment_reference;
}
public void setPayment_reference(String payment_reference) {
	this.payment_reference = payment_reference;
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

public String getAddnl_info() {
	return addnl_info;
}
public void setAddnl_info(String addnl_info) {
	this.addnl_info = addnl_info;
}
public String getPaymentTypes() {
	return paymentTypes;
}
public void setPaymentTypes(String paymentTypes) {
	this.paymentTypes = paymentTypes;
}
public String getStatus() {
	return status;
}
public void setStatus(String status) {
	this.status = status;
}
public String getPayment_detail() {
	return payment_detail;
}
public void setPayment_detail(String payment_detail) {
	this.payment_detail = payment_detail;
}
public String getPayment_type() {
	return payment_type;
}
public void setPayment_type(String payment_type) {
	this.payment_type = payment_type;
}
@Override
public String toString() {
	return "ConfirmPaymentVO [amount=" + amount + ", merchant_display=" + merchant_display + ", invoice=" + invoice
			+ ", merchant_id=" + merchant_id + ", payment_reference=" + payment_reference + ", addnl_detail="
			+ addnl_detail + ", addnl_info=" + addnl_info + ", paymentTypes=" + paymentTypes + ", error=" + error
			+ ", status=" + status + ", payment_detail=" + payment_detail + ", payment_type=" + payment_type + "]";
}



}
