package com.fonepaisa.fpportal.dto;

import java.io.Serializable;

public class PayerDetailDTO implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = -6998748925640087755L;
	private String account_id;
	private String auth_type;
	private String auth_details;
	private double debit_amt;
	private double balance;
	private String balance_ind;
	
	public String getAccount_id() {
		return account_id;
	}
	public void setAccount_id(String account_id) {
		this.account_id = account_id;
	}
	public String getAuth_type() {
		return auth_type;
	}
	public void setAuth_type(String auth_type) {
		this.auth_type = auth_type;
	}
	public String getAuth_details() {
		return auth_details;
	}
	public void setAuth_details(String auth_details) {
		this.auth_details = auth_details;
	}
	public double getDebit_amt() {
		return debit_amt;
	}
	public void setDebit_amt(double debit_amt) {
		this.debit_amt = debit_amt;
	}
	public double getBalance() {
		return balance;
	}
	public void setBalance(double balance) {
		this.balance = balance;
	}
	public String getBalance_ind() {
		return balance_ind;
	}
	public void setBalance_ind(String balance_ind) {
		this.balance_ind = balance_ind;
	}
}
