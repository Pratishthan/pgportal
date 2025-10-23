package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class ConsExpectedFundsListDTO extends InquiryRequestDTO{
	private ArrayList<ConsolidatedPCCData> requests;
	private String from_date;
	private String end_date;
	private String pg_id;
	private String epg_id;
	private String consolidate_on_epg;
	
	public ConsExpectedFundsListDTO(){
		requests  = new ArrayList<ConsolidatedPCCData>();
		from_date = "";
		end_date  = "";
		pg_id     = "";
		epg_id    = "";
		consolidate_on_epg = Constants.NO;
	}

	public ArrayList<ConsolidatedPCCData> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<ConsolidatedPCCData> requests) {
		this.requests = requests;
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

	public String getPg_id() {
		return pg_id;
	}

	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}

	public String getEpg_id() {
		return epg_id;
	}

	public void setEpg_id(String epg_id) {
		this.epg_id = epg_id;
	}

	public String getConsolidate_on_epg() {
		return consolidate_on_epg;
	}

	public void setConsolidate_on_epg(String consolidate_on_epg) {
		this.consolidate_on_epg = consolidate_on_epg;
	}
	

}
