package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceVO;

public class BulkInvoiceDTO extends BatchProcessDTO{
	private ArrayList<InvoiceVO> requests;

	public BulkInvoiceDTO(){
		super();
		this.requests=new ArrayList<InvoiceVO>();
	}

	public ArrayList<InvoiceVO> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<InvoiceVO> requests) {
		this.requests = requests;
	}

	
}
