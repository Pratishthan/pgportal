package com.fonepaisa.portal.dto.inquiry.invoice;

import java.math.BigDecimal;

import com.fonepaisa.portal.common.CommonUtil;

public class InvoiceAgentCollectionData {

	private String coll_ref;
	private BigDecimal cash_amt_collected; 
	private BigDecimal cash_amt_tobe_collected; 
	private BigDecimal cash_amt_verified; 
	private BigDecimal chq_amt; 
	private BigDecimal pg_amt;
	private BigDecimal account_amt;
	private String cash_deno_submitted;
	private String cash_deno_verified;
	private String agent_instn_id;
	private String agent_user_id;
	private String agent_fmt_id;
	private String agent_name;
	private Character status_flg;
	private String submission_date;
	private String verification_date;
	private String ver_instn_id;
	private String ver_user_id;
	private String ver_fmt_id;
	private String ver_name;
	private String submission_remarks;
	private String ver_remarks;
	private Integer mod_count;
	private String created_by;
	private String created_at;
	private String last_edited_by;
	private String last_edited_at;
	
	
	public InvoiceAgentCollectionData() {
		coll_ref = "";
		cash_amt_collected = CommonUtil.initAmount();
		cash_amt_tobe_collected = CommonUtil.initAmount();
		cash_amt_verified = CommonUtil.initAmount();
		chq_amt = CommonUtil.initAmount();
		pg_amt = CommonUtil.initAmount();
		account_amt = CommonUtil.initAmount();
		cash_deno_submitted = "";
		cash_deno_verified = "";
		agent_instn_id = "";
		agent_user_id = "";
		agent_fmt_id = "";
		agent_name = "";
		submission_date = "";
		verification_date = "";
		ver_instn_id = "";
		ver_user_id = "";
		ver_fmt_id = "";
		ver_name = "";
		submission_remarks = "";
		ver_remarks = "";
		created_by = "";
		created_at = "";
		last_edited_by = "";
		last_edited_at = "";
	}


	public String getColl_ref() {
		return coll_ref;
	}


	public void setColl_ref(String coll_ref) {
		this.coll_ref = coll_ref;
	}


	public BigDecimal getCash_amt_collected() {
		return cash_amt_collected;
	}


	public void setCash_amt_collected(BigDecimal cash_amt_collected) {
		this.cash_amt_collected = cash_amt_collected;
	}


	public BigDecimal getCash_amt_tobe_collected() {
		return cash_amt_tobe_collected;
	}


	public void setCash_amt_tobe_collected(BigDecimal cash_amt_tobe_collected) {
		this.cash_amt_tobe_collected = cash_amt_tobe_collected;
	}


	public BigDecimal getCash_amt_verified() {
		return cash_amt_verified;
	}


	public void setCash_amt_verified(BigDecimal cash_amt_verified) {
		this.cash_amt_verified = cash_amt_verified;
	}


	public BigDecimal getChq_amt() {
		return chq_amt;
	}


	public void setChq_amt(BigDecimal chq_amt) {
		this.chq_amt = chq_amt;
	}


	public BigDecimal getPg_amt() {
		return pg_amt;
	}


	public void setPg_amt(BigDecimal pg_amt) {
		this.pg_amt = pg_amt;
	}


	public BigDecimal getAccount_amt() {
		return account_amt;
	}


	public void setAccount_amt(BigDecimal account_amt) {
		this.account_amt = account_amt;
	}


	public String getCash_deno_submitted() {
		return cash_deno_submitted;
	}


	public void setCash_deno_submitted(String cash_deno_submitted) {
		this.cash_deno_submitted = cash_deno_submitted;
	}


	public String getCash_deno_verified() {
		return cash_deno_verified;
	}


	public void setCash_deno_verified(String cash_deno_verified) {
		this.cash_deno_verified = cash_deno_verified;
	}


	public String getAgent_instn_id() {
		return agent_instn_id;
	}


	public void setAgent_instn_id(String agent_instn_id) {
		this.agent_instn_id = agent_instn_id;
	}


	public String getAgent_user_id() {
		return agent_user_id;
	}


	public void setAgent_user_id(String agent_user_id) {
		this.agent_user_id = agent_user_id;
	}


	public String getAgent_fmt_id() {
		return agent_fmt_id;
	}


	public void setAgent_fmt_id(String agent_fmt_id) {
		this.agent_fmt_id = agent_fmt_id;
	}


	public String getAgent_name() {
		return agent_name;
	}


	public void setAgent_name(String agent_name) {
		this.agent_name = agent_name;
	}


	public Character getStatus_flg() {
		return status_flg;
	}


	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}


	public String getSubmission_date() {
		return submission_date;
	}


	public void setSubmission_date(String submission_date) {
		this.submission_date = submission_date;
	}


	public String getVerification_date() {
		return verification_date;
	}


	public void setVerification_date(String verification_date) {
		this.verification_date = verification_date;
	}


	public String getVer_instn_id() {
		return ver_instn_id;
	}


	public void setVer_instn_id(String ver_instn_id) {
		this.ver_instn_id = ver_instn_id;
	}


	public String getVer_user_id() {
		return ver_user_id;
	}


	public void setVer_user_id(String ver_user_id) {
		this.ver_user_id = ver_user_id;
	}


	public String getVer_fmt_id() {
		return ver_fmt_id;
	}


	public void setVer_fmt_id(String ver_fmt_id) {
		this.ver_fmt_id = ver_fmt_id;
	}


	public String getVer_name() {
		return ver_name;
	}


	public void setVer_name(String ver_name) {
		this.ver_name = ver_name;
	}


	public String getSubmission_remarks() {
		return submission_remarks;
	}


	public void setSubmission_remarks(String submission_remarks) {
		this.submission_remarks = submission_remarks;
	}


	public String getVer_remarks() {
		return ver_remarks;
	}


	public void setVer_remarks(String ver_remarks) {
		this.ver_remarks = ver_remarks;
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
	

}