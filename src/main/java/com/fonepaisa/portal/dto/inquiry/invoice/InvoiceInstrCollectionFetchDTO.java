package com.fonepaisa.portal.dto.inquiry.invoice;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.QryDTO;

public class InvoiceInstrCollectionFetchDTO extends QryDTO {
	//Search parameters
	private String agent_id;
	private String coll_ref;
	private String from_date;
	private String end_date;
	
	//Search result parameters
	private String agent_user_id;
	private ConsolidatedInstrCollectedSums cons_amts;
	private ArrayList<InvoiceInstrCollectionData> requests;
	
	public InvoiceInstrCollectionFetchDTO() {
		super();
		agent_id = "";
		coll_ref = "";
		from_date = "";
		end_date = "";
		agent_user_id = "";
		cons_amts = new ConsolidatedInstrCollectedSums();
		requests =  new ArrayList<InvoiceInstrCollectionData>();
	}

	public String getAgent_id() {
		return agent_id;
	}

	public void setAgent_id(String agent_id) {
		this.agent_id = agent_id;
	}

	public String getColl_ref() {
		return coll_ref;
	}

	public void setColl_ref(String coll_ref) {
		this.coll_ref = coll_ref;
	}

	public String getFrom_date() {
		return from_date;
	}

	public void setFrom_date(String from_date) {
		this.from_date = from_date;
	}

	public String getEnd_date() {
		return end_date;
	}

	public void setEnd_date(String end_date) {
		this.end_date = end_date;
	}

	public String getAgent_user_id() {
		return agent_user_id;
	}

	public void setAgent_user_id(String agent_user_id) {
		this.agent_user_id = agent_user_id;
	}

	public ConsolidatedInstrCollectedSums getCons_amts() {
		return cons_amts;
	}

	public void setCons_amts(ConsolidatedInstrCollectedSums cons_amts) {
		this.cons_amts = cons_amts;
	}

	public ArrayList<InvoiceInstrCollectionData> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<InvoiceInstrCollectionData> requests) {
		this.requests = requests;
	}

	
	
}
