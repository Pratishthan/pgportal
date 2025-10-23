package com.fonepaisa.portal.dto.inquiry;

import java.util.List;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class EPGErrorDTO extends InquiryRequestDTO {
	private String epg_id;
	private Character status ;
	private Character state ;
	
	private List<EPGErrReqDto> requests;
	
	public EPGErrorDTO() {
		epg_id = "";
		status = null;
		state = null;
		
		
	}

	public String getEpg_id() {
		return epg_id;
	}

	public void setEpg_id(String epg_id) {
		this.epg_id = epg_id;
	}

	public Character getStatus() {
		return status;
	}

	public void setStatus(Character status) {
		this.status = status;
	}

	public Character getState() {
		return state;
	}

	public void setState(Character state) {
		this.state = state;
	}

	public List<EPGErrReqDto> getRequests() {
		return requests;
	}

	public void setRequests(List<EPGErrReqDto> requests) {
		this.requests = requests;
	}

	
	
}
