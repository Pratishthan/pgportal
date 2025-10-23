package com.fonepaisa.portal.dto.inquiry.invoice;

import java.math.BigDecimal;

public class InvoicePymtInstructionListVO {
	private String instr_id;
	private String instr_date;
	private BigDecimal orig_instr_amt;
	private BigDecimal instr_amt;
	private String dr_cr_ind;
	private String pymt_mode;
	private String ext_instr_ref;
	private String status_flg;
	private String remarks;
	private String seller_party_id;
	private String buyer_party_id;
	private String agent_id;
	private String verified_by;
	private String verified_date;
	private String verification_remarks;
	private String inv_instr_id;
	private String instr_exp_date;
	private String buyer_instn_id;
	private String buyer_name;
	private String seller_instn_id;
	
	public InvoicePymtInstructionListVO() {
		instr_id = "";
		instr_date = "";
		orig_instr_amt = new BigDecimal(0.0);
		instr_amt = new BigDecimal(0.0);
		dr_cr_ind = "";
		pymt_mode = "";
		ext_instr_ref = "";
		status_flg = "";
		remarks = "";
		seller_party_id = "";
		buyer_party_id = "";
		agent_id = "";
		verified_by = "";
		verified_date = "";
		verification_remarks = "";
		inv_instr_id = "";
		instr_exp_date = "";
		buyer_name = "";
		buyer_instn_id = "";
		seller_instn_id = "";
	}

	public String getInstr_id() {
		return instr_id;
	}

	public void setInstr_id(String instr_id) {
		this.instr_id = instr_id;
	}

	public String getInstr_date() {
		return instr_date;
	}

	public void setInstr_date(String instr_date) {
		this.instr_date = instr_date;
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

	public String getPymt_mode() {
		return pymt_mode;
	}

	public void setPymt_mode(String pymt_mode) {
		this.pymt_mode = pymt_mode;
	}

	public String getExt_instr_ref() {
		return ext_instr_ref;
	}

	public void setExt_instr_ref(String ext_instr_ref) {
		this.ext_instr_ref = ext_instr_ref;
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

	public String getAgent_id() {
		return agent_id;
	}

	public void setAgent_id(String agent_id) {
		this.agent_id = agent_id;
	}

	public String getVerified_by() {
		return verified_by;
	}

	public void setVerified_by(String verified_by) {
		this.verified_by = verified_by;
	}

	public String getVerified_date() {
		return verified_date;
	}

	public void setVerified_date(String verified_date) {
		this.verified_date = verified_date;
	}
	
	public String getVerification_remarks() {
		return verification_remarks;
	}

	public void setVerification_remarks(String verification_remarks) {
		this.verification_remarks = verification_remarks;
	}

	public BigDecimal getOrig_instr_amt() {
		return orig_instr_amt;
	}

	public void setOrig_instr_amt(BigDecimal orig_instr_amt) {
		this.orig_instr_amt = orig_instr_amt;
	}

	public String getInv_instr_id() {
		return inv_instr_id;
	}

	public void setInv_instr_id(String inv_instr_id) {
		this.inv_instr_id = inv_instr_id;
	}

	public String getInstr_exp_date() {
		return instr_exp_date;
	}

	public void setInstr_exp_date(String instr_exp_date) {
		this.instr_exp_date = instr_exp_date;
	}

	public String getBuyer_name() {
		return buyer_name;
	}

	public void setBuyer_name(String buyer_name) {
		this.buyer_name = buyer_name;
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
}
