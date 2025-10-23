package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("BeneCreateDTO")
public class BeneCreateDTO implements HeaderFilterInterface {
	
	private String bene_id ;
	private String merchant_id ;
	private String account_no ;
	private String ifsc_code ;
	private String account_name ;
	private String bene_code ;
	private String bank_rtgs_code ;
	private String bene_name ;
	private String bank_id ;
	private String id ;
	private String sign_msg ;
	private String token ;
	private String user_id ;
	private String device_id ;
	private String pin_code;
	private String gstin;
	private String bene_email;
	private String bene_address1;
	private String bene_address2;
	private String pan_no;
	private String bene_city;
	private String bene_state;
	private String bene_country;
	private String resp_code ;
	private String resp_msg ;
	private String fmt_user_id ;
	public String getBene_id() {
		return bene_id;
	}
	public void setBene_id(String bene_id) {
		this.bene_id = bene_id;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getBene_name() {
		return bene_name;
	}
	public void setBene_name(String bene_name) {
		this.bene_name = bene_name;
	}
	public String getBene_code() {
		return bene_code;
	}
	public void setBene_code(String bene_code) {
		this.bene_code = bene_code;
	}
	public String getBank_id() {
		return bank_id;
	}
	public void setBank_id(String bank_id) {
		this.bank_id = bank_id;
	}
	public String getAccount_no() {
		return account_no;
	}
	public void setAccount_no(String account_no) {
		this.account_no = account_no;
	}
	public String getIfsc_code() {
		return ifsc_code;
	}
	public void setIfsc_code(String ifsc_code) {
		this.ifsc_code = ifsc_code;
	}
	public String getBank_rtgs_code() {
		return bank_rtgs_code;
	}
	public void setBank_rtgs_code(String bank_rtgs_code) {
		this.bank_rtgs_code = bank_rtgs_code;
	}
	public String getAccount_name() {
		return account_name;
	}
	public void setAccount_name(String account_name) {
		this.account_name = account_name;
	}
	public String getSign_msg() {
		return sign_msg;
	}
	public void setSign_msg(String sign_msg) {
		this.sign_msg = sign_msg;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
	}
	public String getPin_code() {
		return pin_code;
	}
	public void setPin_code(String pin_code) {
		this.pin_code = pin_code;
	}
	public String getGstin() {
		return gstin;
	}
	public void setGstin(String gstin) {
		this.gstin = gstin;
	}
	public String getBene_email() {
		return bene_email;
	}
	public void setBene_email(String bene_email) {
		this.bene_email = bene_email;
	}
	public String getBene_address1() {
		return bene_address1;
	}
	public void setBene_address1(String bene_address1) {
		this.bene_address1 = bene_address1;
	}
	public String getBene_address2() {
		return bene_address2;
	}
	public void setBene_address2(String bene_address2) {
		this.bene_address2 = bene_address2;
	}
	public String getPan_no() {
		return pan_no;
	}
	public void setPan_no(String pan_no) {
		this.pan_no = pan_no;
	}
	public String getBene_city() {
		return bene_city;
	}
	public void setBene_city(String bene_city) {
		this.bene_city = bene_city;
	}
	public String getBene_state() {
		return bene_state;
	}
	public void setBene_state(String bene_state) {
		this.bene_state = bene_state;
	}
	public String getBene_country() {
		return bene_country;
	}
	public void setBene_country(String bene_country) {
		this.bene_country = bene_country;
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
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	@Override
	public String toString() {
		return "BeneCreateDTO [bene_id=" + bene_id + ", merchant_id="
				+ merchant_id + ", account_no=" + account_no + ", ifsc_code="
				+ ifsc_code + ", account_name=" + account_name + ", bene_code="
				+ bene_code + ", bank_rtgs_code=" + bank_rtgs_code
				+ ", bene_name=" + bene_name + ", bank_id=" + bank_id + ", id="
				+ id + ", sign_msg=" + sign_msg + ", token=" + token
				+ ", user_id=" + user_id + ", device_id=" + device_id
				+ ", pin_code=" + pin_code + ", gstin=" + gstin
				+ ", bene_email=" + bene_email + ", bene_address1="
				+ bene_address1 + ", bene_address2=" + bene_address2
				+ ", pan_no=" + pan_no + ", bene_city=" + bene_city
				+ ", bene_state=" + bene_state + ", bene_country="
				+ bene_country + ", resp_code=" + resp_code + ", resp_msg="
				+ resp_msg + ", fmt_user_id=" + fmt_user_id + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return true;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		BeneCreateDTO process = (BeneCreateDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.user_id = cookies[i].getValue();
				break;
			case "instn_id" :
				process.merchant_id = cookies[i].getValue();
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
