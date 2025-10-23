package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "FINANCIAL_TRAN_DTL")

public class FTRAND implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -8102262677210590858L;
	private Date tran_date;
	private String tran_id;
	private Integer part_tran_id;
	private Character account_type;
	private String cr_dr_ind;
	private String account_id;
	private BigDecimal part_tran_amt;
	private BigDecimal debit_against_hold;
	private String hold_id;
	private String remarks;
	private Character status_flg;
	private BigDecimal promotional_bal;
	private String payout_reference;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	private BigDecimal bal_before_txn;
	private Character bal_dr_cr_ind;
	private BigDecimal limit_amt;
	private Character limit_amt_dr_cr_ind;
	private Integer mod_count;
	private String event_id;
	private String bank_acct_id;
	private Character consolidate_flg;
	private String payment_reference;
	@Id
	@Column(name="tran_date")
	public Date getTran_date() {
		return tran_date;
	}
	public void setTran_date(Date tran_date) {
		this.tran_date = tran_date;
	}
	@Id
	@Column(name="tran_id")
	public String getTran_id() {
		return tran_id;
	}
	public void setTran_id(String tran_id) {
		this.tran_id = tran_id;
	}
	@Id
	@Column(name="part_tran_id")
	public Integer getPart_tran_id() {
		return part_tran_id;
	}
	public void setPart_tran_id(Integer part_tran_id) {
		this.part_tran_id = part_tran_id;
	}
	@Column(name="tran_date")
	public Character getAccount_type() {
		return account_type;
	}
	public void setAccount_type(Character account_type) {
		this.account_type = account_type;
	}
	@Column(name="cr_dr_ind")
	public String getCr_dr_ind() {
		return cr_dr_ind;
	}
	public void setCr_dr_ind(String cr_dr_ind) {
		this.cr_dr_ind = cr_dr_ind;
	}
	@Column(name="account_id")
	public String getAccount_id() {
		return account_id;
	}
	public void setAccount_id(String account_id) {
		this.account_id = account_id;
	}
	@Column(name="part_tran_amt")
	public BigDecimal getPart_tran_amt() {
		return part_tran_amt;
	}
	public void setPart_tran_amt(BigDecimal part_tran_amt) {
		this.part_tran_amt = part_tran_amt;
	}
	@Column(name="debit_against_hold")
	public BigDecimal getDebit_against_hold() {
		return debit_against_hold;
	}
	public void setDebit_against_hold(BigDecimal debit_against_hold) {
		this.debit_against_hold = debit_against_hold;
	}
	@Column(name="hold_id")
	public String getHold_id() {
		return hold_id;
	}
	public void setHold_id(String hold_id) {
		this.hold_id = hold_id;
	}
	@Column(name="remarks")
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	@Column(name="status_flg")
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}
	@Column(name="promotional_bal")
	public BigDecimal getPromotional_bal() {
		return promotional_bal;
	}
	public void setPromotional_bal(BigDecimal promotional_bal) {
		this.promotional_bal = promotional_bal;
	}
	@Column(name="payout_reference")
	public String getPayout_reference() {
		return payout_reference;
	}
	public void setPayout_reference(String payout_reference) {
		this.payout_reference = payout_reference;
	}
	@Column(name="created_by")
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name="created_at")
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name="last_edited_by")
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Column(name="last_edited_at")
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Column(name="bal_before_txn")
	public BigDecimal getBal_before_txn() {
		return bal_before_txn;
	}
	public void setBal_before_txn(BigDecimal bal_before_txn) {
		this.bal_before_txn = bal_before_txn;
	}
	@Column(name="bal_dr_cr_ind")
	public Character getBal_dr_cr_ind() {
		return bal_dr_cr_ind;
	}
	public void setBal_dr_cr_ind(Character bal_dr_cr_ind) {
		this.bal_dr_cr_ind = bal_dr_cr_ind;
	}
	@Column(name="limit_amt")
	public BigDecimal getLimit_amt() {
		return limit_amt;
	}
	public void setLimit_amt(BigDecimal limit_amt) {
		this.limit_amt = limit_amt;
	}
	public Character getLimit_amt_dr_cr_ind() {
		return limit_amt_dr_cr_ind;
	}
	public void setLimit_amt_dr_cr_ind(Character limit_amt_dr_cr_ind) {
		this.limit_amt_dr_cr_ind = limit_amt_dr_cr_ind;
	}
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}
	public Character getConsolidate_flg() {
		return consolidate_flg;
	}
	public void setConsolidate_flg(Character consolidate_flg) {
		this.consolidate_flg = consolidate_flg;
	}
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	@Override
	public String toString() {
		return "FTRAND [tran_date=" + tran_date + ", tran_id=" + tran_id + ", part_tran_id=" + part_tran_id
				+ ", account_type=" + account_type + ", cr_dr_ind=" + cr_dr_ind + ", account_id=" + account_id
				+ ", part_tran_amt=" + part_tran_amt + ", debit_against_hold=" + debit_against_hold + ", hold_id="
				+ hold_id + ", remarks=" + remarks + ", status_flg=" + status_flg + ", promotional_bal="
				+ promotional_bal + ", payout_reference=" + payout_reference + ", created_by=" + created_by
				+ ", created_at=" + created_at + ", last_edited_by=" + last_edited_by + ", last_edited_at="
				+ last_edited_at + ", bal_before_txn=" + bal_before_txn + ", bal_dr_cr_ind=" + bal_dr_cr_ind
				+ ", limt_amt=" + limit_amt + ", limit_amt_dr_cr_ind=" + limit_amt_dr_cr_ind + ", mod_count=" + mod_count
				+ ", event_id=" + event_id + ", bank_acct_id=" + bank_acct_id + ", consolidate_flg=" + consolidate_flg
				+ ", payment_reference=" + payment_reference + "]";
	}
	
 }
