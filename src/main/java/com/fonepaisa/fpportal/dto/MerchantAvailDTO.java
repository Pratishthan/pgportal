package com.fonepaisa.fpportal.dto;


import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("merchantAvailDTO")
public class MerchantAvailDTO implements HeaderFilterInterface {
	private String user_id;
	private String instn_id;
	private String token;
	private String merch_id;
	private Long inmt_count;
	private Long mof_count;
	private String respCode;
	private String respMsg;
	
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
	public String getMerch_id() {
		return merch_id;
	}
	public void setMerch_id(String merch_id) {
		this.merch_id = merch_id;
	}
	public Long getInmt_count() {
		return inmt_count;
	}
	public void setInmt_count(Long inmt_count) {
		this.inmt_count = inmt_count;
	}
	public Long getMof_count() {
		return mof_count;
	}
	public void setMof_count(Long mof_count) {
		this.mof_count = mof_count;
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
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		MerchantAvailDTO process = (MerchantAvailDTO)dto;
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
				
				break;
			default:
				;
			}
		}
		return process;
	}
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "MerchantAvailDTO [user_id=" + user_id + ", instn_id="
				+ instn_id + ", token=" + token + ", merch_id=" + merch_id
				+ ", inmt_count=" + inmt_count + ", mof_count=" + mof_count
				+ ", respCode=" + respCode + ", respMsg=" + respMsg + "]";
	}
}