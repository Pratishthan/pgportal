package com.fonepaisa.portal.dto.inquiry.invoice;

import java.math.BigDecimal;
import java.util.Date;

public class InvoiceInstructionListVO {
	private String instr_id;
	private String instr_srl_num;
	private String instr_date;
	private String inv_reference;
	private BigDecimal instr_amt;
	private String dr_cr_ind;
	private String tran_date;
	private String tran_id;
	private Integer part_tran_id;
	private String payout_reference;
	private String pymt_instr_ref;
	private String status_flg;
	//private String is_final_payment;
	private String remarks;
	private String seller_party_id;
	private String buyer_party_id;
	private String instr_execution_date;
	private String event_id;
	private String inv_id;
	private String inv_date;
	private BigDecimal inv_amt;
	
	public InvoiceInstructionListVO() {
		instr_id = "";
		instr_srl_num = "";
		instr_date = "";
		inv_reference = "";
		instr_amt = new BigDecimal(0.0);
		dr_cr_ind = "";
		tran_date = "";
		tran_id = "";
		part_tran_id = 0;
		payout_reference = "";
		pymt_instr_ref = "";
		status_flg = "";
		//is_final_payment = "";
		remarks = "";
		seller_party_id = "";
		buyer_party_id = "";
		instr_execution_date = "";
		event_id = "";
		inv_id = "";
		inv_amt = new BigDecimal(0.0);
		inv_date = "";
	}

	public String getInstr_id() {
		return instr_id;
	}

	public void setInstr_id(String instr_id) {
		this.instr_id = instr_id;
	}

	public String getInstr_srl_num() {
		return instr_srl_num;
	}

	public void setInstr_srl_num(String instr_srl_num) {
		this.instr_srl_num = instr_srl_num;
	}

	public String getInstr_date() {
		return instr_date;
	}

	public void setInstr_date(String instr_date) {
		this.instr_date = instr_date;
	}

	public String getInv_reference() {
		return inv_reference;
	}

	public void setInv_reference(String inv_reference) {
		this.inv_reference = inv_reference;
	}

	public BigDecimal getInstr_amt() {
		return instr_amt;
	}

	public void setInstr_amt(BigDecimal instr_amt) {
		this.instr_amt = instr_amt;
	}

	public String getDr_cr_ind() {
		return dr_cr_ind;
	}

	public void setDr_cr_ind(String dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}

	public String getTran_date() {
		return tran_date;
	}

	public void setTran_date(String tran_date) {
		this.tran_date = tran_date;
	}

	public String getTran_id() {
		return tran_id;
	}

	public void setTran_id(String tran_id) {
		this.tran_id = tran_id;
	}

	public Integer getPart_tran_id() {
		return part_tran_id;
	}

	public void setPart_tran_id(Integer part_tran_id) {
		this.part_tran_id = part_tran_id;
	}

	public String getPayout_reference() {
		return payout_reference;
	}

	public void setPayout_reference(String payout_reference) {
		this.payout_reference = payout_reference;
	}

	public String getPymt_instr_ref() {
		return pymt_instr_ref;
	}

	public void setPymt_instr_ref(String pymt_instr_ref) {
		this.pymt_instr_ref = pymt_instr_ref;
	}

	public String getStatus_flg() {
		return status_flg;
	}

	public void setStatus_flg(String status_flg) {
		this.status_flg = status_flg;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getSeller_party_id() {
		return seller_party_id;
	}

	public void setSeller_party_id(String seller_party_id) {
		this.seller_party_id = seller_party_id;
	}

	public String getBuyer_party_id() {
		return buyer_party_id;
	}

	public void setBuyer_party_id(String buyer_party_id) {
		this.buyer_party_id = buyer_party_id;
	}

	public String getInstr_execution_date() {
		return instr_execution_date;
	}

	public void setInstr_execution_date(String instr_execution_date) {
		this.instr_execution_date = instr_execution_date;
	}

	public String getEvent_id() {
		return event_id;
	}

	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}

	public String getInv_id() {
		return inv_id;
	}

	public void setInv_id(String inv_id) {
		this.inv_id = inv_id;
	}

	public String getInv_date() {
		return inv_date;
	}

	public void setInv_date(String inv_date) {
		this.inv_date = inv_date;
	}

	public BigDecimal getInv_amt() {
		return inv_amt;
	}

	public void setInv_amt(BigDecimal inv_amt) {
		this.inv_amt = inv_amt;
	}
	
	
}
