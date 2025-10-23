package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "INVOICE_TABLE")
public class InvoiceTable implements Serializable {
	private static final long serialVersionUID = 6208761226782992049L;

	@Id
	@Column(name = "inv_reference")
	private String inv_reference;

	@Id
	@Column(name = "inv_cre_date")
	private Date inv_cre_date;

	@Column(name = "buyer_party_id")
	private String buyer_party_id;

	@Column(name = "seller_party_id")
	private String seller_party_id;

	@Column(name = "inv_id")
	private String inv_id;

	@Column(name = "inv_amt")
	private BigDecimal inv_amt;

	@Column(name = "inv_date")
	private Date inv_date;

	@Column(name = "due_date")
	private Date due_date;

	@Column(name = "total_inv_amt")
	private BigDecimal total_inv_amt;

	@Lob
	@Column(name = "inv_item_details")
	private String inv_item_details;

	@Column(name = "remarks")
	private String remarks;

	@Column(name = "tax_amt1")
	private BigDecimal tax_amt1;

	@Column(name = "tax_amt2")
	private BigDecimal tax_amt2;

	@Column(name = "tds_amt")
	private BigDecimal tds_amt;

	@Column(name = "chrg_amt")
	private BigDecimal chrg_amt;

	@Column(name = "chrg_date")
	private Date chrg_date;

	@Column(name = "status_flg")
	// Status_flg is made as String to handle array list cast exception but in
	// db its a char
	private String status_flg;

	@Column(name = "pending_amt")
	private BigDecimal pending_amt;

	@Column(name = "paid_amt")
	private BigDecimal paid_amt;

	@Column(name = "last_status_update_date")
	private Date last_status_update_date;

	@Column(name = "raised_by_user_id")
	private String raised_by_user_id;

	@Column(name = "raised_by_instn_id")
	private String raised_by_instn_id;
	
	@Column(name = "ack_flag")
	private Character ack_flag;
	
	@Column(name = "ack_by_user_id")
	private String ack_by_user_id;
	
	@Column(name = "ack_date")
	private Date ack_date;
	
	@Version
	@Column(name = "mod_count")
	private Integer mod_count;

	@Column(name = "created_by")
	private String created_by;

	@Column(name = "created_at")
	private Date created_at;

	@Column(name = "last_edited_by")
	private String last_edited_by;

	@Column(name = "last_edited_at")
	private Date last_edited_at;

	public InvoiceTable() {
		inv_reference = "";
		inv_cre_date = new Date(System.currentTimeMillis());
		buyer_party_id = "";
		seller_party_id = "";
		inv_amt = new BigDecimal(0.0);
		inv_date = new Date(System.currentTimeMillis());
		tax_amt1 = new BigDecimal(0.0);
		tax_amt2 = new BigDecimal(0.0);
		tds_amt = new BigDecimal(0.0);
		total_inv_amt = new BigDecimal(0.0);
		chrg_amt = new BigDecimal(0.0);
		pending_amt = new BigDecimal(0.0);
		paid_amt = new BigDecimal(0.0);
		inv_id = "";
		raised_by_user_id = "";
		raised_by_instn_id = "";
		ack_by_user_id = "";
		inv_id = "";
		remarks = "";
		mod_count = 0;
		created_by = "";
		last_edited_by = "";
		created_at = new Date(System.currentTimeMillis());
		last_edited_at = new Date(System.currentTimeMillis());
	}

	public String getInv_reference() {
		return inv_reference;
	}

	public void setInv_reference(String inv_reference) {
		this.inv_reference = inv_reference;
	}

	public Date getInv_cre_date() {
		return inv_cre_date;
	}

	public void setInv_cre_date(Date inv_cre_date) {
		this.inv_cre_date = inv_cre_date;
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

	public Date getInv_date() {
		return inv_date;
	}

	public void setInv_date(Date inv_date) {
		this.inv_date = inv_date;
	}

	public Date getDue_date() {
		return due_date;
	}

	public void setDue_date(Date due_date) {
		this.due_date = due_date;
	}

	public BigDecimal getTotal_inv_amt() {
		return total_inv_amt;
	}

	public void setTotal_inv_amt(BigDecimal total_inv_amt) {
		this.total_inv_amt = total_inv_amt;
	}

	public String getInv_item_details() {
		return inv_item_details;
	}

	public void setInv_item_details(String inv_item_details) {
		this.inv_item_details = inv_item_details;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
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

	public BigDecimal getChrg_amt() {
		return chrg_amt;
	}

	public void setChrg_amt(BigDecimal chrg_amt) {
		this.chrg_amt = chrg_amt;
	}

	public Date getChrg_date() {
		return chrg_date;
	}

	public void setChrg_date(Date chrg_date) {
		this.chrg_date = chrg_date;
	}

	public String getStatus_flg() {
		return status_flg;
	}

	public void setStatus_flg(String status_flg) {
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

	public Date getLast_status_update_date() {
		return last_status_update_date;
	}

	public void setLast_status_update_date(Date last_status_update_date) {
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

	public Date getAck_date() {
		return ack_date;
	}

	public void setAck_date(Date ack_date) {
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

	public Date getCreated_at() {
		return created_at;
	}

	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}

	public String getLast_edited_by() {
		return last_edited_by;
	}

	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}

	public Date getLast_edited_at() {
		return last_edited_at;
	}

	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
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
}
