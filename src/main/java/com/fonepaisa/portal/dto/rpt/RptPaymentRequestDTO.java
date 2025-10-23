package com.fonepaisa.portal.dto.rpt;

import java.io.Serializable;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class RptPaymentRequestDTO extends InquiryRequestDTO implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String from_date;
	private String to_date;
	private String merchant_id;
	private String search;
	RptPaymentRequestDTO(){
		super();
		from_date="";
		to_date="";
		merchant_id="";
		search="";
	}
	public String getFrom_date() {
		return from_date;
	}
	public void setFrom_date(String from_date) {
		this.from_date = from_date;
	}
	public String getTo_date() {
		return to_date;
	}
	public void setTo_date(String to_date) {
		this.to_date = to_date;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getSearch() {
		return search;
	}
	public void setSearch(String search) {
		this.search = search;
	}
	
}
