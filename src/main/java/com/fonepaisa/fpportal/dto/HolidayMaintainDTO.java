package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("HolidayMaintainDTO")
public class HolidayMaintainDTO  extends CommonDTO implements HeaderFilterInterface{
	private String entity_id;
	private String entity_type;
	private Character operation_type;
	private String holiday_str;
	private String year;
	private String remarks;
	public String getEntity_id() {
		return entity_id;
	}

	public void setEntity_id(String entity_id) {
		this.entity_id = entity_id;
	}

	public String getEntity_type() {
		return entity_type;
	}

	public void setEntity_type(String entity_type) {
		this.entity_type = entity_type;
	}

	public Character getOperation_type() {
		return operation_type;
	}

	public void setOperation_type(Character operation_type) {
		this.operation_type = operation_type;
	}

	public String getHoliday_str() {
		return holiday_str;
	}

	public void setHoliday_str(String holiday_str) {
		this.holiday_str = holiday_str;
	}

	public String getYear() {
		return year;
	}

	public void setYear(String year) {
		this.year = year;
	}
	
	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "HolidayMaintainDTO ["+ super.toString() +" entity_id=" + entity_id + ", entity_type="
				+ entity_type + ", operation_type=" + operation_type
				+ ", holiday_str=" + holiday_str + ", year=" + year
				+ ", remarks=" + remarks + "]";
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
		HolidayMaintainDTO process = (HolidayMaintainDTO)dto;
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
