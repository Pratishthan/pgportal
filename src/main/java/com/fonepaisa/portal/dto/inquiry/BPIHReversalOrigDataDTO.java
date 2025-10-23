package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class BPIHReversalOrigDataDTO extends InquiryRequestDTO{
	private ArrayList<BPIFormattedData> requests;
	private String from_date;
	private String end_date;
	private String merchant_id;
	private String bank_acct_id;

	
	public BPIHReversalOrigDataDTO(){
		requests = new ArrayList<BPIFormattedData>();
		from_date = "";
		end_date = "";
		merchant_id = "";
		merchant_id = "";
		bank_acct_id = "";
	}

	public ArrayList<BPIFormattedData> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<BPIFormattedData> requests) {
		this.requests = requests;
	}

	public String getFrom_date() {
		return from_date;
	}

	public void setFrom_date(String from_date) {
		this.from_date = from_date;
	}

	public String getEnd_date() {
		return end_date;
	}

	public void setEnd_date(String end_date) {
		this.end_date = end_date;
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public String getBank_acct_id() {
		return bank_acct_id;
	}

	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}
	

}
