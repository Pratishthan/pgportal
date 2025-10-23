package com.fonepaisa.portal.dto.process;

public class ProcessAcctHoldDTO {
	private String txn_type; 
	private String instn_id; 
	private String user_instn_id; 
	private String user_id; 
	private String fmt_user_id; 
	private Character acct_type; 
	private String acct_id; 
	private String acct_fmt_id; 
	private String bank_acct_id; 
	private String hold_type; 
	private double hold_amt; 
	private Character trial_flg; 
	private double acct_bal; 
	private String hold_reason; 
	private String tran_date; 
	private String tran_id; 
	private Integer part_tran_id; 
	private String hold_id; 
	private String hold_date; 
	private String response_code; 
	private String response_display_message;
	
	public ProcessAcctHoldDTO() {
		super();
		this.txn_type = "";
		this.instn_id = "";
		this.user_instn_id = "";
		this.user_id = "";
		this.fmt_user_id = "";
		this.acct_type = '\0';
		this.acct_id = "";
		this.acct_fmt_id = "";
		this.bank_acct_id = "";
		this.hold_type = "";
		this.hold_amt = 0;
		this.trial_flg = '\0';
		this.acct_bal = 0;
		this.hold_reason = "";
		this.tran_date = "";
		this.tran_id = "";
		this.part_tran_id = 0;
		this.hold_id = "";
		this.hold_date = "";
		this.response_code = "";
		this.response_display_message = "";
	}
	public String getTxn_type() {
		return txn_type;
	}
	public void setTxn_type(String txn_type) {
		this.txn_type = txn_type;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getUser_instn_id() {
		return user_instn_id;
	}
	public void setUser_instn_id(String user_instn_id) {
		this.user_instn_id = user_instn_id;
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
	public Character getAcct_type() {
		return acct_type;
	}
	public void setAcct_type(Character acct_type) {
		this.acct_type = acct_type;
	}
	public String getAcct_id() {
		return acct_id;
	}
	public void setAcct_id(String acct_id) {
		this.acct_id = acct_id;
	}
	public String getAcct_fmt_id() {
		return acct_fmt_id;
	}
	public void setAcct_fmt_id(String acct_fmt_id) {
		this.acct_fmt_id = acct_fmt_id;
	}
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}
	public String getHold_type() {
		return hold_type;
	}
	public void setHold_type(String hold_type) {
		this.hold_type = hold_type;
	}
	public double getHold_amt() {
		return hold_amt;
	}
	public void setHold_amt(double hold_amt) {
		this.hold_amt = hold_amt;
	}
	public Character getTrial_flg() {
		return trial_flg;
	}
	public void setTrial_flg(Character trial_flg) {
		this.trial_flg = trial_flg;
	}
	public double getAcct_bal() {
		return acct_bal;
	}
	public void setAcct_bal(double acct_bal) {
		this.acct_bal = acct_bal;
	}
	public String getHold_reason() {
		return hold_reason;
	}
	public void setHold_reason(String hold_reason) {
		this.hold_reason = hold_reason;
	}
	public String getTran_date() {
		return tran_date;
	}
	public void setTran_date(String tran_date) {
		this.tran_date = tran_date;
	}
	public String getTran_id() {
		return tran_id;
	}
	public void setTran_id(String tran_id) {
		this.tran_id = tran_id;
	}
	public Integer getPart_tran_id() {
		return part_tran_id;
	}
	public void setPart_tran_id(Integer part_tran_id) {
		this.part_tran_id = part_tran_id;
	}
	public String getHold_id() {
		return hold_id;
	}
	public void setHold_id(String hold_id) {
		this.hold_id = hold_id;
	}
	public String getHold_date() {
		return hold_date;
	}
	public void setHold_date(String hold_date) {
		this.hold_date = hold_date;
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
