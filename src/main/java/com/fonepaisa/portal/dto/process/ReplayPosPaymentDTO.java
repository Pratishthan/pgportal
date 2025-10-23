package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.BatchProcessDTO;
@Component
public class ReplayPosPaymentDTO extends BatchProcessDTO{
	private String pg_id;
	
	private ArrayList<ReplayPosPaymentRecordDTO> requests;
	
	public ReplayPosPaymentDTO(){
		pg_id="";
	}
	
	public ArrayList<ReplayPosPaymentRecordDTO> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<ReplayPosPaymentRecordDTO> requests) {
		this.requests = requests;
	}

	public String getPg_id() {
		return pg_id;
	}

	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}
}
