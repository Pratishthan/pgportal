package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("menuListDTO")
public class MenuListDTO implements HeaderFilterInterface{

	private String instnId;
	private String token;
	private String userId;
	private ArrayList<MenuFetchHeadDTO> menus;
	private String instnClass;
	private String role;
	private String udf_role;
	private String respCode;
	private String respMsg;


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
	

	public String getUdf_role() {
		return udf_role;
	}

	public void setUdf_role(String udf_role) {
		this.udf_role = udf_role;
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


	public ArrayList<MenuFetchHeadDTO> getMenus() {
		return menus;
	}

	public void setMenus(ArrayList<MenuFetchHeadDTO> menus) {
		this.menus = menus;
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
		return "MenuListDTO [instnId=" + instnId + ", token=" + token + ", userId=" + userId + ", menus=" + menus
				+ ", instnClass=" + instnClass + ", role=" + role + ", udf_role=" + udf_role + ", respCode=" + respCode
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
		MenuListDTO process = (MenuListDTO)dto;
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
