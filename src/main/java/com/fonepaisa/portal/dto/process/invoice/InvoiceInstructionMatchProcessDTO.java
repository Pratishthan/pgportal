package com.fonepaisa.portal.dto.process.invoice;

import com.fonepaisa.portal.dto.ProcessDTO;

public class InvoiceInstructionMatchProcessDTO extends ProcessDTO {
	private String seller_instn_id;
	private String buyer_instn_id;
	private String instr_id;
	private String hold_id;
	private InvoicePaymentInstructionVO pymt_instr_data;
	
	public InvoiceInstructionMatchProcessDTO(){
		super();
		seller_instn_id = "";
		buyer_instn_id = "";
		instr_id = "";
		hold_id = "";
		pymt_instr_data = new InvoicePaymentInstructionVO();
	}

	public String getSeller_instn_id() {
		return seller_instn_id;
	}

	public void setSeller_instn_id(String seller_instn_id) {
		this.seller_instn_id = seller_instn_id;
	}

	public String getBuyer_instn_id() {
		return buyer_instn_id;
	}

	public void setBuyer_instn_id(String buyer_instn_id) {
		this.buyer_instn_id = buyer_instn_id;
	}

	public String getInstr_id() {
		return instr_id;
	}

	public void setInstr_id(String instr_id) {
		this.instr_id = instr_id;
	}

	public String getHold_id() {
		return hold_id;
	}

	public void setHold_id(String hold_id) {
		this.hold_id = hold_id;
	}

	public InvoicePaymentInstructionVO getPymt_instr_data() {
		return pymt_instr_data;
	}

	public void setPymt_instr_data(InvoicePaymentInstructionVO pymt_instr_data) {
		this.pymt_instr_data = pymt_instr_data;
	}

	
	
}
