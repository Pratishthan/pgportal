package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.invoice.AgentDetailsVO;
import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class SubPartyAgentFetchDTO extends InquiryRequestDTO{
	private ArrayList<AgentDetailsVO> requests;
	private String party_instn_id;
	private String sub_party_instn_id;
	private String access_level;
	private String incl_deactivated;
	
	public SubPartyAgentFetchDTO(){
		requests = new ArrayList<AgentDetailsVO>();
		party_instn_id = "";
		sub_party_instn_id = "";
		access_level = "";
		incl_deactivated = Constants.NO;
	}

	public ArrayList<AgentDetailsVO> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<AgentDetailsVO> requests) {
		this.requests = requests;
	}

	public String getAccess_level() {
		return access_level;
	}

	public void setAccess_level(String access_level) {
		this.access_level = access_level;
	}

	public String getSub_party_instn_id() {
		return sub_party_instn_id;
	}

	public void setSub_party_instn_id(String sub_party_instn_id) {
		this.sub_party_instn_id = sub_party_instn_id;
	}

	public String getParty_instn_id() {
		return party_instn_id;
	}

	public void setParty_instn_id(String party_instn_id) {
		this.party_instn_id = party_instn_id;
	}

	public String getIncl_deactivated() {
		return incl_deactivated;
	}

	public void setIncl_deactivated(String incl_deactivated) {
		this.incl_deactivated = incl_deactivated;
	}
	
}
