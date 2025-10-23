package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.BatchProcessDTO;
@Component
public class CashoutBatchProcessDTO extends BatchProcessDTO{
	private String merchant_id;
	private String request_id;
	private ArrayList<CashoutProcessRecordDTO> requests;
	private ArrayList<CashoutGroupedRecordDTO> groupedRequests;
	public CashoutBatchProcessDTO(){
		super();
		this.merchant_id="";
		this.request_id="";
		this.requests = new ArrayList<CashoutProcessRecordDTO>();
		this.groupedRequests = new ArrayList<CashoutGroupedRecordDTO>();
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
	public ArrayList<CashoutProcessRecordDTO> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<CashoutProcessRecordDTO> requests) {
		this.requests = requests;
	}
	public ArrayList<CashoutGroupedRecordDTO> getGroupedRequests() {
		return groupedRequests;
	}
	public void setGroupedRequests(ArrayList<CashoutGroupedRecordDTO> groupedRequests) {
		this.groupedRequests = groupedRequests;
	}
	

}
