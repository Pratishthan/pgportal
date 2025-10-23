package com.fonepaisa.fpportal.dto;

import java.sql.Date;

public class FeeComponentListDTO {
	private  String AdmissionNo;
	private  Date expiryDate;
	private  Double totalFeeAmt;
	private  String serNoList;
	private  String feeTypeList;
	private  Date overDueDate;
	private  Character lateFeeApplFlag;
	
	public String getAdmissionNo() {
		return AdmissionNo;
	}
	public void setAdmissionNo(String admissionNo) {
		AdmissionNo = admissionNo;
	}
	public Date getExpiryDate() {
		return expiryDate;
	}
	public void setExpiryDate(Date expiryDate) {
		this.expiryDate = expiryDate;
	}
	public Double getTotalFeeAmt() {
		return totalFeeAmt;
	}
	public void setTotalFeeAmt(Double totalFeeAmt) {
		this.totalFeeAmt = totalFeeAmt;
	}
	public String getSerNoList() {
		return serNoList;
	}
	public void setSerNoList(String serNoList) {
		this.serNoList = serNoList;
	}
	public String getFeeTypeList() {
		return feeTypeList;
	}
	public void setFeeTypeList(String feeTypeList) {
		this.feeTypeList = feeTypeList;
	}
	public Date getOverDueDate() {
		return overDueDate;
	}
	public void setOverDueDate(Date overDueDate) {
		this.overDueDate = overDueDate;
	}
	public Character getLateFeeApplFlag() {
		return lateFeeApplFlag;
	}
	public void setLateFeeApplFlag(Character lateFeeApplFlag) {
		this.lateFeeApplFlag = lateFeeApplFlag;
	}
	@Override
	public String toString() {
		return "FeeComponentListDTO [AdmissionNo=" + AdmissionNo
				+ ", expiryDate=" + expiryDate + ", totalFeeAmt=" + totalFeeAmt
				+ ", serNoList=" + serNoList + ", feeTypeList=" + feeTypeList
				+ ", overDueDate=" + overDueDate + ", lateFeeApplFlag="
				+ lateFeeApplFlag + "]";
	}
	
}
