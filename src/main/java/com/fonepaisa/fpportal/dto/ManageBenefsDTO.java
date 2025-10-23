package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.db.core.MerchantBeneTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("manageBenefs")
public class ManageBenefsDTO implements HeaderFilterInterface {
	private String userId;
	private String id;
	private String merchant_id;
	private String token;
	private String inclVerified;
	private ArrayList<MerchantBeneTable> benefs;
	private String msg_hash;
	private String respCode;
	private String respMsg;
	
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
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
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getInclVerified() {
		return inclVerified;
	}
	public void setInclVerified(String inclVerified) {
		this.inclVerified = inclVerified;
	}
	public ArrayList<MerchantBeneTable> getBenefs() {
		return benefs;
	}
	public void setBenefs(ArrayList<MerchantBeneTable> benefs) {
		this.benefs = benefs;
	}
	public String getMsg_hash() {
		return msg_hash;
	}
	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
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
	@Override
	public String toString() {
		return "ManageBenefsDTO [userId=" + userId + ", id=" + id
				+ ", merchant_id=" + merchant_id + ", token=" + token
				+ ", inclVerified=" + inclVerified + ", benefs=" + benefs
				+ ", msg_hash=" + msg_hash + ", respCode=" + respCode
				+ ", respMsg=" + respMsg + "]";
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
		ManageBenefsDTO process = (ManageBenefsDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.userId = cookies[i].getValue();
				break;
			case "instn_id" :
				process.id = cookies[i].getValue();
				break;
			case "token" :
				process.token = cookies[i].getValue();
				break;
			default:
				;
			}
		}
		return process;
	}
	
}