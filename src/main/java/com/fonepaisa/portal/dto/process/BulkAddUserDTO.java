package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;

public class BulkAddUserDTO extends BatchProcessDTO{
	private ArrayList<AddUserVO> requests;

	public BulkAddUserDTO(){
		super();
	}

	public ArrayList<AddUserVO> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<AddUserVO> requests) {
		this.requests = requests;
	}

	
}
