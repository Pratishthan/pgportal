package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class BRLBlobDataFetchDTO extends InquiryRequestDTO{
	private ArrayList<?> requests;
	private String session_id;
	private String event_id;
	private String batch_id;
	
	public ArrayList<?> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<?> requests) {
		this.requests = requests;
	}
	public String getSession_id() {
		return session_id;
	}
	public void setSession_id(String session_id) {
		this.session_id = session_id;
	}
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	@Override
	public String toString() {
		return "BRLBlobDataFetchDTO [requests=" + requests + ", session_id=" + session_id + ", event_id=" + event_id
				+ ", batch_id=" + batch_id + "]";
	}
	
}
