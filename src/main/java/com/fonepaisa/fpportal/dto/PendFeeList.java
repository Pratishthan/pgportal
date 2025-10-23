package com.fonepaisa.fpportal.dto;

public class PendFeeList {

	private String admission_no;
	private String name;
	private String url;
	private Double fees;
	private String guardian_name;
	private String guardian_phone_no;
	
	public String getAdmission_no() {
		return admission_no;
	}
	public void setAdmission_no(String admission_no) {
		this.admission_no = admission_no;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getUrl() {
		return url;
	}
	public void setUrl(String url) {
		this.url = url;
	}
	public Double getFees() {
		return fees;
	}
	public void setFees(Double fees) {
		this.fees = fees;
	}
	public String getGuardian_name() {
		return guardian_name;
	}
	public void setGuardian_name(String guardian_name) {
		this.guardian_name = guardian_name;
	}
	public String getGuardian_phone_no() {
		return guardian_phone_no;
	}
	public void setGuardian_phone_no(String guardian_phone_no) {
		this.guardian_phone_no = guardian_phone_no;
	}
	@Override
	public String toString() {
		return "PendFeeList [admission_no=" + admission_no + ", name=" + name
				+ ", url=" + url + ", fees=" + fees + ", guardian_name="
				+ guardian_name + ", guardian_phone_no=" + guardian_phone_no
				+ "]";
	}
	
	
}
