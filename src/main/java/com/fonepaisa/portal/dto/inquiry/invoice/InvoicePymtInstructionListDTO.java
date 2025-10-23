package com.fonepaisa.portal.dto.inquiry.invoice;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoicePymtInstructionListVO;

public class InvoicePymtInstructionListDTO extends InquiryRequestDTO {
	private String buyer_instn_id;
	private String seller_instn_id;
	private String instr_from_date;
	private String instr_end_date;
	private String instr_id;
	private String instr_status;
	private String instr_type;
	private String pymt_mode;
	private String agent_id;
	
	private ArrayList<InvoicePymtInstructionListVO> requests;
	
	public InvoicePymtInstructionListDTO() {
		super();
		buyer_instn_id = "";
		seller_instn_id = "";
		instr_from_date = "";
		instr_end_date = "";
		instr_id = "";
		instr_status = "";
		instr_type = "";
		pymt_mode = "";
		agent_id = "";
		requests = new ArrayList<InvoicePymtInstructionListVO>();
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

	public String getInstr_from_date() {
		return instr_from_date;
	}

	public void setInstr_from_date(String instr_from_date) {
		this.instr_from_date = instr_from_date;
	}

	public String getInstr_end_date() {
		return instr_end_date;
	}

	public void setInstr_end_date(String instr_end_date) {
		this.instr_end_date = instr_end_date;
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

	public ArrayList<InvoicePymtInstructionListVO> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<InvoicePymtInstructionListVO> requests) {
		this.requests = requests;
	}

	public String getInstr_type() {
		return instr_type;
	}

	public void setInstr_type(String instr_type) {
		this.instr_type = instr_type;
	}

	public String getPymt_mode() {
		return pymt_mode;
	}

	public void setPymt_mode(String pymt_mode) {
		this.pymt_mode = pymt_mode;
	}

	public String getAgent_id() {
		return agent_id;
	}

	public void setAgent_id(String agent_id) {
		this.agent_id = agent_id;
	}
}
