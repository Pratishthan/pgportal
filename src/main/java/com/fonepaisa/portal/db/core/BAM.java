package com.fonepaisa.portal.db.core;

import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;



@Entity
@Table(name = "BANK_ACCT_MASTER")
public class BAM {
	private String bank_acct_id;
	private String bank_id;
	private String bank_acct_number;
	private String bank_consumer_id;
	private String bank_acct_dtl;
	private Character acct_type;
	private String acct_name;
	private String merchant_id;
	private Double max_balance;
	private Integer inactivity_perd_days;
	private String bank_ifsc_code;
	private String bank_account_name;
	private String parent_bank_acct_id;
	private Double payout_threshold;
	private Character chk_bal_enabled;
	private String transfers_list;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	
	@Id
	@Column(name = "bank_acct_id") 
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}
	@Column(name = "bank_id") 
	public String getBank_id() {
		return bank_id;
	}
	public void setBank_id(String bank_id) {
		this.bank_id = bank_id;
	}
	@Column(name = "bank_acct_number") 
	public String getBank_acct_number() {
		return bank_acct_number;
	}
	public void setBank_acct_number(String bank_acct_number) {
		this.bank_acct_number = bank_acct_number;
	}
	@Column(name = "bank_consumer_id") 
	public String getBank_consumer_id() {
		return bank_consumer_id;
	}
	public void setBank_consumer_id(String bank_consumer_id) {
		this.bank_consumer_id = bank_consumer_id;
	}
	@Column(name = "bank_acct_dtl") 
	public String getBank_acct_dtl() {
		return bank_acct_dtl;
	}
	public void setBank_acct_dtl(String bank_acct_dtl) {
		this.bank_acct_dtl = bank_acct_dtl;
	}
	@Column(name = "acct_type") 
	public Character getAcct_type() {
		return acct_type;
	}
	public void setAcct_type(Character acct_type) {
		this.acct_type = acct_type;
	}
	@Column(name = "acct_name") 
	public String getAcct_name() {
		return acct_name;
	}
	public void setAcct_name(String acct_name) {
		this.acct_name = acct_name;
	}
	@Column(name = "merchant_id") 
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	@Column(name = "max_balance") 
	public Double getMax_balance() {
		return max_balance;
	}
	public void setMax_balance(Double max_balance) {
		this.max_balance = max_balance;
	}
	@Column(name = "inactivity_perd_days") 
	public Integer getInactivity_perd_days() {
		return inactivity_perd_days;
	}
	public void setInactivity_perd_days(Integer inactivity_perd_days) {
		this.inactivity_perd_days = inactivity_perd_days;
	}
	@Column(name = "bank_ifsc_code") 
	public String getBank_ifsc_code() {
		return bank_ifsc_code;
	}
	public void setBank_ifsc_code(String bank_ifsc_code) {
		this.bank_ifsc_code = bank_ifsc_code;
	}
	@Column(name = "bank_account_name") 
	public String getBank_account_name() {
		return bank_account_name;
	}
	public void setBank_account_name(String bank_account_name) {
		this.bank_account_name = bank_account_name;
	}
	@Column(name = "parent_bank_acct_id") 
	public String getParent_bank_acct_id() {
		return parent_bank_acct_id;
	}
	public void setParent_bank_acct_id(String parent_bank_acct_id) {
		this.parent_bank_acct_id = parent_bank_acct_id;
	}
	@Column(name = "payout_threshold") 
	public Double getPayout_threshold() {
		return payout_threshold;
	}
	public void setPayout_threshold(Double payout_threshold) {
		this.payout_threshold = payout_threshold;
	}
	@Column(name = "chk_bal_enabled")
	public Character getChk_bal_enabled() {
		return chk_bal_enabled;
	}
	public void setChk_bal_enabled(Character chk_bal_enabled) {
		this.chk_bal_enabled = chk_bal_enabled;
	}
	@Column(name="transfers_list")
	public String getTransfers_list() {
		return transfers_list;
	}
	public void setTransfers_list(String transfers_list) {
		this.transfers_list = transfers_list;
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
		return "BAM [bank_acct_id=" + bank_acct_id + ", bank_id=" + bank_id
				+ ", bank_acct_number=" + bank_acct_number
				+ ", bank_consumer_id=" + bank_consumer_id + ", bank_acct_dtl="
				+ bank_acct_dtl + ", acct_type=" + acct_type + ", acct_name="
				+ acct_name + ", merchant_id=" + merchant_id + ", max_balance="
				+ max_balance + ", inactivity_perd_days="
				+ inactivity_perd_days + ", bank_ifsc_code=" + bank_ifsc_code
				+ ", bank_account_name=" + bank_account_name
				+ ", parent_bank_acct_id=" + parent_bank_acct_id
				+ ", payout_threshold=" + payout_threshold
				+ ", chk_bal_enabled=" + chk_bal_enabled + "]";
	}
	
	
}
