package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.BatchProcessDTO;
@Component
public class BankReferenceUpdateDTO extends BatchProcessDTO{
	private String merchant_id;
	private ArrayList<BankReferenceDetailsObj> requests;
	
	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public ArrayList<BankReferenceDetailsObj> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<BankReferenceDetailsObj> requests) {
		this.requests = requests;
	}

	
	public BankReferenceUpdateDTO(){
		super();
		this.merchant_id="";
		this.requests=new ArrayList<BankReferenceDetailsObj>();
	}
	

}
