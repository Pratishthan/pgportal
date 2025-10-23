package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("dashboardOverviewDTO")
public class DashOverviewDTO implements HeaderFilterInterface {
	public String userId;
	public String fmt_user_id;
	public String instnId;
	public String token;
	public String action;
	public String instn_class;
	public String u_role;
	ArrayList<DashboardHeadDTO> overviewHead;
	public String respCode;
	public String respMsg;
	public DashOverviewDTO() {
		overviewHead = new ArrayList<DashboardHeadDTO>();
	}
	
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getAction() {
		return action;
	}
	public void setAction(String action) {
		this.action = action;
	}
	public ArrayList<DashboardHeadDTO> getOverviewHead() {
		return overviewHead;
	}
	public void setOverviewHead(ArrayList<DashboardHeadDTO> overviewHead) {
		this.overviewHead = overviewHead;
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
	
	public String getInstn_class() {
		return instn_class;
	}
	public void setInstn_class(String instn_class) {
		this.instn_class = instn_class;
	}
	public String getU_role() {
		return u_role;
	}
	public void setU_role(String u_role) {
		this.u_role = u_role;
	}
	@Override
	public String toString() {
		return "DashOverviewDTO [userId=" + userId + ", fmt_user_id=" + fmt_user_id + ", instnId=" + instnId
				+ ", token=" + token + ", action=" + action + ", instn_class=" + instn_class + ", u_role=" + u_role
				+ ", overviewHead=" + overviewHead + ", respCode=" + respCode + ", respMsg=" + respMsg + "]";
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
		DashOverviewDTO process = (DashOverviewDTO)dto;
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
				process.fmt_user_id = cookies[i].getValue();
				break;
			default:
				;
			}
		}
		return process;
	}
	
}