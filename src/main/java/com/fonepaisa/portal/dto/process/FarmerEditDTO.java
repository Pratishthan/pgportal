package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;

public class FarmerEditDTO extends BatchProcessDTO{
	private String merchant_id;
	private ArrayList<FarmerData> requests;
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public ArrayList<FarmerData> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<FarmerData> requests) {
		this.requests = requests;
	}


	public FarmerEditDTO(){
		super();
		this.merchant_id="";
		this.requests=new ArrayList<FarmerData>();
	}
	
}
