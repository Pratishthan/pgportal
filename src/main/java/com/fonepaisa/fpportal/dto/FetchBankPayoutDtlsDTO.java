package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("FetchBankPayoutDtlsDTO")
public class FetchBankPayoutDtlsDTO implements HeaderFilterInterface {
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String device_type;
	private String token;
	private ArrayList<BankPayoutDtlsList> payoutList;
    private String respCode;
	private String respMsg;
	private String payoutForDateStart;
	private String payoutForDateEnd;
	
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
	public ArrayList<BankPayoutDtlsList> getPayoutList() {
		return payoutList;
	}
	public void setPayoutList(ArrayList<BankPayoutDtlsList> payoutList) {
		this.payoutList = payoutList;
	}
	public String getRespCode() {
		return respCode;
	}
	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}
	public String getRespMsg() {
		return respMsg;
	}
	public void setRespMsg(String respMsg) {
		this.respMsg = respMsg;
	}
	public String getPayoutForDateStart() {
		return payoutForDateStart;
	}
	public void setPayoutForDateStart(String payoutForDateStart) {
		this.payoutForDateStart = payoutForDateStart;
	}
	public String getPayoutForDateEnd() {
		return payoutForDateEnd;
	}
	public void setPayoutForDateEnd(String payoutForDateEnd) {
		this.payoutForDateEnd = payoutForDateEnd;
	}
	
	
	@Override
	public String toString() {
		return "FetchBankPayoutDtlsDTO [instn_id=" + instn_id + ", user_id="
				+ user_id + ", fmt_user_id=" + fmt_user_id + ", device_type="
				+ device_type + ", token=" + token + ", payoutList="
				+ payoutList + ", respCode=" + respCode + ", respMsg="
				+ respMsg + ", payoutForDateStart=" + payoutForDateStart
				+ ", payoutForDateEnd=" + payoutForDateEnd + "]";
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
		FetchBankPayoutDtlsDTO process = (FetchBankPayoutDtlsDTO)dto;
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

