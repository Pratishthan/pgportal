package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class HostFileDataListFetchDTO extends InquiryRequestDTO{
	private ArrayList<HostFileListData> requests;
	private String from_date;
	private String end_date;
	
	public HostFileDataListFetchDTO() {
		super();
		this.from_date ="";
		this.end_date ="";
	}
	public ArrayList<HostFileListData> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<HostFileListData> requests) {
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
	
	
}
