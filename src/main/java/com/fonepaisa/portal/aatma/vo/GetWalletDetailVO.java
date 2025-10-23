package com.fonepaisa.portal.aatma.vo;

import java.math.BigDecimal;

public class GetWalletDetailVO {
	private String msg_hash;
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String wallet_fmt_id;
	private String wallet_acct_id;
	private BigDecimal avail_bal;
	private String dr_cr_ind;
	private BigDecimal hold_bal;
	private String hold_id;
	private Character dormant_flg;
	private Character acct_status;
	private String additional_dtl;
	private String last_tran_date;
	private String bank_acct_id;
	private String response_code;
	private String response_display_message;
	private BigDecimal acct_bal;
	
	public BigDecimal getAcct_bal() {
		return acct_bal;
	}
	public void setAcct_bal(BigDecimal acct_bal) {
		this.acct_bal = acct_bal;
	}
	public String getMsg_hash() {
		return msg_hash;
	}
	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getWallet_fmt_id() {
		return wallet_fmt_id;
	}
	public void setWallet_fmt_id(String wallet_fmt_id) {
		this.wallet_fmt_id = wallet_fmt_id;
	}
	public String getWallet_acct_id() {
		return wallet_acct_id;
	}
	public void setWallet_acct_id(String wallet_acct_id) {
		this.wallet_acct_id = wallet_acct_id;
	}
	public BigDecimal getAvail_bal() {
		return avail_bal;
	}
	public void setAvail_bal(BigDecimal avail_bal) {
		this.avail_bal = avail_bal;
	}
	public String getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(String dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	public BigDecimal getHold_bal() {
		return hold_bal;
	}
	public void setHold_bal(BigDecimal hold_bal) {
		this.hold_bal = hold_bal;
	}
	public String getHold_id() {
		return hold_id;
	}
	public void setHold_id(String hold_id) {
		this.hold_id = hold_id;
	}
	public Character getDormant_flg() {
		return dormant_flg;
	}
	public void setDormant_flg(Character dormant_flg) {
		this.dormant_flg = dormant_flg;
	}
	public Character getAcct_status() {
		return acct_status;
	}
	public void setAcct_status(Character acct_status) {
		this.acct_status = acct_status;
	}
	public String getAdditional_dtl() {
		return additional_dtl;
	}
	public void setAdditional_dtl(String additional_dtl) {
		this.additional_dtl = additional_dtl;
	}
	public String getLast_tran_date() {
		return last_tran_date;
	}
	public void setLast_tran_date(String last_tran_date) {
		this.last_tran_date = last_tran_date;
	}
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}
	public String getResponse_code() {
		return response_code;
	}
	public void setResponse_code(String response_code) {
		this.response_code = response_code;
	}
	public String getResponse_display_message() {
		return response_display_message;
	}
	public void setResponse_display_message(String response_display_message) {
		this.response_display_message = response_display_message;
	}
	
	
}
