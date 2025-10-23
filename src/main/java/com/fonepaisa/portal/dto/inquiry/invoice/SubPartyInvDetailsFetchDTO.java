package com.fonepaisa.portal.dto.inquiry.invoice;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class SubPartyInvDetailsFetchDTO extends InquiryRequestDTO{
	private ArrayList<PartyInvDetail> requests;
	private String merchant_id;
	private String sub_party_id;
	
	public SubPartyInvDetailsFetchDTO(){
		requests = new ArrayList<PartyInvDetail>();
		merchant_id = "";
		sub_party_id = "";
	}

	public ArrayList<PartyInvDetail> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<PartyInvDetail> requests) {
		this.requests = requests;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getSub_party_id() {
		return sub_party_id;
	}
	public void setSub_party_id(String sub_party_id) {
		this.sub_party_id = sub_party_id;
	}
	
}
