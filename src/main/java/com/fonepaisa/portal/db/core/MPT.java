package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "MERCHANT_PAYOUT_DTL_TBL")
public class MPT implements Serializable{

	private static final long serialVersionUID = -3124491242650388041L;
	private String merchant_id;
	private Date last_payout_date;
	private Double last_payout_amt;
	private Double last_wallet_payout_amt;
	private String payout_bank_acct_id;
	private String payout_freq_type;
	private int payout_freq_day;
	private int payout_freq_offset;
	private String payout_to_wallet;
	private Character payout_transfer_type;
	private Date last_carried_fwd_date_nodal;
	private Double last_carried_fwd_amt_nodal;
	private String carried_fwd_amt_nodal_ind;
	private String bene_code;
	private int mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	private Date last_carried_fwd_date_escrow;
	private Double last_carried_fwd_amt_escrow;
	private String carried_fwd_amt_escrow_ind;
	private Character block_payout_flg;
	private Date block_from_date;
	private Date unblock_from_date;
	@Id
	@Column(name = "merchant_id")
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	@Column(name = "last_payout_date")
	public Date getLast_payout_date() {
		return last_payout_date;
	}
	public void setLast_payout_date(Date last_payout_date) {
		this.last_payout_date = last_payout_date;
	}
	@Column(name = "last_payout_amt")
	public Double getLast_payout_amt() {
		return last_payout_amt;
	}
	public void setLast_payout_amt(Double last_payout_amt) {
		this.last_payout_amt = last_payout_amt;
	}
	@Column(name = "last_wallet_payout_amt")
	public Double getLast_wallet_payout_amt() {
		return last_wallet_payout_amt;
	}
	public void setLast_wallet_payout_amt(Double last_wallet_payout_amt) {
		this.last_wallet_payout_amt = last_wallet_payout_amt;
	}
	@Column(name = "payout_bank_acct_id")
	public String getPayout_bank_acct_id() {
		return payout_bank_acct_id;
	}
	public void setPayout_bank_acct_id(String payout_bank_acct_id) {
		this.payout_bank_acct_id = payout_bank_acct_id;
	}
	@Column(name = "payout_freq_type")
	public String getPayout_freq_type() {
		return payout_freq_type;
	}
	public void setPayout_freq_type(String payout_freq_type) {
		this.payout_freq_type = payout_freq_type;
	}
	@Column(name = "payout_freq_day")
	public int getPayout_freq_day() {
		return payout_freq_day;
	}
	public void setPayout_freq_day(int payout_freq_day) {
		this.payout_freq_day = payout_freq_day;
	}
	@Column(name = "payout_freq_offset")
	public int getPayout_freq_offset() {
		return payout_freq_offset;
	}
	public void setPayout_freq_offset(int payout_freq_offset) {
		this.payout_freq_offset = payout_freq_offset;
	}
	@Column(name = "payout_to_wallet")
	public String getPayout_to_wallet() {
		return payout_to_wallet;
	}
	public void setPayout_to_wallet(String payout_to_wallet) {
		this.payout_to_wallet = payout_to_wallet;
	}
	@Column(name = "payout_transfer_type")
	public Character getPayout_transfer_type() {
		return payout_transfer_type;
	}
	public void setPayout_transfer_type(Character payout_transfer_type) {
		this.payout_transfer_type = payout_transfer_type;
	}
	@Column(name = "last_carried_fwd_date_nodal")
	public Date getLast_carried_fwd_date_nodal() {
		return last_carried_fwd_date_nodal;
	}
	public void setLast_carried_fwd_date_nodal(Date last_carried_fwd_date_nodal) {
		this.last_carried_fwd_date_nodal = last_carried_fwd_date_nodal;
	}
	@Column(name = "last_carried_fwd_amt_nodal")
	public Double getLast_carried_fwd_amt_nodal() {
		return last_carried_fwd_amt_nodal;
	}
	public void setLast_carried_fwd_amt_nodal(Double last_carried_fwd_amt_nodal) {
		this.last_carried_fwd_amt_nodal = last_carried_fwd_amt_nodal;
	}
	@Column(name = "carried_fwd_amt_nodal_ind")
	public String getCarried_fwd_amt_nodal_ind() {
		return carried_fwd_amt_nodal_ind;
	}
	public void setCarried_fwd_amt_nodal_ind(String carried_fwd_amt_nodal_ind) {
		this.carried_fwd_amt_nodal_ind = carried_fwd_amt_nodal_ind;
	}
	@Column(name = "bene_code")
	public String getBene_code() {
		return bene_code;
	}
	public void setBene_code(String bene_code) {
		this.bene_code = bene_code;
	}
	@Column(name = "mod_count")
	public int getMod_count() {
		return mod_count;
	}
	public void setMod_count(int mod_count) {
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
	@Column(name = "last_carried_fwd_date_escrow")
	public Date getLast_carried_fwd_date_escrow() {
		return last_carried_fwd_date_escrow;
	}
	public void setLast_carried_fwd_date_escrow(Date last_carried_fwd_date_escrow) {
		this.last_carried_fwd_date_escrow = last_carried_fwd_date_escrow;
	}
	@Column(name = "last_carried_fwd_amt_escrow")
	public Double getLast_carried_fwd_amt_escrow() {
		return last_carried_fwd_amt_escrow;
	}
	public void setLast_carried_fwd_amt_escrow(Double last_carried_fwd_amt_escrow) {
		this.last_carried_fwd_amt_escrow = last_carried_fwd_amt_escrow;
	}
	@Column(name = "carried_fwd_amt_escrow_ind")
	public String getCarried_fwd_amt_escrow_ind() {
		return carried_fwd_amt_escrow_ind;
	}
	public void setCarried_fwd_amt_escrow_ind(String carried_fwd_amt_escrow_ind) {
		this.carried_fwd_amt_escrow_ind = carried_fwd_amt_escrow_ind;
	}
	@Column(name = "block_payout_flg")
	public Character getBlock_payout_flg() {
		return block_payout_flg;
	}
	public void setBlock_payout_flg(Character block_payout_flg) {
		this.block_payout_flg = block_payout_flg;
	}
	@Column(name = "block_from_date")
	public Date getBlock_from_date() {
		return block_from_date;
	}
	public void setBlock_from_date(Date block_from_date) {
		this.block_from_date = block_from_date;
	}
	@Column(name = "unblock_from_date")
	public Date getUnblock_from_date() {
		return unblock_from_date;
	}
	public void setUnblock_from_date(Date unblock_from_date) {
		this.unblock_from_date = unblock_from_date;
	}
	
	
}