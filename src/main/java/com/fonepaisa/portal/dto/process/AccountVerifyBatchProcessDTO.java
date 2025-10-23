package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.BatchProcessDTO;
@Component
public class AccountVerifyBatchProcessDTO extends BatchProcessDTO{
	private String merchant_id;
	private String request_id;
	private ArrayList<AccountVerifyProcessRecordDTO> requests;
	
	public AccountVerifyBatchProcessDTO(){
		super();
		this.merchant_id="";
		this.request_id="";
		this.requests=new ArrayList<AccountVerifyProcessRecordDTO>();
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getRequest_id() {
		return request_id;
	}
	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}
	public ArrayList<AccountVerifyProcessRecordDTO> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<AccountVerifyProcessRecordDTO> requests) {
		this.requests = requests;
	}
}
