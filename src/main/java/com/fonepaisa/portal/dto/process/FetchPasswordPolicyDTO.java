package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.FileMaintenanceDTO;

public class FetchPasswordPolicyDTO extends FileMaintenanceDTO{
	private String regex;
	private String err_msg;
	
	public FetchPasswordPolicyDTO(){
		super();
		regex		= "";
		err_msg		= "";
	}

	public String getRegex() {
		return regex;
	}

	public void setRegex(String regex) {
		this.regex = regex;
	}

	public String getErr_msg() {
		return err_msg;
	}

	public void setErr_msg(String err_msg) {
		this.err_msg = err_msg;
	}

	@Override
	public String toString() {
		return "FetchPasswordPolicyDTO [regex=" + regex + ", err_msg=" + err_msg + "]";
	}


}
