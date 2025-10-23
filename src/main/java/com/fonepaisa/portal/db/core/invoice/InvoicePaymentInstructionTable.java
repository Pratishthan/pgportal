package com.fonepaisa.portal.db.core.invoice;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

import com.fonepaisa.portal.common.CommonUtil;

@Entity
@Table(name = "INVOICE_PAYMENT_INSTRUCTION")
public class InvoicePaymentInstructionTable implements Serializable {
	private static final long serialVersionUID = -7509624312092942423L;
	@Id
	@Column(name = "instr_id")
	private String instr_id;
	
	@Column(name = "instr_date")
	private Date instr_date;
	
	@Column(name = "orig_instr_amt")
	private BigDecimal orig_instr_amt;
	
	@Column(name = "instr_amt")
	private BigDecimal instr_amt;
	
	@Column(name = "dr_cr_ind")
	private String dr_cr_ind;
	
	@Column(name = "instr_type")
	private String instr_type;
	
	@Column(name = "pymt_mode")
	private String pymt_mode;
	
	@Column(name = "ext_instr_ref")
	private String ext_instr_ref;
	
	@Column(name = "status_flg")
	private String status_flg;
	
	@Column(name = "remarks")
	private String remarks;
	
	@Column(name="seller_party_id")
	private String seller_party_id;
	
	@Column(name="buyer_party_id")
	private String buyer_party_id;
	
	@Column(name = "agent_id")
	private String agent_id;
	
	@Column(name = "agent_user_id")
	private String agent_user_id;
	
	@Column(name = "agent_instn_id")
	private String agent_instn_id;
	
	@Column(name = "verified_by")
	private String verified_by;

	@Column(name = "ver_by_user_id")
	private String ver_by_user_id;

	@Column(name = "ver_by_instn_id")
	private String ver_by_instn_id;

	@Column(name = "verified_date")
	private Date verified_date;
	
	@Column(name = "verification_remarks")
	private String verification_remarks;
		
	@Column(name = "payment_reference")
	private String payment_reference;
	
	@Column(name = "inv_instr_id")
	private String inv_instr_id;
	
	@Column(name = "instr_exp_date")
	private Date instr_exp_date;
	
	@Column(name = "hold_id")
	private String hold_id;
	
	@Column(name = "wallet_amt")
	private BigDecimal wallet_amt;
	
	@Column(name = "coll_ref")
	private String coll_ref;
	
	@Column(name = "coll_status_flg")
	private Character coll_status_flg;
	
	@Column(name = "addnl_info")
	private String addnl_info;
	
	@Version
	@Column(name = "mod_count")
	private Integer mod_count;

	@Column(name = "created_by")
	private String created_by;

	@Column(name = "created_at")
	private Date created_at;

	@Column(name = "last_edited_by")
	private String last_edited_by;

	@Column(name = "last_edited_at")
	private Date last_edited_at;

	
	public InvoicePaymentInstructionTable() {
		instr_id = "";
		instr_date = new Date(System.currentTimeMillis());
		orig_instr_amt = new BigDecimal(0.0);
		instr_amt = new BigDecimal(0.0);
		dr_cr_ind = "";
		instr_type = "";
		pymt_mode = "";
		ext_instr_ref = "";
		status_flg = "";
		remarks = "";
		seller_party_id = "";
		buyer_party_id = "";
		agent_id = "";
		agent_instn_id = "";
		agent_user_id = "";
		verified_by = "";
		ver_by_user_id = "";
		ver_by_instn_id = "";
		verification_remarks = "";
		payment_reference = "";
		inv_instr_id = "";
		hold_id = "";
		wallet_amt = CommonUtil.initAmount();
		mod_count = 0;
		created_by = "";
		last_edited_by = "";
		coll_ref = "";
		created_at = new Date(System.currentTimeMillis());
		last_edited_at = new Date(System.currentTimeMillis());
	}


	public String getInstr_id() {
		return instr_id;
	}


	public void setInstr_id(String instr_id) {
		this.instr_id = instr_id;
	}


	public Date getInstr_date() {
		return instr_date;
	}


	public void setInstr_date(Date instr_date) {
		this.instr_date = instr_date;
	}


	public BigDecimal getOrig_instr_amt() {
		return orig_instr_amt;
	}


	public void setOrig_instr_amt(BigDecimal orig_instr_amt) {
		this.orig_instr_amt = orig_instr_amt;
	}


	public BigDecimal getInstr_amt() {
		return instr_amt;
	}


	public void setInstr_amt(BigDecimal instr_amt) {
		this.instr_amt = instr_amt;
	}


	public String getDr_cr_ind() {
		return dr_cr_ind;
	}


	public void setDr_cr_ind(String dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}


	public String getInstr_type() {
		return instr_type;
	}


	public void setInstr_type(String instr_type) {
		this.instr_type = instr_type;
	}


	public String getPymt_mode() {
		return pymt_mode;
	}


	public void setPymt_mode(String pymt_mode) {
		this.pymt_mode = pymt_mode;
	}


	public String getExt_instr_ref() {
		return ext_instr_ref;
	}


	public void setExt_instr_ref(String ext_instr_ref) {
		this.ext_instr_ref = ext_instr_ref;
	}


	public String getStatus_flg() {
		return status_flg;
	}


	public void setStatus_flg(String status_flg) {
		this.status_flg = status_flg;
	}


	public String getRemarks() {
		return remarks;
	}


	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}


	public String getSeller_party_id() {
		return seller_party_id;
	}


	public void setSeller_party_id(String seller_party_id) {
		this.seller_party_id = seller_party_id;
	}


	public String getBuyer_party_id() {
		return buyer_party_id;
	}


	public void setBuyer_party_id(String buyer_party_id) {
		this.buyer_party_id = buyer_party_id;
	}


	public String getAgent_id() {
		return agent_id;
	}


	public void setAgent_id(String agent_id) {
		this.agent_id = agent_id;
	}


	public String getAgent_user_id() {
		return agent_user_id;
	}


	public void setAgent_user_id(String agent_user_id) {
		this.agent_user_id = agent_user_id;
	}


	public String getAgent_instn_id() {
		return agent_instn_id;
	}


	public void setAgent_instn_id(String agent_instn_id) {
		this.agent_instn_id = agent_instn_id;
	}


	public String getVerified_by() {
		return verified_by;
	}


	public void setVerified_by(String verified_by) {
		this.verified_by = verified_by;
	}

	public String getVer_by_user_id() {
		return ver_by_user_id;
	}


	public void setVer_by_user_id(String ver_by_user_id) {
		this.ver_by_user_id = ver_by_user_id;
	}


	public String getVer_by_instn_id() {
		return ver_by_instn_id;
	}


	public void setVer_by_instn_id(String ver_by_instn_id) {
		this.ver_by_instn_id = ver_by_instn_id;
	}


	public Date getVerified_date() {
		return verified_date;
	}


	public void setVerified_date(Date verified_date) {
		this.verified_date = verified_date;
	}


	public String getVerification_remarks() {
		return verification_remarks;
	}


	public void setVerification_remarks(String verification_remarks) {
		this.verification_remarks = verification_remarks;
	}


	public String getPayment_reference() {
		return payment_reference;
	}


	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}


	public String getInv_instr_id() {
		return inv_instr_id;
	}


	public void setInv_instr_id(String inv_instr_id) {
		this.inv_instr_id = inv_instr_id;
	}


	public Date getInstr_exp_date() {
		return instr_exp_date;
	}


	public void setInstr_exp_date(Date instr_exp_date) {
		this.instr_exp_date = instr_exp_date;
	}


	public String getHold_id() {
		return hold_id;
	}


	public void setHold_id(String hold_id) {
		this.hold_id = hold_id;
	}


	public BigDecimal getWallet_amt() {
		return wallet_amt;
	}


	public void setWallet_amt(BigDecimal wallet_amt) {
		this.wallet_amt = wallet_amt;
	}


	public String getColl_ref() {
		return coll_ref;
	}


	public void setColl_ref(String coll_ref) {
		this.coll_ref = coll_ref;
	}

	public Character getColl_status_flg() {
		return coll_status_flg;
	}


	public void setColl_status_flg(Character coll_status_flg) {
		this.coll_status_flg = coll_status_flg;
	}


	public String getAddnl_info() {
		return addnl_info;
	}


	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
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


	public Date getCreated_at() {
		return created_at;
	}


	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}


	public String getLast_edited_by() {
		return last_edited_by;
	}


	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}


	public Date getLast_edited_at() {
		return last_edited_at;
	}


	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}

	
}
