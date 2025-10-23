package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("BeneInstrDTO")
public class BeneInstrDTO implements HeaderFilterInterface{
	private String id;
	private String sign;
	private String user_id;
	private String instn_id;
	private String token;
	private String fmt_user_id;
	private String merchant_id;
	private String payment_reference;
	private String resp_code;
	private String resp_msg;
	private ArrayList<Beneficiaries_Detail> bene_details;

	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getSign() {
		return sign;
	}
	public void setSign(String sign) {
		this.sign = sign;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}

	public String getInstn_id() {
		return instn_id;
	}

	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getFmt_user_id() {
		return fmt_user_id;
	}

	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}

	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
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
	
	public ArrayList<Beneficiaries_Detail> getBene_details() {
		return bene_details;
	}
	public void setBene_details(ArrayList<Beneficiaries_Detail> bene_details) {
		this.bene_details = bene_details;
	}
	
	@Override
	public String toString() {
		return "BeneInstrDTO [id=" + id + ", sign=" + sign + ", user_id="
				+ user_id + ", instn_id=" + instn_id + ", token=" + token
				+ ", fmt_user_id=" + fmt_user_id + ", merchant_id="
				+ merchant_id + ", payment_reference=" + payment_reference
				+ ", resp_code=" + resp_code + ", resp_msg=" + resp_msg
				+ ", bene_details=" + bene_details + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return true;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		BeneInstrDTO process = (BeneInstrDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.user_id = cookies[i].getValue();
				break;
			case "instn_id" :
				process.merchant_id = cookies[i].getValue();
				process.instn_id = cookies[i].getValue();
				break;
			case "token" :
				process.token = cookies[i].getValue();
				break;
			case "fmt_user_id" :
				break;
			default:
				;
			}
		}
		return process;
	}
}
