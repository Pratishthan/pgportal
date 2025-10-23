package com.fonepaisa.portal.dto.batch.invoice;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class InvoiceAcknowledgeVO extends BatchProcessRecordDTO {
	private String inv_id;

	public InvoiceAcknowledgeVO() {
		super();
		inv_id = "";
	}

	public String getInv_id() {
		return inv_id;
	}

	public void setInv_id(String inv_id) {
		this.inv_id = inv_id;
	}
}
