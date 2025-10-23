package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;
import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;

public class FarmerCreationDTO extends BatchProcessDTO{
	private String merchant_id;
	private ArrayList<FarmerData> requests;
	private BigDecimal total_subsidy = new BigDecimal(0.0);
	private BigDecimal reversal_subsidy = new BigDecimal(0.0);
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
	public BigDecimal getTotal_subsidy() {
		return total_subsidy;
	}
	public void setTotal_subsidy(BigDecimal total_subsidy) {
		this.total_subsidy = total_subsidy;
	}
	public BigDecimal getReversal_subsidy() {
		return reversal_subsidy;
	}
	public void setReversal_subsidy(BigDecimal reversal_subsidy) {
		this.reversal_subsidy = reversal_subsidy;
	}

	public FarmerCreationDTO(){
		super();
		this.merchant_id="";
		this.requests=new ArrayList<FarmerData>();
	}
	
}
