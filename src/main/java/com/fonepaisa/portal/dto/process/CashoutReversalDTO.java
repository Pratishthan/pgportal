package com.fonepaisa.portal.dto.process;


import com.fonepaisa.portal.dto.ProcessDTO;

public class CashoutReversalDTO extends ProcessDTO {

	private String urn;
	private String rev_charges;
	
	public CashoutReversalDTO(){
		urn	= "";
		rev_charges	= "";
	}

	public String getUrn() {
		return urn;
	}

	public void setUrn(String urn) {
		this.urn = urn;
	}

	public String getRev_charges() {
		return rev_charges;
	}

	public void setRev_charges(String rev_charges) {
		this.rev_charges = rev_charges;
	}

	
	
}
