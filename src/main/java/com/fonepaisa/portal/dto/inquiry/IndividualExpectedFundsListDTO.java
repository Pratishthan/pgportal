package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class IndividualExpectedFundsListDTO extends InquiryRequestDTO{
	private ArrayList<PCCData> requests;
	private String from_date;
	private String end_date;
	private String epg_id;
	private String pg_id;
	
	public IndividualExpectedFundsListDTO(){
		requests  = new ArrayList<PCCData>();
		from_date = "";
		end_date  = "";
		epg_id    = "";
		pg_id     = "";
	}

	public ArrayList<PCCData> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<PCCData> requests) {
		this.requests = requests;
	}
	public String getFrom_date() {
		return from_date;
	}
	public void setFrom_date(String from_date) {
		this.from_date = from_date;
	}
	public String getEnd_date() {
		return end_date;
	}
	public void setEnd_date(String end_date) {
		this.end_date = end_date;
	}
	public String getEpg_id() {
		return epg_id;
	}
	public void setEpg_id(String epg_id) {
		this.epg_id = epg_id;
	}
	public String getPg_id() {
		return pg_id;
	}
	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}
	
}
