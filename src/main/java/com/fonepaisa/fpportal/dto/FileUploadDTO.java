package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("FileUploadDTO")
public class FileUploadDTO   extends CommonDTO implements HeaderFilterInterface{
	private String file_reference;
	private String captcha_response;
	public String getFile_reference() {
		return file_reference;
	}

	public void setFile_reference(String file_reference) {
		this.file_reference = file_reference;
	}
	
	public String getCaptch_response() {
		return captcha_response;
	}

	public void setCaptch_response(String captch_response) {
		this.captcha_response = captch_response;
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */

	@Override
	public String toString() {
		return "FileUploadDTO [file_reference=" + file_reference
				+ ", captch_response=" + captcha_response + "]";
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
		FileUploadDTO process = (FileUploadDTO)dto;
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
