package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.cloudinary.json.JSONArray;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("fetchAutoSuggestDTO")
public class FetchAutoSuggestDTO implements HeaderFilterInterface{
	private String ver;
	private String msg_ver;
	private String token;
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String refercence_code;
	private String fetch_for;
	private String refercence_value;
	private String resp_msg;
	private String resp_code;
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
	}
	public String getMsg_ver() {
		return msg_ver;
	}
	public void setMsg_ver(String msg_ver) {
		this.msg_ver = msg_ver;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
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
	public String getRefercence_code() {
		return refercence_code;
	}
	public void setRefercence_code(String refercence_code) {
		this.refercence_code = refercence_code;
	}
	public String getFetch_for() {
		return fetch_for;
	}
	public void setFetch_for(String fetch_for) {
		this.fetch_for = fetch_for;
	}
	public String getRefercence_value() {
		return refercence_value;
	}
	public void setRefercence_value(String refercence_value) {
		this.refercence_value = refercence_value;
	}
	public String getResp_msg() {
		return resp_msg;
	}
	public void setResp_msg(String resp_msg) {
		this.resp_msg = resp_msg;
	}
	public String getResp_code() {
		return resp_code;
	}
	public void setResp_code(String resp_code) {
		this.resp_code = resp_code;
	}
	@Override
	public String toString() {
		return "FetchReferenceDTO [ver=" + ver + ", msg_ver=" + msg_ver
				+ ", token=" + token + ", instn_id=" + instn_id + ", user_id="
				+ user_id + ", fmt_user_id=" + fmt_user_id
				+ ", refercence_code=" + refercence_code + ", fetch_for="
				+ fetch_for + ", refercence_value=" + refercence_value
				+ ", resp_msg=" + resp_msg + ", resp_code=" + resp_code + "]";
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
		FetchAutoSuggestDTO process = (FetchAutoSuggestDTO)dto;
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
			default:
				;
			}
		}
		return process;
	}
}
