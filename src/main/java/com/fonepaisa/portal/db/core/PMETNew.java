package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Blob;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "PAYMENT_MERCHANT_TABLE")

public class PMETNew implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String payment_reference;
	private Date payment_date;
	private String  original_reference;
	private String  merchant_id;
	private String  user_id;
	private String  dev_id;
	private String  invoice_id;
	private Character dr_cr_ind;
	private Double invoice_amt;
	private Double merchant_payout_amt;
	private String instn_id;
	private String consumer_id;
	private String remarks;
	private String tdr;
	private String tax_amt;
	private Blob addnl_info;
	private String escrow_bank_acct;
	private String oper_acct_dtl;
	private Character payout_flg;
	private Date payout_date;
	private String payout_done_date;
	private String payout_reference;
	private String store_id;
	private Integer mod_count;
	private String  created_by;
	private Date created_at;
	private String  last_edited_by;
	private Date  last_edited_at;
	private Integer subvent_amt;
	private String customer_ref;
	private Integer orig_invoice_amt;
	private Character chrg_appl_mthd;
	private String hold_rel_remarks;
	@Id
	@Column(name = "PAYMENT_REFERENCE")
	
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	
	@Column(name = "PAYMENT_DATE")
	public Date getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(Date payment_date) {
		this.payment_date = payment_date;
	}
	
	@Column(name = "ORIGINAL_REFERENCE")
	public String getOriginal_reference() {
		return original_reference;
	}
	public void setOriginal_reference(String original_reference) {
		this.original_reference = original_reference;
	}
	@Column(name = "MERCHANT_ID")
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	
	@Column(name = "USER_ID")
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	
	@Column(name = "DEV_ID")
	public String getDev_id() {
		return dev_id;
	}
	public void setDev_id(String dev_id) {
		this.dev_id = dev_id;
	}
	
	@Column(name = "INVOICE_ID")
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}
	
	@Column(name = "DR_CR_IND")
	public Character getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(Character dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	
	@Column(name = "INVOICE_AMT")
	public Double getInvoice_amt() {
		return invoice_amt;
	}
	public void setInvoice_amt(Double invoice_amt) {
		this.invoice_amt = invoice_amt;
	}
	
	@Column(name = "MERCHANT_PAYOUT_AMT")
	public Double getMerchant_payout_amt() {
		return merchant_payout_amt;
	}
	public void setMerchant_payout_amt(Double merchant_payout_amt) {
		this.merchant_payout_amt = merchant_payout_amt;
	}
	
	@Column(name = "INSTN_ID")
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	
	@Column(name = "CONSUMER_ID")
	public String getConsumer_id() {
		return consumer_id;
	}
	public void setConsumer_id(String consumer_id) {
		this.consumer_id = consumer_id;
	}
	
	@Column(name = "REMARKS")
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	
	@Column(name = "TDR") 
	public String getTdr() {
		return tdr;
	}
	public void setTdr(String tdr) {
		this.tdr = tdr;
	}
	
	@Column(name = "TAX_AMT") 
	public String getTax_amt() {
		return tax_amt;
	}
	public void setTax_amt(String tax_amt) {
		this.tax_amt = tax_amt;
	}
	
	@Column(name = "ADDNL_INFO")
	public Blob getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(Blob addnl_info) {
		this.addnl_info = addnl_info;
	}
	
	@Column(name = "ESCROW_BANK_ACCT")
	public String getEscrow_bank_acct() {
		return escrow_bank_acct;
	}
	public void setEscrow_bank_acct(String escrow_bank_acct) {
		this.escrow_bank_acct = escrow_bank_acct;
	}
	
	@Column(name = "OPER_ACCT_DTL")
	public String getOper_acct_dtl() {
		return oper_acct_dtl;
	}
	public void setOper_acct_dtl(String oper_acct_dtl) {
		this.oper_acct_dtl = oper_acct_dtl;
	}
	
	@Column(name = "PAYOUT_FLG")
	public Character getPayout_flg() {
		return payout_flg;
	}
	public void setPayout_flg(Character payout_flg) {
		this.payout_flg = payout_flg;
	}
	
	@Column(name = "PAYOUT_DATE")
	public Date getPayout_date() {
		return payout_date;
	}
	public void setPayout_date(Date payout_date) {
		this.payout_date = payout_date;
	}
	
	@Column(name = "PAYOUT_DONE_DATE")
	public String getPayout_done_date() {
		return payout_done_date;
	}
	public void setPayout_done_date(String payout_done_date) {
		this.payout_done_date = payout_done_date;
	}
	
	@Column(name = "PAYOUT_REFERENCE")
	public String getPayout_reference() {
		return payout_reference;
	}
	public void setPayout_reference(String payout_reference) {
		this.payout_reference = payout_reference;
	}
	
	@Column(name = "STORE_ID")
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	
	@Column(name = "MOD_COUNT")
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	
	@Column(name = "CREATED_BY")
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	
	@Column(name = "CREATED_AT")
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	
	@Column(name = "LAST_EDITED_BY")
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	
	@Column(name = "LAST_EDITED_AT")
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Column(name = "SUBVENT_AMT")
	public Integer getSubvent_amt() {
		return subvent_amt;
	}
	public void setSubvent_amt(Integer subvent_amt) {
		this.subvent_amt = subvent_amt;
	}
	
	@Column(name = "CUSTOMER_REF")
	public String getCustomer_ref() {
		return customer_ref;
	}
	public void setCustomer_ref(String customer_ref) {
		this.customer_ref = customer_ref;
	}
	
	@Column(name = "ORIG_INVOICE_AMT")
	public Integer getOrig_invoice_amt() {
		return orig_invoice_amt;
	}
	public void setOrig_invoice_amt(Integer orig_invoice_amt) {
		this.orig_invoice_amt = orig_invoice_amt;
	}
	
	@Column(name = "CHRG_APPL_MTHD")
	public Character getChrg_appl_mthd() {
		return chrg_appl_mthd;
	}
	public void setChrg_appl_mthd(Character chrg_appl_mthd) {
		this.chrg_appl_mthd = chrg_appl_mthd;
	}
	
	@Column(name = "HOLD_REL_REMARKS")
	public String getHold_rel_remarks() {
		return hold_rel_remarks;
	}
	public void setHold_rel_remarks(String hold_rel_remarks) {
		this.hold_rel_remarks = hold_rel_remarks;
	}
	@Override
	public String toString() {
		return "PMETT [payment_reference=" + payment_reference + ", payment_date=" + payment_date
				+ ", original_reference=" + original_reference + ", merchant_id=" + merchant_id + ", user_id=" + user_id
				+ ", dev_id=" + dev_id + ", invoice_id=" + invoice_id + ", dr_cr_ind=" + dr_cr_ind + ", invoice_amt="
				+ invoice_amt + ", merchant_payout_amt=" + merchant_payout_amt + ", instn_id=" + instn_id
				+ ", consumer_id=" + consumer_id + ", remarks=" + remarks + ", tdr=" + tdr + ", tax_amt=" + tax_amt
				+ ", addnl_info=" + addnl_info + ", escrow_bank_acct=" + escrow_bank_acct + ", oper_acct_dtl="
				+ oper_acct_dtl + ", payout_flg=" + payout_flg + ", payout_date=" + payout_date + ", payout_done_date="
				+ payout_done_date + ", payout_reference=" + payout_reference + ", store_id=" + store_id
				+ ", mod_count=" + mod_count + ", created_by=" + created_by + ", created_at=" + created_at
				+ ", last_edited_by=" + last_edited_by + ", last_edited_at=" + last_edited_at + ", subvent_amt="
				+ subvent_amt + ", customer_ref=" + customer_ref + ", orig_invoice_amt=" + orig_invoice_amt
				+ ", chrg_appl_mthd=" + chrg_appl_mthd + ", hold_rel_remarks=" + hold_rel_remarks + "]";
	}
	
	
	}
