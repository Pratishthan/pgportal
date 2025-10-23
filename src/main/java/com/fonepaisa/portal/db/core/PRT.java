package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
@Entity
@Table(name = "PAYMENT_REQUESTS_TABLE")
public class PRT   implements Serializable{
	 private static final long serialVersionUID = -3478951799096729652L;
	 private String	batch_id ;
	 private String	serial_num ;
	 private String	txn_type ;
	 private String	event_id ;
	 private String	sub_event ;
	 private String	orig_device_id ;
	 private String	orig_device_type ;
	 private String	instn_id ;
	 private String	store_id ;
	 private String	user_id ;
	 private String	fmt_user_id ;
	 private String	mobile_no ;
	 private String	originator_entity ;
	 private String	acquiring_device ;
	 private String	note ;
	 private BigDecimal	transfer_amount;
	 private BigDecimal	discount;
	 private BigDecimal	fee;
	 private BigDecimal	total;
	 private String	crncy ;
	 private String	payee_instn_id ;
	 private String	payee_virtual_address ;
	 private String	payee_mobile_no ;
	 private String	payee_email ;
	 private String	payee_address_type ;
	 private String	payee_address ;
	 private String	payee_bank_id ;
	 private String	payee_customer_id ;
	 private String	payee_fmt_customer_id ;
	 private String	payee_nick_name ;
	 private String	payee_bank_acct ;
	 private String	payee_pg_id ;
	 private String	payee_pg_reference ;
	 private BigDecimal	payee_amt;
	 private String	payee_crncy ;
	 private Character	payee_status ;
	 private String	payee_notify ;
	 private String	payee_addnl_info ;
	 private String	payer_instn_id ;
	 private String	payer_virtual_address ;
	 private String	payer_mobile_no ;
	 private String	payer_email ;
	 private String	payer_address_type ;
	 private String	payer_address ;
	 private String	payer_bank_id ;
	 private String	payer_customer_id ;
	 private String	payer_fmt_customer_id ;
	 private String	payer_nick_name ;
	 private String	payer_bank_acct ;
	 private String	payer_pg_txn_id ;
	 private String	payer_pg_id ;
	 private String	payer_pg_reference ;
	 private String	payer_pg_addnl ;
	 private BigDecimal	payer_tran_amt;
	 private BigDecimal	payer_fee;
	 private BigDecimal	payer_amt;
	 private String	payer_crncy ;
	 private Character	payer_status ;
	 private String	payer_notify ;
	 private String	payer_addnl_info ;
	 private String	payer_dependent_id ;
	 private Character	status ;
	 private String	reference ;
	 private String	payment_reference ;
	 private String	payment_short_code ;
	 private Character	invoice_type ;
	 private Date	invoice_date ;
	 private Date	payment_date ;
	 private Date	invoice_upto_date ;
	 private BigDecimal	invoice_amt;
	 private String	notify ;
	 private Character	subvent ;
	 private Double	subvent_amt;
	 private String	response_code ;
	 private String	response_msg ;
	 private String	addnl_info;
	 private String utr_number;
	 private Date payout_done_date;
	 private BigDecimal tax_amt;
	 private Integer mod_count = 0 ;
	 private String created_by;
	 private Date created_at = new Date(System.currentTimeMillis());
	 private String last_edited_by;
	 private Date last_edited_at;
	 private Character notify_flg;
	 private Character retried_flag;
	 private String retried_batch_id;
	 private String retried_srl_num;
	 private String bank_reference;// extra column only for queries 
	 private Character bpi_status; //extra column only for queries
	 private String bpi_bank_resp_msg; //extra column only for queries 
	 private String invoice_date_str; 
	 private String filter_idx;//extra column only for queries
	 private String bank_urn;
	 @Transient 
	public String getBank_urn() {
		return bank_urn;
	}
	public void setBank_urn(String bank_urn) {
		this.bank_urn = bank_urn;
	}
	@Transient
	public String getBank_reference() {
		return bank_reference;
	}
	public void setBank_reference(String bank_reference) {
		this.bank_reference = bank_reference;
	}
	@Transient
	public String getFilter_idx() {
		return filter_idx;
	}
	public void setFilter_idx(String filter_idx) {
		this.filter_idx = filter_idx;
	}
	
	@Transient 
	public Character getBpi_status() {
		return bpi_status;
	}
	public void setBpi_status(Character bpi_status) {
		this.bpi_status = bpi_status;
	}
	@Transient
	public String getBpi_bank_resp_msg() {
		return bpi_bank_resp_msg;
	}
	public void setBpi_bank_resp_msg(String bpi_bank_resp_msg) {
		this.bpi_bank_resp_msg = bpi_bank_resp_msg;
	}
	@Transient
	public String getInvoice_date_str() {
		return invoice_date_str;
	}
	public void setInvoice_date_str(String invoice_date_str) {
		this.invoice_date_str = invoice_date_str;
	}
	@Id
	@Column(name = "batch_id") 
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	@Id
	@Column(name = "srl_num") 
	public String getSerial_num() {
		return serial_num;
	}
	public void setSerial_num(String serial_num) {
		this.serial_num = serial_num;
	}
	@Id
	@Column(name = "event_id") 
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	@Id
	@Column(name = "instn_id") 
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Column(name = "txn_type") 
	public String getTxn_type() {
		return txn_type;
	}
	public void setTxn_type(String txn_type) {
		this.txn_type = txn_type;
	}
	
	@Column(name = "orig_device_id") 
	public String getOrig_device_id() {
		return orig_device_id;
	}
	public void setOrig_device_id(String orig_device_id) {
		this.orig_device_id = orig_device_id;
	}
	@Column(name = "orig_device_type") 
	public String getOrig_device_type() {
		return orig_device_type;
	}
	public void setOrig_device_type(String orig_device_type) {
		this.orig_device_type = orig_device_type;
	}
	
	@Column(name = "store_id") 
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	@Column(name = "user_id") 
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	@Column(name = "fmt_user_id") 
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	@Column(name = "mobile_no") 
	public String getMobile_no() {
		return mobile_no;
	}
	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}
	@Column(name = "originator_entity") 
	public String getOriginator_entity() {
		return originator_entity;
	}
	public void setOriginator_entity(String originator_entity) {
		this.originator_entity = originator_entity;
	}
	@Column(name = "acquiring_device") 
	public String getAcquiring_device() {
		return acquiring_device;
	}
	public void setAcquiring_device(String acquiring_device) {
		this.acquiring_device = acquiring_device;
	}
	@Column(name = "note") 
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	@Column(name = "transfer_amount") 
	public BigDecimal getTransfer_amount() {
		return transfer_amount;
	}
	public void setTransfer_amount(BigDecimal transfer_amount) {
		this.transfer_amount = transfer_amount;
	}
	@Column(name = "discount") 
	public BigDecimal getDiscount() {
		return discount;
	}
	public void setDiscount(BigDecimal discount) {
		this.discount = discount;
	}
	@Column(name = "fee") 
	public BigDecimal getFee() {
		return fee;
	}
	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}
	@Column(name = "total") 
	public BigDecimal getTotal() {
		return total;
	}
	public void setTotal(BigDecimal total) {
		this.total = total;
	}
	@Column(name = "crncy") 
	public String getCrncy() {
		return crncy;
	}
	public void setCrncy(String crncy) {
		this.crncy = crncy;
	}
	@Column(name = "payee_instn_id") 
	public String getPayee_instn_id() {
		return payee_instn_id;
	}
	public void setPayee_instn_id(String payee_instn_id) {
		this.payee_instn_id = payee_instn_id;
	}
	@Column(name = "payee_virtual_address") 
	public String getPayee_virtual_address() {
		return payee_virtual_address;
	}
	public void setPayee_virtual_address(String payee_virtual_address) {
		this.payee_virtual_address = payee_virtual_address;
	}
	@Column(name = "payee_mobile_no") 
	public String getPayee_mobile_no() {
		return payee_mobile_no;
	}
	public void setPayee_mobile_no(String payee_mobile_no) {
		this.payee_mobile_no = payee_mobile_no;
	}
	@Column(name = "payee_email") 
	public String getPayee_email() {
		return payee_email;
	}
	public void setPayee_email(String payee_email) {
		this.payee_email = payee_email;
	}
	@Column(name = "payee_address_type") 
	public String getPayee_address_type() {
		return payee_address_type;
	}
	public void setPayee_address_type(String payee_address_type) {
		this.payee_address_type = payee_address_type;
	}
	@Column(name = "payee_address") 
	public String getPayee_address() {
		return payee_address;
	}
	public void setPayee_address(String payee_address) {
		this.payee_address = payee_address;
	}
	@Column(name = "payee_bank_id") 
	public String getPayee_bank_id() {
		return payee_bank_id;
	}
	public void setPayee_bank_id(String payee_bank_id) {
		this.payee_bank_id = payee_bank_id;
	}
	@Column(name = "payee_customer_id") 
	public String getPayee_customer_id() {
		return payee_customer_id;
	}
	public void setPayee_customer_id(String payee_customer_id) {
		this.payee_customer_id = payee_customer_id;
	}
	@Column(name = "payee_fmt_customer_id") 
	public String getPayee_fmt_customer_id() {
		return payee_fmt_customer_id;
	}
	public void setPayee_fmt_customer_id(String payee_fmt_customer_id) {
		this.payee_fmt_customer_id = payee_fmt_customer_id;
	}
	@Column(name = "payee_nick_name") 
	public String getPayee_nick_name() {
		return payee_nick_name;
	}
	public void setPayee_nick_name(String payee_nick_name) {
		this.payee_nick_name = payee_nick_name;
	}
	@Column(name = "payee_bank_acct") 
	public String getPayee_bank_acct() {
		return payee_bank_acct;
	}
	public void setPayee_bank_acct(String payee_bank_acct) {
		this.payee_bank_acct = payee_bank_acct;
	}
	@Column(name = "payee_pg_id") 
	public String getPayee_pg_id() {
		return payee_pg_id;
	}
	public void setPayee_pg_id(String payee_pg_id) {
		this.payee_pg_id = payee_pg_id;
	}
	@Column(name = "payee_pg_reference") 
	public String getPayee_pg_reference() {
		return payee_pg_reference;
	}
	public void setPayee_pg_reference(String payee_pg_reference) {
		this.payee_pg_reference = payee_pg_reference;
	}
	@Column(name = "payee_amt") 
	public BigDecimal getPayee_amt() {
		return payee_amt;
	}
	public void setPayee_amt(BigDecimal payee_amt) {
		this.payee_amt = payee_amt;
	}
	@Column(name = "payee_crncy") 
	public String getPayee_crncy() {
		return payee_crncy;
	}
	public void setPayee_crncy(String payee_crncy) {
		this.payee_crncy = payee_crncy;
	}
	@Column(name = "payee_status") 
	public Character getPayee_status() {
		return payee_status;
	}
	public void setPayee_status(Character payee_status) {
		this.payee_status = payee_status;
	}
	@Column(name = "payee_notify") 
	public String getPayee_notify() {
		return payee_notify;
	}
	public void setPayee_notify(String payee_notify) {
		this.payee_notify = payee_notify;
	}
	@Column(name = "payee_addnl_info") 
	public String getPayee_addnl_info() {
		return payee_addnl_info;
	}
	public void setPayee_addnl_info(String payee_addnl_info) {
		this.payee_addnl_info = payee_addnl_info;
	}
	@Column(name = "payer_instn_id") 
	public String getPayer_instn_id() {
		return payer_instn_id;
	}
	public void setPayer_instn_id(String payer_instn_id) {
		this.payer_instn_id = payer_instn_id;
	}
	@Column(name = "payer_virtual_address") 
	public String getPayer_virtual_address() {
		return payer_virtual_address;
	}
	public void setPayer_virtual_address(String payer_virtual_address) {
		this.payer_virtual_address = payer_virtual_address;
	}
	@Column(name = "payer_email") 
	public String getPayer_email() {
		return payer_email;
	}
	public void setPayer_email(String payer_email) {
		this.payer_email = payer_email;
	}
	@Column(name = "payer_address_type") 
	public String getPayer_address_type() {
		return payer_address_type;
	}
	public void setPayer_address_type(String payer_address_type) {
		this.payer_address_type = payer_address_type;
	}
	@Column(name = "payer_address") 
	public String getPayer_address() {
		return payer_address;
	}
	public void setPayer_address(String payer_address) {
		this.payer_address = payer_address;
	}
	@Column(name = "payer_bank_id") 
	public String getPayer_bank_id() {
		return payer_bank_id;
	}
	public void setPayer_bank_id(String payer_bank_id) {
		this.payer_bank_id = payer_bank_id;
	}
	@Column(name = "payer_customer_id") 
	public String getPayer_customer_id() {
		return payer_customer_id;
	}
	public void setPayer_customer_id(String payer_customer_id) {
		this.payer_customer_id = payer_customer_id;
	}
	@Column(name = "payer_fmt_customer_id") 
	public String getPayer_fmt_customer_id() {
		return payer_fmt_customer_id;
	}
	public void setPayer_fmt_customer_id(String payer_fmt_customer_id) {
		this.payer_fmt_customer_id = payer_fmt_customer_id;
	}
	@Column(name = "payer_nick_name") 
	public String getPayer_nick_name() {
		return payer_nick_name;
	}
	public void setPayer_nick_name(String payer_nick_name) {
		this.payer_nick_name = payer_nick_name;
	}
	@Column(name = "payer_bank_acct") 
	public String getPayer_bank_acct() {
		return payer_bank_acct;
	}
	public void setPayer_bank_acct(String payer_bank_acct) {
		this.payer_bank_acct = payer_bank_acct;
	}
	@Column(name = "payer_pg_txn_id") 
	public String getPayer_pg_txn_id() {
		return payer_pg_txn_id;
	}
	public void setPayer_pg_txn_id(String payer_pg_txn_id) {
		this.payer_pg_txn_id = payer_pg_txn_id;
	}
	@Column(name = "payer_pg_id") 
	public String getPayer_pg_id() {
		return payer_pg_id;
	}
	public void setPayer_pg_id(String payer_pg_id) {
		this.payer_pg_id = payer_pg_id;
	}
	@Column(name = "payer_pg_reference") 
	public String getPayer_pg_reference() {
		return payer_pg_reference;
	}
	public void setPayer_pg_reference(String payer_pg_reference) {
		this.payer_pg_reference = payer_pg_reference;
	}
	@Column(name = "payer_pg_addnl") 
	public String getPayer_pg_addnl() {
		return payer_pg_addnl;
	}
	public void setPayer_pg_addnl(String payer_pg_addnl) {
		this.payer_pg_addnl = payer_pg_addnl;
	}
	@Column(name = "payer_tran_amt") 
	public BigDecimal getPayer_tran_amt() {
		return payer_tran_amt;
	}
	public void setPayer_tran_amt(BigDecimal payer_tran_amt) {
		this.payer_tran_amt = payer_tran_amt;
	}
	@Column(name = "payer_fee") 
	public BigDecimal getPayer_fee() {
		return payer_fee;
	}
	public void setPayer_fee(BigDecimal payer_fee) {
		this.payer_fee = payer_fee;
	}
	@Column(name = "payer_amt") 
	public BigDecimal getPayer_amt() {
		return payer_amt;
	}
	public void setPayer_amt(BigDecimal payer_amt) {
		this.payer_amt = payer_amt;
	}
	@Column(name = "payer_crncy") 
	public String getPayer_crncy() {
		return payer_crncy;
	}
	public void setPayer_crncy(String payer_crncy) {
		this.payer_crncy = payer_crncy;
	}
	@Column(name = "payer_status") 
	public Character getPayer_status() {
		return payer_status;
	}
	public void setPayer_status(Character payer_status) {
		this.payer_status = payer_status;
	}
	@Column(name = "payer_notify") 
	public String getPayer_notify() {
		return payer_notify;
	}
	public void setPayer_notify(String payer_notify) {
		this.payer_notify = payer_notify;
	}
	@Column(name = "payer_addnl_info") 
	public String getPayer_addnl_info() {
		return payer_addnl_info;
	}
	public void setPayer_addnl_info(String payer_addnl_info) {
		this.payer_addnl_info = payer_addnl_info;
	}
	@Column(name = "payer_dependent_id") 
	public String getPayer_dependent_id() {
		return payer_dependent_id;
	}
	public void setPayer_dependent_id(String payer_dependent_id) {
		this.payer_dependent_id = payer_dependent_id;
	}
	@Column(name = "state") 
	public Character getStatus() {
		return status;
	}
	public void setStatus(Character status) {
		this.status = status;
	}
	@Column(name = "reference") 
	public String getReference() {
		return reference;
	}
	public void setReference(String reference) {
		this.reference = reference;
	}
	@Column(name = "payment_reference") 
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	@Column(name = "payment_short_code") 
	public String getPayment_short_code() {
		return payment_short_code;
	}
	public void setPayment_short_code(String payment_short_code) {
		this.payment_short_code = payment_short_code;
	}
	@Column(name = "invoice_type") 
	public Character getInvoice_type() {
		return invoice_type;
	}
	public void setInvoice_type(Character invoice_type) {
		this.invoice_type = invoice_type;
	}
	@Column(name = "invoice_date") 
	public Date getInvoice_date() {
		return invoice_date;
	}
	public void setInvoice_date(Date invoice_date) {
		this.invoice_date = invoice_date;
	}
	@Column(name = "payment_date") 
	@Temporal(TemporalType.TIMESTAMP)
	public Date getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(Date payment_date) {
		this.payment_date = payment_date;
	}
	@Column(name = "invoice_upto_date") 
	public Date getInvoice_upto_date() {
		return invoice_upto_date;
	}
	public void setInvoice_upto_date(Date invoice_upto_date) {
		this.invoice_upto_date = invoice_upto_date;
	}
	@Column(name = "invoice_amt") 
	public BigDecimal getInvoice_amt() {
		return invoice_amt;
	}
	public void setInvoice_amt(BigDecimal invoice_amt) {
		this.invoice_amt = invoice_amt;
	}
	@Column(name = "notify") 
	public String getNotify() {
		return notify;
	}
	public void setNotify(String notify) {
		this.notify = notify;
	}
	@Column(name = "subvent") 
	public Character getSubvent() {
		return subvent;
	}
	public void setSubvent(Character subvent) {
		this.subvent = subvent;
	}
	@Column(name = "subvent_amt") 
	public Double getSubvent_amt() {
		return subvent_amt;
	}
	public void setSubvent_amt(Double subvent_amt) {
		this.subvent_amt = subvent_amt;
	}
	@Column(name = "response_code") 
	public String getResponse_code() {
		return response_code;
	}
	public void setResponse_code(String response_code) {
		this.response_code = response_code;
	}
	@Column(name = "response_msg") 
	public String getResponse_msg() {
		return response_msg;
	}
	public void setResponse_msg(String response_msg) {
		this.response_msg = response_msg;
	}
	@Column(name = "addnl_info") 
	public String getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}
	@Column(name = "utr_number") 
	public String getUtr_number() {
		return utr_number;
	}
	public void setUtr_number(String utr_number) {
		this.utr_number = utr_number;
	}
	@Column(name = "payout_done_date") 
	public Date getPayout_done_date() {
		return payout_done_date;
	}
	public void setPayout_done_date(Date payout_done_date) {
		this.payout_done_date = payout_done_date;
	}
	@Column(name = "tax_amt") 
	public BigDecimal getTax_amt() {
		return tax_amt;
	}
	public void setTax_amt(BigDecimal tax_amt) {
		this.tax_amt = tax_amt;
	}
	@Column(name = "mod_count") 
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	@Column(name = "created_by") 
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "created_at")
	@Temporal(TemporalType.TIMESTAMP)
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name = "last_edited_by") 
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Column(name = "last_edited_at") 
	@Temporal(TemporalType.TIMESTAMP)
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Column(name = "payer_mobile_no") 
	public String getPayer_mobile_no() {
		return payer_mobile_no;
	}
	public void setPayer_mobile_no(String payer_mobile_no) {
		this.payer_mobile_no = payer_mobile_no;
	}
	@Column(name = "notify_flg")
	public Character getNotify_flg() {
		return notify_flg;
	}
	public void setNotify_flg(Character notif_flg) {
		this.notify_flg = notif_flg;
	}
	@Column(name = "sub_event") 
	public String getSub_event() {
		return sub_event;
	}
	public void setSub_event(String sub_event) {
		this.sub_event = sub_event;
	}
	
	@Column(name = "retried_flag")
	public Character getRetried_flag() {
		return retried_flag;
	}
	public void setRetried_flag(Character retried_flag) {
		this.retried_flag = retried_flag;
	}
	@Column(name = "retried_batch_id")
	public String getRetried_batch_id() {
		return retried_batch_id;
	}
	public void setRetried_batch_id(String retried_batch_id) {
		this.retried_batch_id = retried_batch_id;
	}
	@Column(name = "retried_srl_num")
	public String getRetried_srl_num() {
		return retried_srl_num;
	}
	public void setRetried_srl_num(String retried_srl_num) {
		this.retried_srl_num = retried_srl_num;
	}


	@Override
	public String toString() {
		return "PRT [batch_id=" + batch_id + ", serial_num=" + serial_num + ", txn_type=" + txn_type + ", event_id="
				+ event_id + ", sub_event=" + sub_event + ", orig_device_id=" + orig_device_id + ", orig_device_type="
				+ orig_device_type + ", instn_id=" + instn_id + ", store_id=" + store_id + ", user_id=" + user_id
				+ ", fmt_user_id=" + fmt_user_id + ", mobile_no=" + mobile_no + ", originator_entity="
				+ originator_entity + ", acquiring_device=" + acquiring_device + ", note=" + note + ", transfer_amount="
				+ transfer_amount + ", discount=" + discount + ", fee=" + fee + ", total=" + total + ", crncy=" + crncy
				+ ", payee_instn_id=" + payee_instn_id + ", payee_virtual_address=" + payee_virtual_address
				+ ", payee_mobile_no=" + payee_mobile_no + ", payee_email=" + payee_email + ", payee_address_type="
				+ payee_address_type + ", payee_address=" + payee_address + ", payee_bank_id=" + payee_bank_id
				+ ", payee_customer_id=" + payee_customer_id + ", payee_fmt_customer_id=" + payee_fmt_customer_id
				+ ", payee_nick_name=" + payee_nick_name + ", payee_bank_acct=" + payee_bank_acct + ", payee_pg_id="
				+ payee_pg_id + ", payee_pg_reference=" + payee_pg_reference + ", payee_amt=" + payee_amt
				+ ", payee_crncy=" + payee_crncy + ", payee_status=" + payee_status + ", payee_notify=" + payee_notify
				+ ", payee_addnl_info=" + payee_addnl_info + ", payer_instn_id=" + payer_instn_id
				+ ", payer_virtual_address=" + payer_virtual_address + ", payer_mobile_no=" + payer_mobile_no
				+ ", payer_email=" + payer_email + ", payer_address_type=" + payer_address_type + ", payer_address="
				+ payer_address + ", payer_bank_id=" + payer_bank_id + ", payer_customer_id=" + payer_customer_id
				+ ", payer_fmt_customer_id=" + payer_fmt_customer_id + ", payer_nick_name=" + payer_nick_name
				+ ", payer_bank_acct=" + payer_bank_acct + ", payer_pg_txn_id=" + payer_pg_txn_id + ", payer_pg_id="
				+ payer_pg_id + ", payer_pg_reference=" + payer_pg_reference + ", payer_pg_addnl=" + payer_pg_addnl
				+ ", payer_tran_amt=" + payer_tran_amt + ", payer_fee=" + payer_fee + ", payer_amt=" + payer_amt
				+ ", payer_crncy=" + payer_crncy + ", payer_status=" + payer_status + ", payer_notify=" + payer_notify
				+ ", payer_addnl_info=" + payer_addnl_info + ", payer_dependent_id=" + payer_dependent_id + ", status="
				+ status + ", reference=" + reference + ", payment_reference=" + payment_reference
				+ ", payment_short_code=" + payment_short_code + ", invoice_type=" + invoice_type + ", invoice_date="
				+ invoice_date + ", payment_date=" + payment_date + ", invoice_upto_date=" + invoice_upto_date
				+ ", invoice_amt=" + invoice_amt + ", notify=" + notify + ", subvent=" + subvent + ", subvent_amt="
				+ subvent_amt + ", response_code=" + response_code + ", response_msg=" + response_msg + ", addnl_info="
				+ addnl_info + ", utr_number=" + utr_number + ", payout_done_date=" + payout_done_date + ", tax_amt="
				+ tax_amt + ", mod_count=" + mod_count + ", created_by=" + created_by + ", created_at=" + created_at
				+ ", last_edited_by=" + last_edited_by + ", last_edited_at=" + last_edited_at + ", notify_flg="
				+ notify_flg + ", retried_flag=" + retried_flag + ", retried_batch_id=" + retried_batch_id
				+ ", retried_srl_num=" + retried_srl_num + ", bank_reference=" + bank_reference + ", bpi_status="
				+ bpi_status + ", bpi_bank_resp_msg=" + bpi_bank_resp_msg + ", invoice_date_str=" + invoice_date_str
				+ "]";
	}
	
	
	}
