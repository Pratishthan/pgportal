package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.BatchSessionDTO;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
@Component
public class BatchSessionsDTO extends InquiryRequestDTO {
	private String batch_id;
	private String event_id;
	private ArrayList<BatchSessionDTO> requests;
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	public ArrayList<BatchSessionDTO> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<BatchSessionDTO> requests) {
		this.requests = requests;
	}
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}

}
