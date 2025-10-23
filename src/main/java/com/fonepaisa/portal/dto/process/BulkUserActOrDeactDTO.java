package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;

public class BulkUserActOrDeactDTO extends BatchProcessDTO{
	private String merchant_id;
	private ArrayList<UserActOrDeactData> requests;

	public BulkUserActOrDeactDTO(){
		super();
		this.merchant_id="";
		this.requests=new ArrayList<UserActOrDeactData>();
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public ArrayList<UserActOrDeactData> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<UserActOrDeactData> requests) {
		this.requests = requests;
	}

	
}
