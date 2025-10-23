package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;

public class BulkCashoutReversalDTO extends BatchProcessDTO {
	ArrayList<CashoutReversalData> request;;
	private String rev_charges;
	public String getRev_charges() {
		return rev_charges;
	}
	public void setRev_charges(String rev_charges) {
		this.rev_charges = rev_charges;
	}
	public ArrayList<CashoutReversalData> getRequest() {
		return request;
	}
	public void setRequest(ArrayList<CashoutReversalData> request) {
		this.request = request;
	}
	

}
