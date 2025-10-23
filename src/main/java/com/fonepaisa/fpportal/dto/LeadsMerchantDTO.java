package com.fonepaisa.fpportal.dto;

import java.util.Date;

public class LeadsMerchantDTO {
	private String msg_id;
	private String user_referred;
	private String mobile_number;
	private String location;
	private String name_of_business;
	private String contact_person_name;
	private String src_type;
	private String src_ip_address;
	private Date date_time_stamp;
	private String resp_code;
	private String resp_msg;
	private String google_captcha_response;
	private String instnId;
	private String userId;
	private String deviceType;
	private String deviceId;
	private String token;
	private String msgHash;
	
	public String getinstnId() {
		return instnId;
	}
	public void setinstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getuserId() {
		return userId;
	}
	public void setuserId(String userId) {
		this.userId = userId;
	}
	public String getdeviceType() {
		return deviceType;
	}
	public void setdeviceType(String deviceType) {
		this.deviceType = deviceType;
	}
	public String gettoken() {
		return token;
	}
	public void settoken(String token) {
		this.token = token;
	}
	public String getmsgHash() {
		return msgHash;
	}
	public void setmsgHash(String msgHash) {
		this.msgHash = msgHash;
	}
	public String getdeviceId() {
		return deviceId;
	}
	public void setdeviceId(String deviceId) {
		this.deviceId = deviceId;
	}
	public String getgoogle_captcha_response() {
		return google_captcha_response;
	}
	public void setgoogle_captcha_response(String google_captcha_response) {
		this.google_captcha_response = google_captcha_response;
	}
	public String getmsg_id() {
		return msg_id;
	}
	public void setmsg_id(String msg_id) {
		this.msg_id = msg_id;
	}
	public String getuser_referred() {
		return user_referred;
	}
	public void setuser_referred(String user_referred) {
		this.user_referred = user_referred;
	}
	public String getmobile_number() {
		return mobile_number;
	}
	public void setmobile_number(String mobile_number) {
		this.mobile_number = mobile_number;
	}
	public String getlocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
	}
	public String getname_of_business() {
		return name_of_business;
	}
	public void setname_of_business(String name_of_business) {
		this.name_of_business = name_of_business;
	}
	public String getcontact_person_name() {
		return contact_person_name;
	}
	public void setcontact_person_name(String contact_person_name) {
		this.contact_person_name = contact_person_name;
	}
	public String getsrc_type() {
		return src_type;
	}
	public void setsrc_type(String src_type) {
		this.src_type = src_type;
	}
	public String getsrc_ip_address() {
		return src_ip_address;
	}
	public void setsrc_ip_address(String src_ip_address) {
		this.src_ip_address = src_ip_address;
	}
	public Date getdate_time_stamp() {
		return date_time_stamp;
	}
	public void setdate_time_stamp(Date date_time_stamp) {
		this.date_time_stamp = date_time_stamp;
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
	public String toStringadd() {
		return "LeadsMerchantDTO [msg_id=" + msg_id + ", user_referred="
				+ user_referred + ", mobile_number=" + mobile_number
				+ ", Location=" + location + ", name_of_business=" + name_of_business
				+ ", contact_person_name=" + contact_person_name
				+ ", src_type=" + src_type + ", google_captcha_response="
				+ google_captcha_response + "]";
	}
	public String toStringrefer() {
		return "LeadsMerchantDTO [msg_id=" + msg_id + ", user_referred="
				+ user_referred + ", mobile_number=" + mobile_number
				+ ", Location=" + location + ", name_of_business=" + name_of_business
				+ ", contact_person_name=" + contact_person_name
				+ ", src_type=" + src_type + ", src_ip_address="
				+ src_ip_address + ", date_time_stamp=" + date_time_stamp
				+ ", instnId=" + instnId + ", userId=" + userId
				+ ", deviceType=" + deviceType + ", deviceId=" + deviceId
				+ ", token=" + token + ", msgHash=" + msgHash + "]";
	}
	
}
