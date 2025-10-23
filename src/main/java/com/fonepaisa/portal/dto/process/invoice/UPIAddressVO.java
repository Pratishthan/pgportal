package com.fonepaisa.portal.dto.process.invoice;

public class UPIAddressVO {

	private String vpa;
	private String intent_url;
	
	public UPIAddressVO() {
		vpa = "";
		intent_url = "";
	}

	public String getVpa() {
		return vpa;
	}

	public void setVpa(String vpa) {
		this.vpa = vpa;
	}

	public String getIntent_url() {
		return intent_url;
	}


	public void setIntent_url(String intent_url) {
		this.intent_url = intent_url;
	}
}
