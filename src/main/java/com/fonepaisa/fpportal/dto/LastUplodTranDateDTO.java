package com.fonepaisa.fpportal.dto;



import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;

@Service("lastUplodTranDateDTO")
public class LastUplodTranDateDTO extends CommonDTO implements HeaderFilterInterface{

	private String event_id;
	private String last_tran_upload_date;

	public String getEvent_id() {
		return event_id;
	}

	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}

	public String getLast_tran_upload_date() {
		return last_tran_upload_date;
	}

	public void setLast_tran_upload_date(String last_tran_upload_date) {
		this.last_tran_upload_date = last_tran_upload_date;
	}

	
	
	@Override
	public String toString() {
		return "LastUplodTranDateDTO [event_id=" + event_id
				+ ", last_tran_upload_date=" + last_tran_upload_date + "]";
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
		LastUplodTranDateDTO process = (LastUplodTranDateDTO)dto;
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
