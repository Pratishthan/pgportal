package com.fonepaisa.fpportal.dto;

public class SplitInstructionsList {

	private String bene_id;
	private double amount;
	
	
	public String getBene_id() {
		return bene_id;
	}
	public void setBene_id(String bene_id) {
		this.bene_id = bene_id;
	}
	public double getAmount() {
		return amount;
	}
	public void setAmount(double amount) {
		this.amount = amount;
	}
	@Override
	public String toString() {
		return "SplitInstructionsList [bene_id=" + bene_id + ", amount=" + amount
				+ "]";
	}
	
}
