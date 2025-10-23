
package com.fonepaisa.portal.db.core.invoice;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.db.core.TimestampFields;

@Entity
@Table(name = "INV_ACT")
public class InvoiceAgentCollectionTable extends TimestampFields implements Serializable{

	private static final long serialVersionUID = 1L;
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
	private Character status_flg;
	private Date submission_date;
	private Date verification_date;
	private String ver_instn_id;
	private String ver_user_id;
	private String submission_remarks;
	private String ver_remarks;
	
	public InvoiceAgentCollectionTable() {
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
		ver_instn_id = "";
		ver_user_id = "";
		submission_remarks = "";
		ver_remarks = "";
	}
	@Id
	@Column(name = "coll_ref")
	public String getColl_ref() {
		return coll_ref;
	}

	public void setColl_ref(String coll_ref) {
		this.coll_ref = coll_ref;
	}

	@Column(name = "cash_amt_collected")
	public BigDecimal getCash_amt_collected() {
		return cash_amt_collected;
	}

	public void setCash_amt_collected(BigDecimal cash_amt_collected) {
		this.cash_amt_collected = cash_amt_collected;
	}

	@Column(name = "cash_amt_tobe_collected")
	public BigDecimal getCash_amt_tobe_collected() {
		return cash_amt_tobe_collected;
	}

	public void setCash_amt_tobe_collected(BigDecimal cash_amt_tobe_collected) {
		this.cash_amt_tobe_collected = cash_amt_tobe_collected;
	}

	@Column(name = "cash_amt_verified")
	public BigDecimal getCash_amt_verified() {
		return cash_amt_verified;
	}

	public void setCash_amt_verified(BigDecimal cash_amt_verified) {
		this.cash_amt_verified = cash_amt_verified;
	}

	@Column(name = "chq_amt")
	public BigDecimal getChq_amt() {
		return chq_amt;
	}

	public void setChq_amt(BigDecimal chq_amt) {
		this.chq_amt = chq_amt;
	}

	@Column(name = "pg_amt")
	public BigDecimal getPg_amt() {
		return pg_amt;
	}

	public void setPg_amt(BigDecimal pg_amt) {
		this.pg_amt = pg_amt;
	}

	@Column(name = "account_amt")
	public BigDecimal getAccount_amt() {
		return account_amt;
	}

	public void setAccount_amt(BigDecimal account_amt) {
		this.account_amt = account_amt;
	}

	@Column(name = "cash_deno_submitted")
	public String getCash_deno_submitted() {
		return cash_deno_submitted;
	}
	public void setCash_deno_submitted(String cash_deno_submitted) {
		this.cash_deno_submitted = cash_deno_submitted;
	}
	@Column(name = "cash_deno_verified")
	public String getCash_deno_verified() {
		return cash_deno_verified;
	}
	public void setCash_deno_verified(String cash_deno_verified) {
		this.cash_deno_verified = cash_deno_verified;
	}
	@Column(name = "agent_instn_id")
	public String getAgent_instn_id() {
		return agent_instn_id;
	}

	public void setAgent_instn_id(String agent_instn_id) {
		this.agent_instn_id = agent_instn_id;
	}

	@Column(name = "agent_user_id")
	public String getAgent_user_id() {
		return agent_user_id;
	}

	public void setAgent_user_id(String agent_user_id) {
		this.agent_user_id = agent_user_id;
	}

	@Column(name = "status_flg")
	public Character getStatus_flg() {
		return status_flg;
	}

	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}

	@Column(name = "submission_date")
	public Date getSubmission_date() {
		return submission_date;
	}

	public void setSubmission_date(Date submission_date) {
		this.submission_date = submission_date;
	}

	@Column(name = "verification_date")
	public Date getVerification_date() {
		return verification_date;
	}

	public void setVerification_date(Date verification_date) {
		this.verification_date = verification_date;
	}

	@Column(name = "ver_instn_id")
	public String getVer_instn_id() {
		return ver_instn_id;
	}

	public void setVer_instn_id(String ver_instn_id) {
		this.ver_instn_id = ver_instn_id;
	}

	@Column(name = "ver_user_id")
	public String getVer_user_id() {
		return ver_user_id;
	}

	public void setVer_user_id(String ver_user_id) {
		this.ver_user_id = ver_user_id;
	}

	@Column(name = "submission_remarks")
	public String getSubmission_remarks() {
		return submission_remarks;
	}

	public void setSubmission_remarks(String submission_remarks) {
		this.submission_remarks = submission_remarks;
	}

	@Column(name = "ver_remarks")
	public String getVer_remarks() {
		return ver_remarks;
	}

	public void setVer_remarks(String ver_remarks) {
		this.ver_remarks = ver_remarks;
	}
	
	
}