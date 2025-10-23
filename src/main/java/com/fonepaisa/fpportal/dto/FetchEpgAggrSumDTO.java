package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("fetchEpgAggrSumDTO")
public class FetchEpgAggrSumDTO implements HeaderFilterInterface{
	private String instn_id;
	private String user_id;
	private String token;
	private String from_date;
	private String to_date;
	private String epgid;
	private ArrayList<AggrSumEpgid> aggrSum;
	private String response_code;
	private String response_display_message;
	
	public String getEpgid() {
		return epgid;
	}
	public void setEpgid(String epgid) {
		this.epgid = epgid;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public ArrayList<AggrSumEpgid> getAggrSum() {
		return aggrSum;
	}
	public void setAggrSum(ArrayList<AggrSumEpgid> aggrSum) {
		this.aggrSum= aggrSum;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getFromDate() {
		return from_date;
	}
	public void setFromDate(String from_date) {
		this.from_date = from_date;
	}
	public String getToDate() {
		return to_date;
	}
	public void setToDate(String to_date) {
		this.to_date = to_date;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	
	
	public String getResponse_code() {
		return response_code;
	}
	public void setResponse_code(String response_code) {
		this.response_code = response_code;
	}
	public String getResponse_display_message() {
		return response_display_message;
	}
	public void setResponse_display_message(String response_display_message) {
		this.response_display_message = response_display_message;
	}
	@Override
	public String toString() {
		return "FetchEpgAggrSumDTO [instn_id=" + instn_id
				+ ", user_id=" + user_id
				+ ", token=" + token 
				+ ", epgid=" + epgid
				+ ", from_date=" + from_date
				+ ", to_date=" + to_date
				+ ", response_code="+ response_code + ", response_display_message="
				+ response_display_message + "]";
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
		FetchEpgAggrSumDTO process = (FetchEpgAggrSumDTO)dto;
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