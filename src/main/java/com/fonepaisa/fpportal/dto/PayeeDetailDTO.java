package com.fonepaisa.fpportal.dto;

import java.io.Serializable;



public class PayeeDetailDTO implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = -2712359833686317521L;
	private String account_id;
	private double credit_amt;
	private double balance;
	private String balance_ind;
	public String getAccount_id() {
		return account_id;
	}
	public void setAccount_id(String account_id) {
		this.account_id = account_id;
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
	public double getCredit_amt() {
		return credit_amt;
	}
	public void setCredit_amt(double credit_amt) {
		this.credit_amt = credit_amt;
	}
	
}
