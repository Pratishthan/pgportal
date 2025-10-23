package com.fonepaisa.portal.dto.process;

import java.sql.Blob;
import java.util.Date;

public class PMETFetchData {
	private static final long serialVersionUID = 1L;
	private String payment_reference;
	private String payment_date;
	private String  original_reference;
	private String  merchant_id;
	private String  user_id;
	private String  dev_id;
	private String  invoice_id;
	private Character dr_cr_ind;
	private double invoice_amt;
	private double merchant_payout_amt;
	private String instn_id;
	private String consumer_id;
	private String remarks;
	private String tdr;
	private String tax_amt;
	private String addnl_info;
	private String escrow_bank_acct;
	private String oper_acct_dtl;
	private Character payout_flg;
	private String payout_date;
	private String payout_done_date;
	private String payout_reference;
	private String store_id;
	private int mod_count;
	private String  created_by;
	private String created_at;
	private String  last_edited_by;
	private String  last_edited_at;
	private int subvent_amt;
	private String customer_ref;
	private int orig_invoice_amt;
	private Character chrg_appl_mthd;
	private String hold_rel_remarks;
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(String payment_date) {
		this.payment_date = payment_date;
	}
	public String getOriginal_reference() {
		return original_reference;
	}
	public void setOriginal_reference(String original_reference) {
		this.original_reference = original_reference;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getDev_id() {
		return dev_id;
	}
	public void setDev_id(String dev_id) {
		this.dev_id = dev_id;
	}
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}
	public Character getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(Character dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	public double getInvoice_amt() {
		return invoice_amt;
	}
	public void setInvoice_amt(double invoice_amt) {
		this.invoice_amt = invoice_amt;
	}
	public double getMerchant_payout_amt() {
		return merchant_payout_amt;
	}
	public void setMerchant_payout_amt(double merchant_payout_amt) {
		this.merchant_payout_amt = merchant_payout_amt;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getConsumer_id() {
		return consumer_id;
	}
	public void setConsumer_id(String consumer_id) {
		this.consumer_id = consumer_id;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getTdr() {
		return tdr;
	}
	public void setTdr(String tdr) {
		this.tdr = tdr;
	}
	public String getTax_amt() {
		return tax_amt;
	}
	public void setTax_amt(String tax_amt) {
		this.tax_amt = tax_amt;
	}
	public String getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}
	public String getEscrow_bank_acct() {
		return escrow_bank_acct;
	}
	public void setEscrow_bank_acct(String escrow_bank_acct) {
		this.escrow_bank_acct = escrow_bank_acct;
	}
	public String getOper_acct_dtl() {
		return oper_acct_dtl;
	}
	public void setOper_acct_dtl(String oper_acct_dtl) {
		this.oper_acct_dtl = oper_acct_dtl;
	}
	public Character getPayout_flg() {
		return payout_flg;
	}
	public void setPayout_flg(Character payout_flg) {
		this.payout_flg = payout_flg;
	}
	public String getPayout_date() {
		return payout_date;
	}
	public void setPayout_date(String payout_date) {
		this.payout_date = payout_date;
	}
	public String getPayout_done_date() {
		return payout_done_date;
	}
	public void setPayout_done_date(String payout_done_date) {
		this.payout_done_date = payout_done_date;
	}
	public String getPayout_reference() {
		return payout_reference;
	}
	public void setPayout_reference(String payout_reference) {
		this.payout_reference = payout_reference;
	}
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	public int getMod_count() {
		return mod_count;
	}
	public void setMod_count(int mod_count) {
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
	public int getSubvent_amt() {
		return subvent_amt;
	}
	public void setSubvent_amt(int subvent_amt) {
		this.subvent_amt = subvent_amt;
	}
	public String getCustomer_ref() {
		return customer_ref;
	}
	public void setCustomer_ref(String customer_ref) {
		this.customer_ref = customer_ref;
	}
	public int getOrig_invoice_amt() {
		return orig_invoice_amt;
	}
	public void setOrig_invoice_amt(int orig_invoice_amt) {
		this.orig_invoice_amt = orig_invoice_amt;
	}
	public Character getChrg_appl_mthd() {
		return chrg_appl_mthd;
	}
	public void setChrg_appl_mthd(Character chrg_appl_mthd) {
		this.chrg_appl_mthd = chrg_appl_mthd;
	}
	public String getHold_rel_remarks() {
		return hold_rel_remarks;
	}
	public void setHold_rel_remarks(String hold_rel_remarks) {
		this.hold_rel_remarks = hold_rel_remarks;
	}
	

}
