package com.fonepaisa.portal.dto.inquiry.invoice;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class InvoiceCollectionInstructionListDTO extends InquiryRequestDTO {
	//request 
	private String from_date;
	private String agent_id;
	private String end_date;
	private String coll_ref;
	private String coll_status;
	
	//response
	private String agent_user_id;
	private ArrayList<InvoiceAgentCollectionData> requests;
	
	public InvoiceCollectionInstructionListDTO() {
		super();
		from_date = "";
		agent_id = "";
		end_date = "";
		coll_ref = "";
		coll_status = "";
		agent_user_id = "";
		requests  = new ArrayList<InvoiceAgentCollectionData>();
	}

	public String getFrom_date() {
		return from_date;
	}

	public void setFrom_date(String from_date) {
		this.from_date = from_date;
	}

	public String getAgent_id() {
		return agent_id;
	}

	public void setAgent_id(String agent_id) {
		this.agent_id = agent_id;
	}

	public String getEnd_date() {
		return end_date;
	}

	public void setEnd_date(String end_date) {
		this.end_date = end_date;
	}

	public String getColl_ref() {
		return coll_ref;
	}

	public void setColl_ref(String coll_ref) {
		this.coll_ref = coll_ref;
	}

	public String getColl_status() {
		return coll_status;
	}

	public void setColl_status(String coll_status) {
		this.coll_status = coll_status;
	}

	public String getAgent_user_id() {
		return agent_user_id;
	}

	public void setAgent_user_id(String agent_user_id) {
		this.agent_user_id = agent_user_id;
	}

	public ArrayList<InvoiceAgentCollectionData> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<InvoiceAgentCollectionData> requests) {
		this.requests = requests;
	}

	
}
