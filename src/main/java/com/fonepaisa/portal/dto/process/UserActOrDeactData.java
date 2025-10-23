package com.fonepaisa.portal.dto.process;


import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class UserActOrDeactData extends BatchProcessRecordDTO{
	public String user_id;
	
	public UserActOrDeactData() {
		super();
		this.user_id="";
	}

	public String getUser_id() {
		return user_id;
	}

	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}

	
	
}
