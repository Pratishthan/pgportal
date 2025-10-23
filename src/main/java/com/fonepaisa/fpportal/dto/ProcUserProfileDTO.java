package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("procUserProfileDTO")
public class ProcUserProfileDTO implements HeaderFilterInterface {
	private String MTI;
	private String txn_type;
	private String msg_ver;
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String device_id;
	private String device_type;
	private String token;
	private String msg_hash;
	private String mobile_no;
	private String first_name;
	private String last_name;
	private String dob;
	private String gender;
	private String email_id;
	private String pincode;
	private String nick_name;
	private String email_verified;
	private String app_downloaded;
	private String preferences;
	private String response_code;
	private String response_message;
	@Override
	public String toString() {
		return "ProcUserProfileDTO [MTI=" + MTI + ", txn_type=" + txn_type
				+ ", msg_ver=" + msg_ver + ", instn_id=" + instn_id
				+ ", user_id=" + user_id + ", fmt_user_id=" + fmt_user_id
				+ ", device_id=" + device_id + ", device_type=" + device_type
				+ ", token=" + token + ", msg_hash=" + msg_hash
				+ ", mobile_no=" + mobile_no + ", first_name=" + first_name
				+ ", last_name=" + last_name + ", dob=" + dob + ", gender="
				+ gender + ", email_id=" + email_id + ", pincode=" + pincode
				+ ", nick_name=" + nick_name + ", email_verified="
				+ email_verified + ", app_downloaded=" + app_downloaded
				+ ", preferences=" + preferences + ", response_code="
				+ response_code + ", response_message=" + response_message
				+ "]";
	}
	public String getMTI() {
		return MTI;
	}
	public void setMTI(String mTI) {
		MTI = mTI;
	}
	public String getTxn_type() {
		return txn_type;
	}
	public void setTxn_type(String txn_type) {
		this.txn_type = txn_type;
	}
	public String getMsg_ver() {
		return msg_ver;
	}
	public void setMsg_ver(String msg_ver) {
		this.msg_ver = msg_ver;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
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
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getMsg_hash() {
		return msg_hash;
	}
	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
	}
	public String getMobile_no() {
		return mobile_no;
	}
	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}
	public String getFirst_name() {
		return first_name;
	}
	public void setFirst_name(String first_name) {
		this.first_name = first_name;
	}
	public String getLast_name() {
		return last_name;
	}
	public void setLast_name(String last_name) {
		this.last_name = last_name;
	}
	public String getDob() {
		return dob;
	}
	public void setDob(String dob) {
		this.dob = dob;
	}
	public String getGender() {
		return gender;
	}
	public void setGender(String gender) {
		this.gender = gender;
	}
	public String getEmail_id() {
		return email_id;
	}
	public void setEmail_id(String email_id) {
		this.email_id = email_id;
	}
	public String getPincode() {
		return pincode;
	}
	public void setPincode(String pincode) {
		this.pincode = pincode;
	}
	public String getNick_name() {
		return nick_name;
	}
	public void setNick_name(String nick_name) {
		this.nick_name = nick_name;
	}
	public String getEmail_verified() {
		return email_verified;
	}
	public void setEmail_verified(String email_verified) {
		this.email_verified = email_verified;
	}
	public String getApp_downloaded() {
		return app_downloaded;
	}
	public void setApp_downloaded(String app_downloaded) {
		this.app_downloaded = app_downloaded;
	}
	public String getPreferences() {
		return preferences;
	}
	public void setPreferences(String preferences) {
		this.preferences = preferences;
	}
	public String getResponse_code() {
		return response_code;
	}
	public void setResponse_code(String response_code) {
		this.response_code = response_code;
	}
	public String getResponse_message() {
		return response_message;
	}
	public void setResponse_message(String response_message) {
		this.response_message = response_message;
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		ProcUserProfileDTO process = (ProcUserProfileDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.user_id = cookies[i].getValue();
				break;
			case "instn_id" :
				process.instn_id = cookies[i].getValue();
				break;
			case "token" :
				process.token = cookies[i].getValue();
				break;
			case "fmt_user_id" :
				process.fmt_user_id = cookies[i].getValue();
				break;
			default:
				;
			}
		}
		return process;
	}
	
}