package com.fonepaisa.portal.dto.process.invoice;

public class VirtualAddressVO {
	private String bank_ifsc;
	private String bank_name;
	private String acct_number;
	private String bene_name;
	
	public VirtualAddressVO() {
		bank_ifsc = "";
		bank_name = "";
		acct_number = "";
		bene_name = "";
	}

	public String getBank_ifsc() {
		return bank_ifsc;
	}

	public void setBank_ifsc(String bank_ifsc) {
		this.bank_ifsc = bank_ifsc;
	}

	public String getBank_name() {
		return bank_name;
	}

	public void setBank_name(String bank_name) {
		this.bank_name = bank_name;
	}

	public String getAcct_number() {
		return acct_number;
	}

	public void setAcct_number(String acct_number) {
		this.acct_number = acct_number;
	}

	public String getBene_name() {
		return bene_name;
	}

	public void setBene_name(String bene_name) {
		this.bene_name = bene_name;
	}
}
