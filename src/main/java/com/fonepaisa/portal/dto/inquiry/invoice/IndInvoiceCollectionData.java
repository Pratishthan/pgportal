package com.fonepaisa.portal.dto.inquiry.invoice;

import java.math.BigDecimal;

import com.fonepaisa.portal.common.CommonUtil;

public class IndInvoiceCollectionData {

	private String inv_srl_num; 
	private String inv_ref; 
	private BigDecimal inv_instr_amt; 
	private Character inv_instr_amt_dr_cr_ind; 
	private String inv_id; 
	private BigDecimal inv_orig_amt; 
	private String inv_date;

	public IndInvoiceCollectionData() {
		inv_srl_num = ""; 
		inv_ref = ""; 
		inv_instr_amt = CommonUtil.initAmount(); 
		inv_id = ""; 
		inv_orig_amt = CommonUtil.initAmount(); 
		inv_date = "";
	}
	public String getInv_srl_num() {
		return inv_srl_num;
	}
	public void setInv_srl_num(String inv_srl_num) {
		this.inv_srl_num = inv_srl_num;
	}
	public String getInv_ref() {
		return inv_ref;
	}
	public void setInv_ref(String inv_ref) {
		this.inv_ref = inv_ref;
	}
	public BigDecimal getInv_instr_amt() {
		return inv_instr_amt;
	}
	public void setInv_instr_amt(BigDecimal inv_instr_amt) {
		this.inv_instr_amt = inv_instr_amt;
	}
	public Character getInv_instr_amt_dr_cr_ind() {
		return inv_instr_amt_dr_cr_ind;
	}
	public void setInv_instr_amt_dr_cr_ind(Character inv_instr_amt_dr_cr_ind) {
		this.inv_instr_amt_dr_cr_ind = inv_instr_amt_dr_cr_ind;
	}
	public String getInv_id() {
		return inv_id;
	}
	public void setInv_id(String inv_id) {
		this.inv_id = inv_id;
	}
	public BigDecimal getInv_orig_amt() {
		return inv_orig_amt;
	}
	public void setInv_orig_amt(BigDecimal inv_orig_amt) {
		this.inv_orig_amt = inv_orig_amt;
	}
	public String getInv_date() {
		return inv_date;
	}
	public void setInv_date(String inv_date) {
		this.inv_date = inv_date;
	}
	
	
	

}
