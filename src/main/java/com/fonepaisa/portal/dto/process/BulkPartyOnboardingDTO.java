package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.PartyVO;

public class BulkPartyOnboardingDTO extends BatchProcessDTO {
	private String merchant_id;
	private ArrayList<PartyVO> requests;

	public BulkPartyOnboardingDTO() {
		super();
		this.requests = new ArrayList<PartyVO>();
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public ArrayList<PartyVO> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<PartyVO> requests) {
		this.requests = requests;
	}

}
