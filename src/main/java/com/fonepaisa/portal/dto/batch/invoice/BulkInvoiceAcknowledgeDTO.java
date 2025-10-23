package com.fonepaisa.portal.dto.batch.invoice;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;

public class BulkInvoiceAcknowledgeDTO extends BatchProcessDTO {
	private ArrayList<InvoiceAcknowledgeVO> requests;

	public BulkInvoiceAcknowledgeDTO() {
		super();
		this.requests = new ArrayList<InvoiceAcknowledgeVO>();
	}

	public ArrayList<InvoiceAcknowledgeVO> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<InvoiceAcknowledgeVO> requests) {
		this.requests = requests;
	}

}
