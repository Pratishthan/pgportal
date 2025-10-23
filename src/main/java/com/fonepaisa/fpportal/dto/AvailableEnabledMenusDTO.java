package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("availableEnabledMenusDTO")
public class AvailableEnabledMenusDTO implements HeaderFilterInterface{

	private String instnId;
	private String token;
	private String userId;
	private String userToBeSearched;
	private ArrayList<AvailableHeadDTO> available;
	private ArrayList<EnabledHeadDTO> enabled;
	private String instnClass;
	private String role;
	private String respCode;
	private String respMsg;
	
	public String getUserToBeSearched() {
		return userToBeSearched;
	}
	public void setUserToBeSearched(String userToBeSearched) {
		this.userToBeSearched = userToBeSearched;
	}
	public String getInstnId() {
		return instnId;
	}

	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public ArrayList<AvailableHeadDTO> getAvailable() {
		return available;
	}

	public void setAvailable(ArrayList<AvailableHeadDTO> available) {
		this.available = available;
	}

	public ArrayList<EnabledHeadDTO> getEnabled() {
		return enabled;
	}

	public void setEnabled(ArrayList<EnabledHeadDTO> enabled) {
		this.enabled = enabled;
	}

	public String getInstnClass() {
		return instnClass;
	}

	public void setInstnClass(String instnClass) {
		this.instnClass = instnClass;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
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
		return "UserInfoDTO [userId=" + userId + ", instnId=" + instnId
				+ ", token=" + token + ",   respCode=" + respCode
				+ ", respMsg=" + respMsg + ",instnClass=" + instnClass + ", role=" + role + "]";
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
		AvailableEnabledMenusDTO process = (AvailableEnabledMenusDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.userId = cookies[i].getValue();
				break;
			case "instn_id" :
				process.instnId = cookies[i].getValue();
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
