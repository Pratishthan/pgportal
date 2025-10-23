package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("PGEnableDTO")
public class PGEnableDTO extends CommonDTO implements HeaderFilterInterface {
	ArrayList<PGEnableRequest> requests;
	public ArrayList<PGEnableRequest> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<PGEnableRequest> requests) {
		this.requests = requests;
	}
	@Override
	public String toString() {
		return "PGEnableDTO [requests=" + requests + super.toString() +"]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return false;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		PGEnableDTO process = (PGEnableDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			switch(cookies[i].getName()) {
			case "user_id" :
				process.setUser_id(cookies[i].getValue());
				break;
			case "instn_id" :
				process.setInstn_id(cookies[i].getValue());
				break;
			case "token" :
				process.setToken(cookies[i].getValue());
				break;
			case "fmt_user_id" :
				process.setFmt_user_id(cookies[i].getValue());
				break;
			default:
				;
			}
		}
		return process;
	}
}
