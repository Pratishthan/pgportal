package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.db.core.EPT;
import com.fonepaisa.portal.dto.BatchProcessDTO;
@Component
public class PaymentsReconDTO extends BatchProcessDTO{
	private String pg_id;
	private String settlement_date; 
	private ArrayList<EPT> requests;
	
	public PaymentsReconDTO(){
		pg_id="";
	}

	public String getPg_id() {
		return pg_id;
	}

	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}

	public ArrayList<EPT> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<EPT> requests) {
		this.requests = requests;
	}
	public String getSettlement_date() {
		return settlement_date;
	}

	public void setSettlement_date(String settlement_date) {
		this.settlement_date = settlement_date;
	}
}
