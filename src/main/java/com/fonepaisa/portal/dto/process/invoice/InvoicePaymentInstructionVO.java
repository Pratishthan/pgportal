package com.fonepaisa.portal.dto.process.invoice;

import java.math.BigDecimal;

import com.fonepaisa.portal.common.CommonUtil;

public class InvoicePaymentInstructionVO {
	private String instr_id;
	private String instr_date;
	private BigDecimal instr_amt;
	private String instr_type;
	private String pymt_mode;
	private String ext_instr_ref;
	private String agent_id;
	private String remarks;
	private String inv_instr_id;
	private BigDecimal wallet_amt;
	private String addnl_info;
	//Response field
	private String instr_exp_date;
	private String wallet_hold_id;
	
	public InvoicePaymentInstructionVO() {
		instr_id = "";
		instr_amt = new BigDecimal(0.0);
		instr_type = "";
		pymt_mode = "";
		ext_instr_ref = "";
		agent_id = "";
		remarks = "";
		inv_instr_id = "";
		instr_exp_date = "";
		wallet_amt = CommonUtil.initAmount();
		wallet_hold_id = "";
		addnl_info = "";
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

	public String getAgent_id() {
		return agent_id;
	}

	public void setAgent_id(String agent_id) {
		this.agent_id = agent_id;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getInstr_type() {
		return instr_type;
	}

	public void setInstr_type(String instr_type) {
		this.instr_type = instr_type;
	}

	public String getInv_instr_id() {
		return inv_instr_id;
	}

	public void setInv_instr_id(String inv_instr_id) {
		this.inv_instr_id = inv_instr_id;
	}

	public BigDecimal getWallet_amt() {
		return wallet_amt;
	}

	public void setWallet_amt(BigDecimal wallet_amt) {
		this.wallet_amt = wallet_amt;
	}

	public String getInstr_exp_date() {
		return instr_exp_date;
	}

	public void setInstr_exp_date(String instr_exp_date) {
		this.instr_exp_date = instr_exp_date;
	}

	public String getWallet_hold_id() {
		return wallet_hold_id;
	}

	public void setWallet_hold_id(String wallet_hold_id) {
		this.wallet_hold_id = wallet_hold_id;
	}

	public String getAddnl_info() {
		return addnl_info;
	}

	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}
	
	
}
