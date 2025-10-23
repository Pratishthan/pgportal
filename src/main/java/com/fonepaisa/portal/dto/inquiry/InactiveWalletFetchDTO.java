package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class InactiveWalletFetchDTO extends InquiryRequestDTO{
	private ArrayList<InactiveWalletData> requests;
	private String merchant_id;
	public InactiveWalletFetchDTO() {
		requests = new  ArrayList<InactiveWalletData>();
		merchant_id = "";
	}
	public ArrayList<InactiveWalletData> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<InactiveWalletData> requests) {
		this.requests = requests;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	

}
