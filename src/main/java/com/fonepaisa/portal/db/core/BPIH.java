package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Blob;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "BPIH")
public class BPIH implements Serializable{

	private static final long serialVersionUID = 1L;
	private String batch_id;
	private Character transfer_type;
	private String bank_acct_id;
	private Date transfer_date;
	private Double total_tran_amt;
	private Character tran_amt_dr_cr_ind;
	private String event_id;
	private String filename;
	private Integer tran_count;
	private Double tot_tdr;
	private Double tot_tax_amt;
	private Blob addnl_info;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;

	
	@Id
	@Column(name = "batch_id")
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	@Id
	@Column(name = "transfer_type")
	public Character getTransfer_type() {
		return transfer_type;
	}
	public void setTransfer_type(Character transfer_type) {
		this.transfer_type = transfer_type;
	}
	@Column(name = "bank_acct_id")
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}
	@Column(name = "transfer_date")
	public Date getTransfer_date() {
		return transfer_date;
	}
	public void setTransfer_date(Date transfer_date) {
		this.transfer_date = transfer_date;
	}
	@Column(name = "total_tran_amt")
	public Double getTotal_tran_amt() {
		return total_tran_amt;
	}
	public void setTotal_tran_amt(Double total_tran_amt) {
		this.total_tran_amt = total_tran_amt;
	}
	@Column(name = "tran_amt_dr_cr_ind")
	public Character getTran_amt_dr_cr_ind() {
		return tran_amt_dr_cr_ind;
	}
	public void setTran_amt_dr_cr_ind(Character tran_amt_dr_cr_ind) {
		this.tran_amt_dr_cr_ind = tran_amt_dr_cr_ind;
	}
	@Column(name = "event_id")
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	@Column(name = "filename")
	public String getFilename() {
		return filename;
	}
	public void setFilename(String filename) {
		this.filename = filename;
	}
	@Column(name = "tran_count")
	public Integer getTran_count() {
		return tran_count;
	}
	public void setTran_count(Integer tran_count) {
		this.tran_count = tran_count;
	}
	@Column(name = "tot_tdr")
	public Double getTot_tdr() {
		return tot_tdr;
	}
	public void setTot_tdr(Double tot_tdr) {
		this.tot_tdr = tot_tdr;
	}
	@Column(name = "tot_tax_amt")
	public Double getTot_tax_amt() {
		return tot_tax_amt;
	}
	public void setTot_tax_amt(Double tot_tax_amt) {
		this.tot_tax_amt = tot_tax_amt;
	}
	@Column(name = "addnl_info")
	public Blob getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(Blob addnl_info) {
		this.addnl_info = addnl_info;
	}
	@Version
	@Column(name = "mod_count")
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	@Column(name = "created_by")
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "created_at")
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name = "last_edited_by")
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Column(name = "last_edited_at")
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Override
	public String toString() {
		return "BPIH [batch_id=" + batch_id + ", transfer_type=" + transfer_type + ", bank_acct_id=" + bank_acct_id
				+ ", transfer_date=" + transfer_date + ", total_tran_amt=" + total_tran_amt + ", tran_amt_dr_cr_ind="
				+ tran_amt_dr_cr_ind + ", event_id=" + event_id + ", filename=" + filename + ", tran_count="
				+ tran_count + ", tot_tdr=" + tot_tdr + ", tot_tax_amt=" + tot_tax_amt + ", addnl_info=" + addnl_info
				+ ", mod_count=" + mod_count + ", created_by=" + created_by + ", created_at=" + created_at
				+ ", last_edited_by=" + last_edited_by + ", last_edited_at=" + last_edited_at + "]";
	}
	
	

}
