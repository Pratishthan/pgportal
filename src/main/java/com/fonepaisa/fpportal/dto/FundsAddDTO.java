package com.fonepaisa.fpportal.dto;


import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("FundsAddDTO")
public class FundsAddDTO  extends CommonDTO implements HeaderFilterInterface{
	private String status;
	private String urn;
	private String amount;
	private String payment_date;
	private String pay_ref;
	private String store_id;
	private String request_instn_id;
	
	
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getUrn() {
		return urn;
	}
	public void setUrn(String urn) {
		this.urn = urn;
	}
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public String getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(String payment_date) {
		this.payment_date = payment_date;
	}
	public String getPay_ref() {
		return pay_ref;
	}
	public void setPay_ref(String pay_ref) {
		this.pay_ref = pay_ref;
	}
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	public String getRequest_instn_id() {
		return request_instn_id;
	}
	public void setRequest_instn_id(String request_instn_id) {
		this.request_instn_id = request_instn_id;
	}
	
	@Override
	public String toString() {
		return "FundsAddDTO [status=" + status + ", urn=" + urn + ", amount=" + amount + ", payment_date="
				+ payment_date + ", pay_ref=" + pay_ref + ", store_id=" + store_id + ", request_instn_id="
				+ request_instn_id + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return false;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		FundsAddDTO process = (FundsAddDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			switch(cookies[i].getName()) {
			case "user_id" :
				process.setUser_id(cookies[i].getValue());
				break;
			case "instn_id" :
				process.setInstn_id(cookies[i].getValue());
				break;
			case "token" :
				process.setToken(cookies[i].getValue());
				break;
			case "fmt_user_id" :
				process.setFmt_user_id(cookies[i].getValue());
				break;
			default:
				;
			}
		}
		return process;
	}
}
