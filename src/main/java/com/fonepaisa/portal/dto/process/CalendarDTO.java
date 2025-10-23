package com.fonepaisa.portal.dto.process;

import java.io.Serializable;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.FileMaintenanceDTO;
@Component
public class CalendarDTO extends FileMaintenanceDTO implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 2093840332222017848L;
	private String merchant_id;
	private String entity_id;
	private String entity_type;
	private String calendar_dtl;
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
	public String getCalendar_dtl() {
		return calendar_dtl;
	}
	public void setCalendar_dtl(String calendar_dtl) {
		this.calendar_dtl = calendar_dtl;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

}
