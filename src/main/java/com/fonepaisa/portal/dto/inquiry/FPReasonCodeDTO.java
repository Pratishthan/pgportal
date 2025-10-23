package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;


import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class FPReasonCodeDTO extends InquiryRequestDTO{
	private String errorCode="";
	private ArrayList<String> error_code_and_message;
	
	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public ArrayList<String> getError_code_and_message() {
		return error_code_and_message;
	}

	public void setError_code_and_message(ArrayList<String> error_code_and_message) {
		this.error_code_and_message = error_code_and_message;
	}

	@Override
	public String toString() {
		return "FPReasonCodeDTO [errorCode=" + errorCode + ", error_code_and_message=" + error_code_and_message
				+ "]";
	}
	
}
