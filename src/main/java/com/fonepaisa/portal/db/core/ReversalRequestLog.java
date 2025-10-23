package com.fonepaisa.portal.db.core;

import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

@Entity
@Table(name = "REVERSAL_REQUEST_LOG_TABLE")
public class ReversalRequestLog{
	@Id
	@Column(name = "REV_PAY_REF")
	private String rev_pay_ref;
	public String getRev_pay_ref() {
		return rev_pay_ref;
	}
	public void setRev_pay_ref(String rev_pay_ref) {
		this.rev_pay_ref = rev_pay_ref;
	}
	@Column(name = "ORIG_PAY_REF")
	private String orig_pay_ref;
	public String getOrig_pay_ref() {
		return orig_pay_ref;
	}
	public void setOrig_pay_ref(String orig_pay_ref) {
		this.orig_pay_ref = orig_pay_ref;
	}
	@Column(name = "INSTN_ID")
	private String instn_id;
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Column(name = "REFERENCE")
	private String reference;
	public String getReference() {
		return reference;
	}
	public void setReference(String reference) {
		this.reference = reference;
	}
	@Column(name = "REV_REFERENCE")
	private String rev_reference;
	@Column(name = "STATE")
	private char state;
	@Column(name = "REV_AMT")
	private float reverse_amt;
	@Column(name = "INVOICE_AMT")
	private float invoice_amt;
	@Column(name = "TOTAL_AMT")
	private float total_amt;
	@Column(name = "EVENT_ID")
	private String event_id;
	@Column(name = "NOTE")
	private String note;
	@Column(name = "STATUS_MSG")
	private String status_msg;
	@Column(name = "MODIFIER_INSTN_ID")
	private String modifier_instn_id;
	@Column(name = "MODIFIER_ID")
	private String modifier_id;
	@Transient
	private String modifier_fmt_id;
	@Column(name = "MODIFIED_DATE")
	private Date modified_date;
	@Column(name = "MOD_COUNT")
	private String mod_count;
	@Column(name = "CREATED_AT")
	private java.sql.Timestamp created_at;
	@Column(name = "CREATED_BY")
	private String created_by;
	@Column(name = "LAST_EDITED_AT")
	private Date last_edited_at;
	@Column(name = "LAST_EDITED_BY")
	private String last_edited_by;
	@Column(name = "PAYABLE_INSTN_ID")
	private String payable_instn_id;
	@Column(name = "TO_BE_REVERSED_DATE")
	private Date to_be_reversed_date;
	@Column(name = "INVOICE_ID")
	private String invoice_id;
	@Column(name = "INVOICE_DATE")
	private Date invoice_date;
	public String getRev_reference() {
		return rev_reference;
	}
	public void setRev_reference(String rev_reference) {
		this.rev_reference = rev_reference;
	}
	public char getState() {
		return state;
	}
	public void setState(char state) {
		this.state = state;
	}
	public float getReverse_amt() {
		return reverse_amt;
	}
	public void setReverse_amt(float reverse_amt) {
		this.reverse_amt = reverse_amt;
	}
	public float getInvoice_amt() {
		return invoice_amt;
	}
	public void setInvoice_amt(float invoice_amt) {
		this.invoice_amt = invoice_amt;
	}
	public float getTotal_amt() {
		return total_amt;
	}
	public void setTotal_amt(float total_amt) {
		this.total_amt = total_amt;
	}
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	public String getStatus_msg() {
		return status_msg;
	}
	public void setStatus_msg(String status_msg) {
		this.status_msg = status_msg;
	}
	public String getModifier_instn_id() {
		return modifier_instn_id;
	}
	public void setModifier_instn_id(String modifier_instn_id) {
		this.modifier_instn_id = modifier_instn_id;
	}
	public String getModifier_id() {
		return modifier_id;
	}
	public void setModifier_id(String modifier_id) {
		this.modifier_id = modifier_id;
	}
	public Date getModified_date() {
		return modified_date;
	}
	public void setModified_date(Date modified_date) {
		this.modified_date = modified_date;
	}
	public String getMod_count() {
		return mod_count;
	}
	public void setMod_count(String mod_count) {
		this.mod_count = mod_count;
	}
	
	public java.sql.Timestamp getCreated_at() {
		return created_at;
	}
	public void setCreated_at(java.sql.Timestamp created_at) {
		this.created_at = created_at;
	}
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Column(name = "payable_instn_id") 
	public String getPayable_instn_id() {
		return payable_instn_id;
	}
	public void setPayable_instn_id(String payable_instn_id) {
		this.payable_instn_id = payable_instn_id;
	}
	@Column(name = "to_be_reversed_date") 
	public Date getTo_be_reversed_date() {
		return to_be_reversed_date;
	}
	public void setTo_be_reversed_date(Date to_be_reversed_date) {
		this.to_be_reversed_date = to_be_reversed_date;
	}
	@Column(name = "invoice_id") 
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}
	@Column(name = "invoice_date") 
	public Date getInvoice_date() {
		return invoice_date;
	}
	public void setInvoice_date(Date invoice_date) {
		this.invoice_date = invoice_date;
	}
	@Transient
	public String getModifier_fmt_id() {
		return modifier_fmt_id;
	}
	public void setModifier_fmt_id(String modifier_fmt_id) {
		this.modifier_fmt_id = modifier_fmt_id;
	}
	
}
