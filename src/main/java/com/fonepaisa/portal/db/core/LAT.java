package com.fonepaisa.portal.db.core;

import java.sql.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import org.hibernate.annotations.Where;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "LAT")
public class LAT extends TimestampFields {

	private String loan_appln_no;
	private Date loan_req_date;
	private Date loan_approved_date;
	private Date loan_disbursed_date;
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
	@JsonIgnore
	private PartyMaster party_master;
	public LAT() {
		super();
		loan_appln_no = "";
		applicant_id = "";
		gstin = "";
		pan = "";
		mobile_num = "";
		email_id = "";
		name = "";
	}
	
	@OneToOne(targetEntity = PartyMaster.class,cascade = CascadeType.ALL,fetch = FetchType.EAGER)	
	@JoinColumn(updatable=false,insertable=false,name="applicant_id",referencedColumnName="party_id")
	@Where(clause ="applicant_type ='P'")
	public PartyMaster getParty_master() {
		return party_master;
	}
	public void setParty_master(PartyMaster party_master) {
		this.party_master = party_master;
	}
	
	@Id
	@Column(name = "loan_appln_no")
	public String getLoan_appln_no() {
		return loan_appln_no;
	}
	public void setLoan_appln_no(String loan_appln_no) {
		this.loan_appln_no = loan_appln_no;
	}
	@Column(name = "loan_req_date")
	public Date getLoan_req_date() {
		return loan_req_date;
	}
	public void setLoan_req_date(Date loan_req_date) {
		this.loan_req_date = loan_req_date;
	}
	@Column(name = "loan_approved_date")
	public Date getLoan_approved_date() {
		return loan_approved_date;
	}
	public void setLoan_approved_date(Date loan_approved_date) {
		this.loan_approved_date = loan_approved_date;
	}
	@Column(name = "loan_disbursed_date")
	public Date getLoan_disbursed_date() {
		return loan_disbursed_date;
	}
	public void setLoan_disbursed_date(Date loan_disbursed_date) {
		this.loan_disbursed_date = loan_disbursed_date;
	}
	@Column(name = "applicant_type")
	public Character getApplicant_type() {
		return applicant_type;
	}
	public void setApplicant_type(Character applicant_type) {
		this.applicant_type = applicant_type;
	}
	@Column(name = "applicant_id")
	public String getApplicant_id() {
		return applicant_id;
	}
	public void setApplicant_id(String applicant_id) {
		this.applicant_id = applicant_id;
	}
	@Column(name = "annual_turnover")
	public Double getAnnual_turnover() {
		return annual_turnover;
	}
	public void setAnnual_turnover(Double annual_turnover) {
		this.annual_turnover = annual_turnover;
	}
	@Column(name = "amount")
	public Double getAmount() {
		return amount;
	}
	public void setAmount(Double amount) {
		this.amount = amount;
	}
	@Column(name = "tenure")
	public Integer getTenure() {
		return tenure;
	}
	public void setTenure(Integer tenure) {
		this.tenure = tenure;
	}
	@Column(name = "gstin")
	public String getGstin() {
		return gstin;
	}
	public void setGstin(String gstin) {
		this.gstin = gstin;
	}
	@Column(name = "pan")
	public String getPan() {
		return pan;
	}
	public void setPan(String pan) {
		this.pan = pan;
	}
	@Column(name = "mobile_num")
	public String getMobile_num() {
		return mobile_num;
	}
	public void setMobile_num(String mobile_num) {
		this.mobile_num = mobile_num;
	}
	@Column(name = "email_id")
	public String getEmail_id() {
		return email_id;
	}
	public void setEmail_id(String email_id) {
		this.email_id = email_id;
	}
	@Column(name = "name")
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	@Column(name = "status_flg")
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}
	
}
