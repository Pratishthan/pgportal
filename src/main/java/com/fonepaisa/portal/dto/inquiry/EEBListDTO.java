package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class EEBListDTO extends InquiryRequestDTO{
	private ArrayList<EEBFormattedData> requests;
	private String from_date;
	private String end_date;
	private String entity_id;
	private String merchant_id; 
	private String entity_type;

	public EEBListDTO() {
		super();
		requests = new ArrayList<EEBFormattedData>();
		from_date = "";
		end_date = "";
		entity_id = "";
		merchant_id = "";
		entity_type = "";
	}

	public ArrayList<EEBFormattedData> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<EEBFormattedData> requests) {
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

	public String getEntity_id() {
		return entity_id;
	}

	public void setEntity_id(String entity_id) {
		this.entity_id = entity_id;
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public String getEntity_type() {
		return entity_type;
	}

	public void setEntity_type(String entity_type) {
		this.entity_type = entity_type;
	}
	
	
}
