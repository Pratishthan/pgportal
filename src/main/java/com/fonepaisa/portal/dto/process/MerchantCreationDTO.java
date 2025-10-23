package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;

public class MerchantCreationDTO  extends BatchProcessDTO{
	
	private String merchant_id;
	private ArrayList<MerchantData> requests;
	
	public MerchantCreationDTO() {
		super();
		merchant_id = "";
		requests    = new ArrayList<MerchantData>();
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public ArrayList<MerchantData> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<MerchantData> requests) {
		this.requests = requests;
	}

}
