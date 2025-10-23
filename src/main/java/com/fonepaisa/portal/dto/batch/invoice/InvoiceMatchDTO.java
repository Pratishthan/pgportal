package com.fonepaisa.portal.dto.batch.invoice;

import com.fonepaisa.portal.dto.BatchProcessDTO;

public class InvoiceMatchDTO extends BatchProcessDTO {
	private String from_date = "";
	private String end_date  = "";
	private String seller_instn_id;
	private String buyer_instn_id;
	private String instr_id;
	
	public InvoiceMatchDTO() {
		super();
		from_date = "";
		end_date = "";
		seller_instn_id = "";
		buyer_instn_id = "";
		instr_id = "";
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
	
	
}
