package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.FileMaintenanceDTO;

public class FetchWalletDetailsDTO extends FileMaintenanceDTO{
	private String wallet_acct_id;
	private String wallet_fmt_id;
	private Double wallet_acct_bal;
	private String wallet_user_id;
	private String wallet_cshout_allowed_flg;
	private String mobile_no;
	private String status;
	private String instn_id;
	private String email;
	private String fmt_user_id;
	private String user_first_name;
	private String last_first_name;
	private String merchant_id;
	
	public FetchWalletDetailsDTO(){
		super();
		wallet_acct_id = "";
		wallet_fmt_id = "";
		wallet_acct_bal = 0.0;
		wallet_user_id = "";
		wallet_cshout_allowed_flg = "";
		mobile_no = "";
		status = "";
		instn_id = "";
		email = "";
		fmt_user_id = "";
		user_first_name = "";
		last_first_name = "";
		merchant_id = "";		
	}

	public String getWallet_acct_id() {
		return wallet_acct_id;
	}

	public void setWallet_acct_id(String wallet_acct_id) {
		this.wallet_acct_id = wallet_acct_id;
	}

	public String getWallet_fmt_id() {
		return wallet_fmt_id;
	}

	public void setWallet_fmt_id(String wallet_fmt_id) {
		this.wallet_fmt_id = wallet_fmt_id;
	}

	public Double getWallet_acct_bal() {
		return wallet_acct_bal;
	}

	public void setWallet_acct_bal(Double wallet_acct_bal) {
		this.wallet_acct_bal = wallet_acct_bal;
	}

	public String getWallet_user_id() {
		return wallet_user_id;
	}

	public void setWallet_user_id(String wallet_user_id) {
		this.wallet_user_id = wallet_user_id;
	}

	public String getWallet_cshout_allowed_flg() {
		return wallet_cshout_allowed_flg;
	}

	public void setWallet_cshout_allowed_flg(String wallet_cshout_allowed_flg) {
		this.wallet_cshout_allowed_flg = wallet_cshout_allowed_flg;
	}

	public String getMobile_no() {
		return mobile_no;
	}

	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getInstn_id() {
		return instn_id;
	}

	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getFmt_user_id() {
		return fmt_user_id;
	}

	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}

	public String getUser_first_name() {
		return user_first_name;
	}

	public void setUser_first_name(String user_first_name) {
		this.user_first_name = user_first_name;
	}

	public String getLast_first_name() {
		return last_first_name;
	}

	public void setLast_first_name(String last_first_name) {
		this.last_first_name = last_first_name;
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	@Override
	public String toString() {
		return "FetchWalletDetailsDTO [wallet_acct_id=" + wallet_acct_id + ", wallet_fmt_id=" + wallet_fmt_id
				+ ", wallet_acct_bal=" + wallet_acct_bal + ", wallet_user_id=" + wallet_user_id
				+ ", wallet_cshout_allowed_flg=" + wallet_cshout_allowed_flg + ", mobile_no=" + mobile_no + ", status="
				+ status + ", instn_id=" + instn_id + ", email=" + email + ", fmt_user_id=" + fmt_user_id
				+ ", user_first_name=" + user_first_name + ", last_first_name=" + last_first_name + ", merchant_id="
				+ merchant_id + "]";
	}
	
}
