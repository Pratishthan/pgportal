package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.BatchProcessDTO;

public class CashoutReversalReqDTO extends BatchProcessDTO {
	
	private String from_date = "";
	private String to_date  = "";
	private String merchant_ids  = "";
	private String urn  = "";
	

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
	public String getMerchant_ids() {
		return merchant_ids;
	}
	public void setMerchant_ids(String merchant_ids) {
		this.merchant_ids = merchant_ids;
	}
	public String getUrn() {
		return urn;
	}
	public void setUrn(String urn) {
		this.urn = urn;
	}
	
	
}
