package com.fonepaisa.portal.dto.inquiry;

import com.fonepaisa.portal.common.invoice.PartyDetailsVO;

public class LoanApplicationData {

	private String loan_appln_no;
	private String loan_req_date;
	private String loan_approved_date;
	private String loan_disbursed_date;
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
	private Character status_flg;
	private Integer mod_count;
	private String created_by;
	private String created_at;
	private String last_edited_by;
	private String last_edited_at;
	private PartyDetailsVO party_data;
	private String merchant_name;
	public LoanApplicationData() {
		loan_appln_no = "";
		loan_req_date = "";
		loan_approved_date = "";
		loan_disbursed_date = "";
		applicant_id = "";
		annual_turnover = 0.0;
		amount = 0.0;
		tenure = 0;
		gstin = "";
		pan = "";
		mobile_num = "";
		email_id = "";
		name = "";
		created_by = "";
		created_at = "";
		last_edited_by = "";
		last_edited_at = "";
		party_data = new PartyDetailsVO();
		merchant_name = "";
	}

	public String getLoan_appln_no() {
		return loan_appln_no;
	}

	public void setLoan_appln_no(String loan_appln_no) {
		this.loan_appln_no = loan_appln_no;
	}

	public String getLoan_req_date() {
		return loan_req_date;
	}

	public void setLoan_req_date(String loan_req_date) {
		this.loan_req_date = loan_req_date;
	}

	public String getLoan_approved_date() {
		return loan_approved_date;
	}

	public void setLoan_approved_date(String loan_approved_date) {
		this.loan_approved_date = loan_approved_date;
	}

	public String getLoan_disbursed_date() {
		return loan_disbursed_date;
	}

	public void setLoan_disbursed_date(String loan_disbursed_date) {
		this.loan_disbursed_date = loan_disbursed_date;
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

	public Character getStatus_flg() {
		return status_flg;
	}

	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}

	public Integer getMod_count() {
		return mod_count;
	}

	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}

	public String getCreated_by() {
		return created_by;
	}

	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}

	public String getCreated_at() {
		return created_at;
	}

	public void setCreated_at(String created_at) {
		this.created_at = created_at;
	}

	public String getLast_edited_by() {
		return last_edited_by;
	}

	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}

	public String getLast_edited_at() {
		return last_edited_at;
	}

	public void setLast_edited_at(String last_edited_at) {
		this.last_edited_at = last_edited_at;
	}

	public PartyDetailsVO getParty_data() {
		return party_data;
	}

	public void setParty_data(PartyDetailsVO party_data) {
		this.party_data = party_data;
	}

	public String getMerchant_name() {
		return merchant_name;
	}

	public void setMerchant_name(String merchant_name) {
		this.merchant_name = merchant_name;
	}

	
	
	
}
