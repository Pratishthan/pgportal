package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("updateMenuPermissionDTO")
public class UpdateMenuPermissionDTO implements HeaderFilterInterface{

	private String instnId;
	private String token;
	private String userId;
	private String user_id_to_be_updated;
	private ArrayList<UpdateMenuPermissionHeadDTO> menus;
	private String instnClass;
	private String role;
	private String respCode;
	private String respMsg;
	
  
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

	public String getUser_id_to_be_updated() {
		return user_id_to_be_updated;
	}

	public void setUser_id_to_be_updated(String user_id_to_be_updated) {
		this.user_id_to_be_updated = user_id_to_be_updated;
	}

	public ArrayList<UpdateMenuPermissionHeadDTO> getMenus() {
		return menus;
	}

	public void setMenus(ArrayList<UpdateMenuPermissionHeadDTO> menus) {
		this.menus = menus;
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
		return "UpdateMenuPermissionDTO [instnId=" + instnId + ", token=" + token + ", userId=" + userId
				+ ", user_id_to_be_updated=" + user_id_to_be_updated + ", menus=" + menus + ", instnClass=" + instnClass
				+ ", role=" + role + ", respCode=" + respCode + ", respMsg=" + respMsg + "]";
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
		UpdateMenuPermissionDTO process = (UpdateMenuPermissionDTO)dto;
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
