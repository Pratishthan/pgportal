package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.FileMaintenanceDTO;

public class LoanApplicationReqDTO extends FileMaintenanceDTO{
	private String loan_appl_no;
	private Character applicant_type;
	private String applicant_id;
	private Double annual_turnover;
	private Double amount;
	private Integer tenure;
	private String gstin;
	private String pan;
	private String mobile_num;
	private String email_id;
	private String name;
	private String req_date;
	private String approved_date;
	private String disbursed_date;
	private Character status;
		
	public LoanApplicationReqDTO(){
		super();
		loan_appl_no = "";
		applicant_id = "";
		annual_turnover = 0.0;
		amount = 0.0;
		tenure = 0;
		gstin = "";
		pan = "";
		mobile_num = "";
		email_id ="";
		name = "";
		req_date = "";
		approved_date = "";
		disbursed_date = "";
	}

	public String getLoan_appl_no() {
		return loan_appl_no;
	}

	public void setLoan_appl_no(String loan_appl_no) {
		this.loan_appl_no = loan_appl_no;
	}

	public Character getApplicant_type() {
		return applicant_type;
	}

	public void setApplicant_type(Character applicant_type) {
		this.applicant_type = applicant_type;
	}

	public String getApplicant_id() {
		return applicant_id;
	}

	public void setApplicant_id(String applicant_id) {
		this.applicant_id = applicant_id;
	}

	public Double getAnnual_turnover() {
		return annual_turnover;
	}

	public void setAnnual_turnover(Double annual_turnover) {
		this.annual_turnover = annual_turnover;
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public Integer getTenure() {
		return tenure;
	}

	public void setTenure(Integer tenure) {
		this.tenure = tenure;
	}

	public String getGstin() {
		return gstin;
	}

	public void setGstin(String gstin) {
		this.gstin = gstin;
	}

	public String getPan() {
		return pan;
	}

	public void setPan(String pan) {
		this.pan = pan;
	}

	public String getMobile_num() {
		return mobile_num;
	}

	public void setMobile_num(String mobile_num) {
		this.mobile_num = mobile_num;
	}

	public String getEmail_id() {
		return email_id;
	}

	public void setEmail_id(String email_id) {
		this.email_id = email_id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getReq_date() {
		return req_date;
	}

	public void setReq_date(String req_date) {
		this.req_date = req_date;
	}

	public String getApproved_date() {
		return approved_date;
	}

	public void setApproved_date(String approved_date) {
		this.approved_date = approved_date;
	}

	public String getDisbursed_date() {
		return disbursed_date;
	}

	public void setDisbursed_date(String disbursed_date) {
		this.disbursed_date = disbursed_date;
	}
	public Character getStatus() {
		return status;
	}

	public void setStatus(Character status) {
		this.status = status;
	}
	

	
}
