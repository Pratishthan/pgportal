package com.fonepaisa.fpportal.dto;

import java.math.BigDecimal;
import java.util.ArrayList;

public class TenderInvoiceDTO{
private String tender_id;
private String app_number;
private String name;
private String email;
private String mobile;
private String fees;
private String city;
private String address;
private String bid_company;
private String postal_code;
private String captcha_response;
private String instn_id;
private BigDecimal total_amount;
private String resp_code;
private String resp_msg;
private String payment_short_url;
private ArrayList<String> file_references;
private String payment_reference;
private String tender_type;
public String getTender_id() {
	return tender_id;
}
public void setTender_id(String tender_id) {
	this.tender_id = tender_id;
}
public String getApp_number() {
	return app_number;
}
public void setApp_number(String app_number) {
	this.app_number = app_number;
}
public String getName() {
	return name;
}
public void setName(String name) {
	this.name = name;
}
public String getEmail() {
	return email;
}
public void setEmail(String email) {
	this.email = email;
}
public String getMobile() {
	return mobile;
}
public void setMobile(String mobile) {
	this.mobile = mobile;
}
public String getFees() {
	return fees;
}
public void setFees(String fees) {
	this.fees = fees;
}
public String getCity() {
	return city;
}
public void setCity(String city) {
	this.city = city;
}
public String getAddress() {
	return address;
}
public void setAddress(String address) {
	this.address = address;
}
public String getBid_company() {
	return bid_company;
}
public void setBid_company(String bid_company) {
	this.bid_company = bid_company;
}
public String getPostal_code() {
	return postal_code;
}
public void setPostal_code(String postal_code) {
	this.postal_code = postal_code;
}

public String getCaptcha_response() {
	return captcha_response;
}
public void setCaptcha_response(String captcha_response) {
	this.captcha_response = captcha_response;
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
public void setResp_msg(String resp_msg){
	this.resp_msg = resp_msg;
}
public String getInstn_id() {
	return instn_id;
}
public void setInstn_id(String instn_id) {
	this.instn_id = instn_id;
}

public BigDecimal getTotal_amount() {
	return total_amount;
}
public void setTotal_amount(BigDecimal total_amount) {
	this.total_amount = total_amount;
}
public String getPayment_short_url() {
	return payment_short_url;
}
public void setPayment_short_url(String payment_short_url) {
	this.payment_short_url = payment_short_url;
}
public String getPayment_reference() {
	return payment_reference;
}
public void setPayment_reference(String payment_reference) {
	this.payment_reference = payment_reference;
}

public ArrayList<String> getFile_references() {
	return file_references;
}
public void setFile_references(ArrayList<String> file_references) {
	this.file_references = file_references;
}

public String getTender_type() {
	return tender_type;
}
public void setTender_type(String tender_type) {
	this.tender_type = tender_type;
}
@Override
public String toString() {
	return "TenderInvoiceDTO [tender_id=" + tender_id + ", app_number="
			+ app_number + ", name=" + name + ", email=" + email + ", mobile="
			+ mobile + ", fees=" + fees + ", city=" + city + ", address="
			+ address + ", bid_company=" + bid_company + ", postal_code="
			+ postal_code + ", captcha_response=" + captcha_response
			+ ", instn_id=" + instn_id + ", total_amount=" + total_amount
			+ ", resp_code=" + resp_code + ", resp_msg=" + resp_msg
			+ ", payment_short_url=" + payment_short_url + ", file_references="
			+ file_references + ", payment_reference=" + payment_reference
			+ ", tender_type=" + tender_type + "]";
}

}
