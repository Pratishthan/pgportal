package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.common.InvoiceTableData;

public class LoanApplListDTO extends InquiryRequestDTO{
	private ArrayList<LoanApplicationData> requests;
	private String loan_req_from_date;
	private String loan_req_end_date;
	private String applicant_id;
	private Character applicant_type;
	private Character status;
	private String loan_appln_no;
	
	public LoanApplListDTO(){
		requests = new ArrayList<LoanApplicationData>();
		loan_req_from_date = "";
		loan_req_end_date   = "";
		applicant_id        = "";
		loan_appln_no       = "";
	}

	public ArrayList<LoanApplicationData> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<LoanApplicationData> requests) {
		this.requests = requests;
	}

	public String getLoan_req_from_date() {
		return loan_req_from_date;
	}

	public void setLoan_req_from_date(String loan_req_from_date) {
		this.loan_req_from_date = loan_req_from_date;
	}

	public String getLoan_req_end_date() {
		return loan_req_end_date;
	}

	public void setLoan_req_end_date(String loan_req_end_date) {
		this.loan_req_end_date = loan_req_end_date;
	}

	public String getApplicant_id() {
		return applicant_id;
	}

	public void setApplicant_id(String applicant_id) {
		this.applicant_id = applicant_id;
	}

	public Character getApplicant_type() {
		return applicant_type;
	}

	public void setApplicant_type(Character applicant_type) {
		this.applicant_type = applicant_type;
	}

	public Character getStatus() {
		return status;
	}

	public void setStatus(Character status) {
		this.status = status;
	}

	public String getLoan_appln_no() {
		return loan_appln_no;
	}

	public void setLoan_appln_no(String loan_appln_no) {
		this.loan_appln_no = loan_appln_no;
	}

	
}
