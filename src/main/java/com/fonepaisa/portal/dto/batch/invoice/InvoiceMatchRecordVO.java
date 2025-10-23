package com.fonepaisa.portal.dto.batch.invoice;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class InvoiceMatchRecordVO extends BatchProcessRecordDTO {
	private String seller_instn_id;
	private String buyer_instn_id;
	//private String instr_id;
	private ArrayList<String> instr_id_arr;
	
	public InvoiceMatchRecordVO() {
		super();
		seller_instn_id = "";
		buyer_instn_id = "";
		//instr_id = "";
		instr_id_arr = new ArrayList<String>();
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
	/*
	public String getInstr_id() {
		return instr_id;
	}

	public void setInstr_id(String instr_id) {
		this.instr_id = instr_id;
	}*/

	public ArrayList<String> getInstr_id_arr() {
		return instr_id_arr;
	}

	public void setInstr_id_arr(ArrayList<String> instr_id_arr) {
		this.instr_id_arr = instr_id_arr;
	}
}
