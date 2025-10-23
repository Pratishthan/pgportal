package com.fonepaisa.portal.dto.common;

import java.math.BigDecimal;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class InvoiceTableData extends BatchProcessRecordDTO {

	private String inv_reference;
	private String inv_cre_date;
	private String buyer_party_id;
	private String seller_party_id;
	private String buyer_instn_id;
	private String buyer_name;
	private String inv_id;
	private BigDecimal inv_amt;
	private String inv_date;
	private BigDecimal tax_amt1;
	private BigDecimal tax_amt2;
	private BigDecimal tds_amt;
	private BigDecimal total_inv_amt;
	private BigDecimal chrg_amt;
	private String chrg_date;
	private String due_date;
	private Character status_flg;
	private BigDecimal pending_amt;
	private BigDecimal paid_amt;
	private String remarks;
	private String last_status_update_date;
	private String raised_by_user_id;
	private String raised_by_instn_id;
	private String inv_item_details;
	private Character ack_flag;
	private String ack_by_user_id;
	private String ack_date; 
	private Integer mod_count;
	private String created_by;
	private String created_at;
	private String last_edited_by;
	private String last_edited_at;
	private BigDecimal tot_instr_amt;

	public InvoiceTableData() {
		inv_reference = "";
		inv_cre_date = "";
		buyer_party_id = "";
		seller_party_id = "";
		buyer_instn_id = "";
		buyer_name = "";
		inv_id = "";
		inv_amt = new BigDecimal(0.0);
		inv_date= "";
		tax_amt1 = new BigDecimal(0.0);
		tax_amt2 = new BigDecimal(0.0);
		tds_amt = new BigDecimal(0.0);
		total_inv_amt = new BigDecimal(0.0);
		chrg_amt = new BigDecimal(0.0);
		pending_amt = new BigDecimal(0.0);
		paid_amt = new BigDecimal(0.0);
		remarks = "";
		raised_by_user_id="";
		raised_by_instn_id="";
		ack_by_user_id = "";
		ack_date = "";
		mod_count = 0;
		created_by = "";
		last_edited_by = "";
		created_at = "";
		last_edited_at = "";
		tot_instr_amt = new BigDecimal(0.0);
	}

	public String getInv_reference() {
		return inv_reference;
	}

	public void setInv_reference(String inv_reference) {
		this.inv_reference = inv_reference;
	}

	public String getInv_cre_date() {
		return inv_cre_date;
	}

	public void setInv_cre_date(String inv_cre_date) {
		this.inv_cre_date = inv_cre_date;
	}

	public String getBuyer_party_id() {
		return buyer_party_id;
	}

	public void setBuyer_party_id(String buyer_party_id) {
		this.buyer_party_id = buyer_party_id;
	}

	public String getSeller_party_id() {
		return seller_party_id;
	}

	public void setSeller_party_id(String seller_party_id) {
		this.seller_party_id = seller_party_id;
	}
	
	public String getBuyer_instn_id() {
		return buyer_instn_id;
	}

	public void setBuyer_instn_id(String buyer_instn_id) {
		this.buyer_instn_id = buyer_instn_id;
	}

	public String getBuyer_name() {
		return buyer_name;
	}

	public void setBuyer_name(String buyer_name) {
		this.buyer_name = buyer_name;
	}

	public String getInv_id() {
		return inv_id;
	}

	public void setInv_id(String inv_id) {
		this.inv_id = inv_id;
	}

	public BigDecimal getInv_amt() {
		return inv_amt;
	}

	public void setInv_amt(BigDecimal inv_amt) {
		this.inv_amt = inv_amt;
	}

	public String getInv_date() {
		return inv_date;
	}

	public void setInv_date(String inv_date) {
		this.inv_date = inv_date;
	}

	public BigDecimal getTax_amt1() {
		return tax_amt1;
	}

	public void setTax_amt1(BigDecimal tax_amt1) {
		this.tax_amt1 = tax_amt1;
	}

	public BigDecimal getTax_amt2() {
		return tax_amt2;
	}

	public void setTax_amt2(BigDecimal tax_amt2) {
		this.tax_amt2 = tax_amt2;
	}

	public BigDecimal getTds_amt() {
		return tds_amt;
	}

	public void setTds_amt(BigDecimal tds_amt) {
		this.tds_amt = tds_amt;
	}

	public BigDecimal getTotal_inv_amt() {
		return total_inv_amt;
	}

	public void setTotal_inv_amt(BigDecimal total_inv_amt) {
		this.total_inv_amt = total_inv_amt;
	}

	public BigDecimal getChrg_amt() {
		return chrg_amt;
	}

	public void setChrg_amt(BigDecimal chrg_amt) {
		this.chrg_amt = chrg_amt;
	}

	public String getChrg_date() {
		return chrg_date;
	}

	public void setChrg_date(String chrg_date) {
		this.chrg_date = chrg_date;
	}

	public String getDue_date() {
		return due_date;
	}

	public void setDue_date(String due_date) {
		this.due_date = due_date;
	}

	public Character getStatus_flg() {
		return status_flg;
	}

	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}

	public BigDecimal getPending_amt() {
		return pending_amt;
	}

	public void setPending_amt(BigDecimal pending_amt) {
		this.pending_amt = pending_amt;
	}

	public BigDecimal getPaid_amt() {
		return paid_amt;
	}

	public void setPaid_amt(BigDecimal paid_amt) {
		this.paid_amt = paid_amt;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getLast_status_update_date() {
		return last_status_update_date;
	}

	public void setLast_status_update_date(String last_status_update_date) {
		this.last_status_update_date = last_status_update_date;
	}

	public String getRaised_by_user_id() {
		return raised_by_user_id;
	}

	public void setRaised_by_user_id(String raised_by_user_id) {
		this.raised_by_user_id = raised_by_user_id;
	}

	public String getRaised_by_instn_id() {
		return raised_by_instn_id;
	}

	public void setRaised_by_instn_id(String raised_by_instn_id) {
		this.raised_by_instn_id = raised_by_instn_id;
	}

	public String getInv_item_details() {
		return inv_item_details;
	}

	public void setInv_item_details(String inv_item_details) {
		this.inv_item_details = inv_item_details;
	}

	public Character getAck_flag() {
		return ack_flag;
	}

	public void setAck_flag(Character ack_flag) {
		this.ack_flag = ack_flag;
	}

	public String getAck_by_user_id() {
		return ack_by_user_id;
	}

	public void setAck_by_user_id(String ack_by_user_id) {
		this.ack_by_user_id = ack_by_user_id;
	}

	public String getAck_date() {
		return ack_date;
	}

	public void setAck_date(String ack_date) {
		this.ack_date = ack_date;
	}

	public Integer getMod_count() {
		return mod_count;
	}

	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}

	public String getCreated_by() {
		return created_by;
	}

	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}

	public String getCreated_at() {
		return created_at;
	}

	public void setCreated_at(String created_at) {
		this.created_at = created_at;
	}

	public String getLast_edited_by() {
		return last_edited_by;
	}

	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}

	public String getLast_edited_at() {
		return last_edited_at;
	}

	public void setLast_edited_at(String last_edited_at) {
		this.last_edited_at = last_edited_at;
	}

	public BigDecimal getTot_instr_amt() {
		return tot_instr_amt;
	}

	public void setTot_instr_amt(BigDecimal tot_instr_amt) {
		this.tot_instr_amt = tot_instr_amt;
	}
	
	
}
