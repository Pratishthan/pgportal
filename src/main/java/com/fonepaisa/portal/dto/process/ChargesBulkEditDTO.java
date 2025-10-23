package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.inquiry.MerchantChargesList;
import com.fonepaisa.portal.dto.inquiry.MerchantChargesMasterDTO;

public class ChargesBulkEditDTO extends BatchProcessDTO{
	private String merchant_id;
	private ArrayList<MerchantChargesMasterDTO> requests;
	
	public ChargesBulkEditDTO() {
		super();
		merchant_id = "";
		requests    = new ArrayList<MerchantChargesMasterDTO>();
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public ArrayList<MerchantChargesMasterDTO> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<MerchantChargesMasterDTO> requests) {
		this.requests = requests;
	}
	
	
}
