package com.fonepaisa.portal.dto.process.invoice;

import java.math.BigDecimal;

import com.fonepaisa.portal.common.Constants;

public class InvoiceInstructionVO {
	private String invoice_id;
	private BigDecimal instr_amt;
	private String remarks;
	//private String is_final_pymt;
	
	public InvoiceInstructionVO() {
		invoice_id = "";
		instr_amt = new BigDecimal(0.0);
		remarks = "";
		//is_final_pymt = Constants.NO;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getInvoice_id() {
		return invoice_id;
	}

	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}

	public BigDecimal getInstr_amt() {
		return instr_amt;
	}

	public void setInstr_amt(BigDecimal instr_amt) {
		this.instr_amt = instr_amt;
	}
	
	/*
	public String getIs_final_pymt() {
		return is_final_pymt;
	}

	public void setIs_final_pymt(String is_final_pymt) {
		this.is_final_pymt = is_final_pymt;
	}*/
}
