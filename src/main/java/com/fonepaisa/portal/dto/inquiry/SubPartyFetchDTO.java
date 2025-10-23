package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.common.invoice.PartyDetailsVO;
import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class SubPartyFetchDTO extends InquiryRequestDTO{
	private ArrayList<PartyDetailsVO> requests;
	private String merchant_id;
	private String process_type;
	private String for_mapping;
	
	public SubPartyFetchDTO(){
		requests = new ArrayList<PartyDetailsVO>();
		merchant_id = "";
		process_type = "";
		for_mapping = "";
	}

	public ArrayList<PartyDetailsVO> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<PartyDetailsVO> requests) {
		this.requests = requests;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getProcess_type() {
		return process_type;
	}
	public void setProcess_type(String process_type) {
		this.process_type = process_type;
	}

	public String getFor_mapping() {
		return for_mapping;
	}

	public void setFor_mapping(String for_mapping) {
		this.for_mapping = for_mapping;
	}
	
	
}
