package com.fonepaisa.fpportal.dto;

public class BankPayoutDtlsList {
	private String bankAcctId;
	private String bankAcctNum;
	private String bankAcctType;
	private String bankId;
	private double noOfTxns;
	private double txnAmt;
	private double adjAmt;
	private double totAmt;
	private Character chkBalanceEnabled;
	public String getBankAcctId() {
		return bankAcctId;
	}
	public void setBankAcctId(String bankAcctId) {
		this.bankAcctId = bankAcctId;
	}
	public String getBankAcctNum() {
		return bankAcctNum;
	}
	public void setBankAcctNum(String bankAcctNum) {
		this.bankAcctNum = bankAcctNum;
	}
	public String getBankAcctType() {
		return bankAcctType;
	}
	public void setBankAcctType(String bankAcctType) {
		this.bankAcctType = bankAcctType;
	}
	public String getBankId() {
		return bankId;
	}
	public void setBankId(String bankId) {
		this.bankId = bankId;
	}
	public double getNoOfTxns() {
		return noOfTxns;
	}
	public void setNoOfTxns(double noOfTxns) {
		this.noOfTxns = noOfTxns;
	}
	public double getTxnAmt() {
		return txnAmt;
	}
	public void setTxnAmt(double txnAmt) {
		this.txnAmt = txnAmt;
	}
	
	public double getAdjAmt() {
		return adjAmt;
	}
	public void setAdjAmt(double adjAmt) {
		this.adjAmt = adjAmt;
	}
	public double getTotAmt() {
		return totAmt;
	}
	public void setTotAmt(double totAmt) {
		this.totAmt = totAmt;
	}
	public Character getChkBalanceEnabled() {
		return chkBalanceEnabled;
	}
	public void setChkBalanceEnabled(Character chkBalanceEnabled) {
		this.chkBalanceEnabled = chkBalanceEnabled;
	}
	@Override
	public String toString() {
		return "BankPayoutDtlsList [bankAcctId=" + bankAcctId + ", bankAcctNum=" + bankAcctNum + ", bankAcctType="
				+ bankAcctType + ", bankId=" + bankId + ", noOfTxns=" + noOfTxns + ", txnAmt=" + txnAmt + ", adjAmt="
				+ adjAmt + ", totAmt=" + totAmt + ", chkBalanceEnabled=" + chkBalanceEnabled + "]";
	}
}
