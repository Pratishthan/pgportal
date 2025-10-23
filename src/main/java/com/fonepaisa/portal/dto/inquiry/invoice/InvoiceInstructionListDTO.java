package com.fonepaisa.portal.dto.inquiry.invoice;

import java.math.BigDecimal;
import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class InvoiceInstructionListDTO extends InquiryRequestDTO {
	//Search parameters
	private String buyer_instn_id;
	private String seller_instn_id;
	private String from_date;
	private String end_date;
	private String instr_id;
	private String instr_status;
	private String inv_reference;
	private String inv_id;
	private String event_id;
	
	//Search result parameters
	private BigDecimal total_instr_amt;
	private ArrayList<InvoiceInstructionListVO> requests;
	
	public InvoiceInstructionListDTO() {
		super();
		buyer_instn_id = "";
		seller_instn_id = "";
		from_date = "";
		end_date = "";
		instr_id = "";
		instr_status = "";
		inv_reference = "";
		inv_id = "";
		event_id = "";
		total_instr_amt = new BigDecimal(0.0);
		requests = new ArrayList<InvoiceInstructionListVO>();
	}

	public String getBuyer_instn_id() {
		return buyer_instn_id;
	}

	public void setBuyer_instn_id(String buyer_instn_id) {
		this.buyer_instn_id = buyer_instn_id;
	}

	public String getSeller_instn_id() {
		return seller_instn_id;
	}

	public void setSeller_instn_id(String seller_instn_id) {
		this.seller_instn_id = seller_instn_id;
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

	public String getInstr_id() {
		return instr_id;
	}

	public void setInstr_id(String instr_id) {
		this.instr_id = instr_id;
	}

	public String getInstr_status() {
		return instr_status;
	}

	public void setInstr_status(String instr_status) {
		this.instr_status = instr_status;
	}

	public String getInv_reference() {
		return inv_reference;
	}

	public void setInv_reference(String inv_reference) {
		this.inv_reference = inv_reference;
	}

	public String getInv_id() {
		return inv_id;
	}

	public void setInv_id(String inv_id) {
		this.inv_id = inv_id;
	}

	public String getEvent_id() {
		return event_id;
	}

	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}

	public BigDecimal getTotal_instr_amt() {
		return total_instr_amt;
	}

	public void setTotal_instr_amt(BigDecimal total_instr_amt) {
		this.total_instr_amt = total_instr_amt;
	}

	public ArrayList<InvoiceInstructionListVO> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<InvoiceInstructionListVO> requests) {
		this.requests = requests;
	}
}
