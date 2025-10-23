package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;

public class FarmerSMSResendDTO extends BatchProcessDTO{
	private String merchant_id;
	private ArrayList<FarmerDataForResend> requests;

	public FarmerSMSResendDTO(){
		super();
		this.merchant_id="";
		this.requests=new ArrayList<FarmerDataForResend>();
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public ArrayList<FarmerDataForResend> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<FarmerDataForResend> requests) {
		this.requests = requests;
	}

	
}
