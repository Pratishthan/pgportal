package com.fonepaisa.portal.dto.process;


import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class FarmerDataForResend extends BatchProcessRecordDTO{
	public String registration_no;
	
	public FarmerDataForResend() {
		super();
		this.registration_no="";
	}

	public String getRegistration_no() {
		return registration_no;
	}

	public void setRegistration_no(String registration_no) {
		this.registration_no = registration_no;
	}

	
}
