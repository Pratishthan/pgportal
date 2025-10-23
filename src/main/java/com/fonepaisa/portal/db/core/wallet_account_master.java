package com.fonepaisa.portal.db.core;

import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name= "WALLET_ACCOUNT_MASTER")
public class wallet_account_master {
	private String wallet_acct_id;
	private String bank_acct_id;
	private String wallet_fmt_id;
	private String account_name;
	private Double acct_bal;
	private Character acct_bal_dr_cr_ind;
	private Double cash_back_bal;
	private Double bonus_bal;
	private Double total_credit_amt;
	private Double hold_bal;
	private Date last_tran_date;
	private Date dormant_date;
	private Character dormant_flg;
	private String user_id;
	private String instn_id;
	private Date acct_open_date;
	private Character acct_status;
	private String additional_dtl;
	private String bill_id;
	private Character cshout_allowed_flg;
	private Double limit_amt;
	private Character limit_amt_dr_cr_ind;
	private Date last_limit_reset_date;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	@Id
	@Column(name="wallet_acct_id")
	public String getWallet_acct_id() {
		return wallet_acct_id;
	}
	public void setWallet_acct_id(String wallet_acct_id) {
		this.wallet_acct_id = wallet_acct_id;
	}

	@Column(name="bank_acct_id")
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}

	@Column(name="wallet_fmt_id")
	public String getWallet_fmt_id() {
		return wallet_fmt_id;
	}
	public void setWallet_fmt_id(String wallet_fmt_id) {
		this.wallet_fmt_id = wallet_fmt_id;
	}

	@Column(name="account_name")
	public String getAccount_name() {
		return account_name;
	}
	public void setAccount_name(String account_name) {
		this.account_name = account_name;
	}

	@Column(name="acct_bal")
	public Double getAcct_bal() {
		return acct_bal;
	}
	public void setAcct_bal(Double acct_bal) {
		this.acct_bal = acct_bal;
	}

	@Column(name="acct_bal_dr_cr_ind")
	public Character getAcct_bal_dr_cr_ind() {
		return acct_bal_dr_cr_ind;
	}
	public void setAcct_bal_dr_cr_ind(Character acct_bal_dr_cr_ind) {
		this.acct_bal_dr_cr_ind = acct_bal_dr_cr_ind;
	}

	@Column(name="cash_back_bal")
	public Double getCash_back_bal() {
		return cash_back_bal;
	}
	public void setCash_back_bal(Double cash_back_bal) {
		this.cash_back_bal = cash_back_bal;
	}

	@Column(name="bonus_bal")
	public Double getBonus_bal() {
		return bonus_bal;
	}
	public void setBonus_bal(Double bonus_bal) {
		this.bonus_bal = bonus_bal;
	}

	@Column(name="total_credit_amt")
	public Double getTotal_credit_amt() {
		return total_credit_amt;
	}
	public void setTotal_credit_amt(Double total_credit_amt) {
		this.total_credit_amt = total_credit_amt;
	}

	@Column(name="hold_bal")
	public Double getHold_bal() {
		return hold_bal;
	}
	public void setHold_bal(Double hold_bal) {
		this.hold_bal = hold_bal;
	}

	@Column(name="last_tran_date")
	public Date getLast_tran_date() {
		return last_tran_date;
	}
	public void setLast_tran_date(Date last_tran_date) {
		this.last_tran_date = last_tran_date;
	}

	@Column(name="dormant_date")
	public Date getDormant_date() {
		return dormant_date;
	}
	public void setDormant_date(Date dormant_date) {
		this.dormant_date = dormant_date;
	}

	@Column(name="dormant_flg")
	public Character getDormant_flg() {
		return dormant_flg;
	}
	public void setDormant_flg(Character dormant_flg) {
		this.dormant_flg = dormant_flg;
	}

	@Column(name="user_id")
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}

	@Column(name="instn_id")
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}

	@Column(name="acct_open_date")
	public Date getAcct_open_date() {
		return acct_open_date;
	}
	public void setAcct_open_date(Date acct_open_date) {
		this.acct_open_date = acct_open_date;
	}

	 @Column(name="acct_status")
	 
	public Character getAcct_status() {
		return acct_status;
	}
	public void setAcct_status(Character acct_status) {
		this.acct_status = acct_status;
	}

	@Column(name="additional_dtl")
	public String getAdditional_dtl() {
		return additional_dtl;
	}
	public void setAdditional_dtl(String additional_dtl) {
		this.additional_dtl = additional_dtl;
	}

	@Column(name="bill_id")
	public String getBill_id() {
		return bill_id;
	}
	public void setBill_id(String bill_id) {
		this.bill_id = bill_id;
	}

	@Column(name="cshout_allowed_flg")
	public Character getCshout_allowed_flg() {
		return cshout_allowed_flg;
	}
	public void setCshout_allowed_flg(Character cshout_allowed_flg) {
		this.cshout_allowed_flg = cshout_allowed_flg;
	}

	@Column(name = "limit_amt")
	public Double getLimit_amt() {
		return limit_amt;
	}
	public void setLimit_amt(Double limit_amt) {
		this.limit_amt = limit_amt;
	}
	@Column(name = "limit_amt_dr_cr_ind")
	public Character getLimit_amt_dr_cr_ind() {
		return limit_amt_dr_cr_ind;
	}
	public void setLimit_amt_dr_cr_ind(Character limit_amt_dr_cr_ind) {
		this.limit_amt_dr_cr_ind = limit_amt_dr_cr_ind;
	}
	@Column(name = "last_limit_reset_date")
	public Date getLast_limit_reset_date() {
		return last_limit_reset_date;
	}
	public void setLast_limit_reset_date(Date last_limit_reset_date) {
		this.last_limit_reset_date = last_limit_reset_date;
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

}
