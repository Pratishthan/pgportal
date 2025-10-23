package com.fonepaisa.portal.dto;

import java.util.ArrayList;

public class RefTypeDTO extends InquiryRequestDTO{
	
	private ArrayList<RefCodeDTO> requests;
	private String ref_type;
	public RefTypeDTO() {
		super();
		this.ref_type = "STATE";
	}

	public String getRef_type() {
		return ref_type;
	}

	public void setRef_type(String ref_type) {
		this.ref_type = ref_type;
	}

	public ArrayList<RefCodeDTO> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<RefCodeDTO> requests) {
		this.requests = requests;
	}

	@Override
	public String toString() {
		return "RefTypeDTO [requests=" + requests + ", ref_type=" + ref_type + "]";
	}

}
