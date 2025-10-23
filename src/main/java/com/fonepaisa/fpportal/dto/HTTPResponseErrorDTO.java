package com.fonepaisa.fpportal.dto;

import java.io.Serializable;

public class HTTPResponseErrorDTO implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = -1131321452048574604L;
	private String error_code;
	private String error_description;
	public String getError_code() {
		return error_code;
	}
	public void setError_code(String error_code) {
		this.error_code = error_code;
	}
	public String getError_description() {
		return error_description;
	}
	public void setError_description(String error_description) {
		this.error_description = error_description;
	}
	
}
