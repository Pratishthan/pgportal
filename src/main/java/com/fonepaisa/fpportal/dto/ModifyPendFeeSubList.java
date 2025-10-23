package com.fonepaisa.fpportal.dto;

public class ModifyPendFeeSubList {

	private String feeType;
	private Double fees;
	private Long serNo;
	private String newFlag;
	
	public String getFeeType() {
		return feeType;
	}
	public void setFeeType(String feeType) {
		this.feeType = feeType;
	}
	public Double getFees() {
		return fees;
	}
	public void setFees(Double fees) {
		this.fees = fees;
	}
	public Long getSerNo() {
		return serNo;
	}
	public void setSerNo(Long serNo) {
		this.serNo = serNo;
	}
	public String getNewFlag() {
		return newFlag;
	}
	public void setNewFlag(String newFlag) {
		this.newFlag = newFlag;
	}
	@Override
	public String toString() {
		return "ModifyPendFeeSubList [feeType=" + feeType + ", fees=" + fees
				+ ", serNo=" + serNo + ", newFlag=" + newFlag + "]";
	}
	
	
}
