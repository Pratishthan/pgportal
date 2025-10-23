package com.fonepaisa.fpportal.dto;
import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("merchantListDTO")
public class MerchanListDTO implements HeaderFilterInterface {
	private String responseCode;
	private String responseMessage;
	private String xtoken;
	private String txn_typ;
	private String user_id;
	private String instn_id;
	private ArrayList<String> merchants;
	
	public ArrayList<String> getMerchants() {
		return merchants;
	}
	public void setMerchants(ArrayList<String> merchants) {
		this.merchants = merchants;
	}
	public String getXtoken() {
		return xtoken;
	}
	public void setXtoken(String xtoken) {
		this.xtoken = xtoken;
	}
	public String getTxn_typ() {
		return txn_typ;
	}
	public void setTxn_typ(String txn_typ) {
		this.txn_typ = txn_typ;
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
	public String getResponseCode() {
		return responseCode;
	}
	public void setResponseCode(String responseCode) {
		this.responseCode = responseCode;
	}
	public String getResponseMessage() {
		return responseMessage;
	}
	public void setResponseMessage(String responseMessage) {
		this.responseMessage = responseMessage;
	}
	@Override
	public String toString() {
		return "MerchanListDTO [responseCode=" + responseCode
				+ ", responseMessage=" + responseMessage + ", xtoken=" + xtoken
				+ ", txn_typ=" + txn_typ + ", user_id=" + user_id
				+ ", instn_id=" + instn_id + ", merchants=" + merchants + "]";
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
		MerchanListDTO process = (MerchanListDTO)dto;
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
				process.xtoken = cookies[i].getValue();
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
