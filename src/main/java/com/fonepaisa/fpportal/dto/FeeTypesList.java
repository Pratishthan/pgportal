package com.fonepaisa.fpportal.dto;

public class FeeTypesList {
	private String fee;
	private Double fee_amt;
    private String fee_desc;
	public String getFee() {
		return fee;
	}

	public void setFee(String fee) {
		this.fee = fee;
	}

	public Double getFee_amt() {
		return fee_amt;
	}

	public void setFee_amt(Double fee_amt) {
		this.fee_amt = fee_amt;
	}
	public String getFee_desc() {
		return fee_desc;
	}

	public void setFee_desc(String fee_desc) {
		this.fee_desc = fee_desc;
	}

	@Override
	public String toString() {
		return "FeeTypesList [fee=" + fee + ", fee_amt=" + fee_amt + "]";
	}

}
