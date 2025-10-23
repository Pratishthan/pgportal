package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Component;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Component("storeDetailedInfoDTO")
public class StoreDetailedInfoDTO implements HeaderFilterInterface {

	private String instnId;
	private String userId;
	private String fmtUserId;
	private String token;
	private String merchId;
	
	private ArrayList<StoreDTO> stores;
	private String respCode;
	private String respMsg;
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
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}    
	@Override
	public String toString() {
		return "MerchantDetailedInfoDTO [instn_id=" + instnId 
				+", userId=" + userId 
				+", token=" + token  
				
				+ ", respCode=" + respCode + ", respMsg=" + respMsg + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return true;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		StoreDetailedInfoDTO process = (StoreDetailedInfoDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {

			switch(cookies[i].getName()) {
			case "user_id" :
				process.setUserId(cookies[i].getValue());
				break;
			case "instn_id" :
				process.instnId = cookies[i].getValue();
				break;
			case "token" :
				process.setToken(cookies[i].getValue());
				break;
			case "fmt_user_id" :
				break;
			default:
				;
			}
		}
		return process;
	}
	public String getFmtUserId() {
		return fmtUserId;
	}
	public void setFmtUserId(String fmtUserId) {
		this.fmtUserId = fmtUserId;
	}
	public ArrayList<StoreDTO> getStores() {
		return stores;
	}
	public void setStores(ArrayList<StoreDTO> stores) {
		this.stores = stores;
	}
	public String getMerchId() {
		return merchId;
	}
	public void setMerchId(String merchId) {
		this.merchId = merchId;
	}
	
	

}