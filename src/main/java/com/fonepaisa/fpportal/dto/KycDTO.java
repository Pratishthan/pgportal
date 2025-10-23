package com.fonepaisa.fpportal.dto;

import org.springframework.stereotype.Component;

@Component("kycDTO")
public class KycDTO {
	private String tin;
	private String companyRegisNo;
	private String pan;
	private String salesTaxNo;
	private String vatNo;
	
	public String getTin() {
		return tin;
	}
	public void setTin(String tin) {
		this.tin = tin;
	}
	public String getCompanyRegisNo() {
		return companyRegisNo;
	}
	public void setCompanyRegisNo(String companyRegisNo) {
		this.companyRegisNo = companyRegisNo;
	}
	public String getPan() {
		return pan;
	}
	public void setPan(String pan) {
		this.pan = pan;
	}
	public String getSalesTaxNo() {
		return salesTaxNo;
	}
	public void setSalesTaxNo(String salesTaxNo) {
		this.salesTaxNo = salesTaxNo;
	}
	public String getVatNo() {
		return vatNo;
	}
	public void setVatNo(String vatNo) {
		this.vatNo = vatNo;
	}






}