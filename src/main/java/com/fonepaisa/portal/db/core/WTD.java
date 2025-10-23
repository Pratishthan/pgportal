package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Blob;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;


@Entity
@Table(name = "WTD")
public class WTD implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private Date tran_date;
	private String tran_id;
	private Integer part_tran_id;
	private String event_id;
	private Double tran_amt;
	private Double refund_amt;
	private String remarks;
	private Double bal_before_txn;
	private Double bal_after_txn;
	private Double current_acct_bal;
	private Character acct_status;
	private Double current_limit_amt;
	private String fmt_user_id;
	private String user_first_name;
	private String user_last_name;
	private String user_address1;
	private String user_address2;
	private String user_city;
	private String user_district;
	private String user_state;
	private String user_country;
	private String user_pincode;
	private String mobile_num;
	private String email_id;
	private Date enroll_date;
	private String user_category;
	private String user_category_desc;
	private String aadhaar_no;
	private String block_name;
	private String payment_reference;
	private String instn_id;
	private String merchant_id;
	private String merch_name;
	private String merch_mobile_num;
	private String merch_email_id;
	private Blob addnl_info;
	private Date created_at;
	private String created_by;
	private Date last_edited_at;
	private String last_edited_by;
	private Integer mod_count;
	@Id
	@Column(name = "tran_date")
	public Date getTran_date() {
		return tran_date;
	}
	public void setTran_date(Date tran_date) {
		this.tran_date = tran_date;
	}
	@Id
	@Column(name = "tran_id")
	public String getTran_id() {
		return tran_id;
	}
	public void setTran_id(String tran_id) {
		this.tran_id = tran_id;
	}
	@Id
	@Column(name = "part_tran_id")
	public Integer getPart_tran_id() {
		return part_tran_id;
	}
	public void setPart_tran_id(Integer part_tran_id) {
		this.part_tran_id = part_tran_id;
	}
	@Id
	@Column(name = "event_id")
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	@Column(name = "tran_amt")
	public Double getTran_amt() {
		return tran_amt;
	}
	public void setTran_amt(Double tran_amt) {
		this.tran_amt = tran_amt;
	}
	@Column(name = "refund_amt")
	public Double getRefund_amt() {
		return refund_amt;
	}
	public void setRefund_amt(Double refund_amt) {
		this.refund_amt = refund_amt;
	}
	@Column(name = "remarks")
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	@Column(name = "bal_before_txn")
	public Double getBal_before_txn() {
		return bal_before_txn;
	}
	public void setBal_before_txn(Double bal_before_txn) {
		this.bal_before_txn = bal_before_txn;
	}
	@Column(name = "bal_after_txn")
	public Double getBal_after_txn() {
		return bal_after_txn;
	}
	public void setBal_after_txn(Double bal_after_txn) {
		this.bal_after_txn = bal_after_txn;
	}
	@Column(name = "current_acct_bal")
	public Double getCurrent_acct_bal() {
		return current_acct_bal;
	}
	public void setCurrent_acct_bal(Double current_acct_bal) {
		this.current_acct_bal = current_acct_bal;
	}
	@Column(name = "acct_status")
	public Character getAcct_status() {
		return acct_status;
	}
	public void setAcct_status(Character acct_status) {
		this.acct_status = acct_status;
	}
	@Column(name = "current_limit_amt")
	public Double getCurrent_limit_amt() {
		return current_limit_amt;
	}
	public void setCurrent_limit_amt(Double current_limit_amt) {
		this.current_limit_amt = current_limit_amt;
	}
	@Id
	@Column(name = "fmt_user_id")
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	@Column(name = "user_first_name")
	public String getUser_first_name() {
		return user_first_name;
	}
	public void setUser_first_name(String user_first_name) {
		this.user_first_name = user_first_name;
	}
	@Column(name = "user_last_name")
	public String getUser_last_name() {
		return user_last_name;
	}
	public void setUser_last_name(String user_last_name) {
		this.user_last_name = user_last_name;
	}
	@Column(name = "user_address1")
	public String getUser_address1() {
		return user_address1;
	}
	public void setUser_address1(String user_address1) {
		this.user_address1 = user_address1;
	}
	@Column(name = "user_address2")
	public String getUser_address2() {
		return user_address2;
	}
	public void setUser_address2(String user_address2) {
		this.user_address2 = user_address2;
	}
	@Column(name = "user_city")
	public String getUser_city() {
		return user_city;
	}
	public void setUser_city(String user_city) {
		this.user_city = user_city;
	}
	@Column(name = "user_district")
	public String getUser_district() {
		return user_district;
	}
	public void setUser_district(String user_district) {
		this.user_district = user_district;
	}
	@Column(name = "user_state")
	public String getUser_state() {
		return user_state;
	}
	public void setUser_state(String user_state) {
		this.user_state = user_state;
	}
	@Column(name = "user_country")
	public String getUser_country() {
		return user_country;
	}
	public void setUser_country(String user_country) {
		this.user_country = user_country;
	}
	@Column(name = "user_pincode")
	public String getUser_pincode() {
		return user_pincode;
	}
	public void setUser_pincode(String user_pincode) {
		this.user_pincode = user_pincode;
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
	@Column(name = "enroll_date")
	public Date getEnroll_date() {
		return enroll_date;
	}
	public void setEnroll_date(Date enroll_date) {
		this.enroll_date = enroll_date;
	}
	@Column(name = "user_category")
	public String getUser_category() {
		return user_category;
	}
	public void setUser_category(String user_category) {
		this.user_category = user_category;
	}
	@Column(name = "user_category_desc")
	public String getUser_category_desc() {
		return user_category_desc;
	}
	public void setUser_category_desc(String user_category_desc) {
		this.user_category_desc = user_category_desc;
	}
	@Column(name = "aadhaar_no")
	public String getAadhaar_no() {
		return aadhaar_no;
	}
	public void setAadhaar_no(String aadhaar_no) {
		this.aadhaar_no = aadhaar_no;
	}
	@Column(name = "block_name")
	public String getBlock_name() {
		return block_name;
	}
	public void setBlock_name(String block_name) {
		this.block_name = block_name;
	}
	@Column(name = "payment_reference")
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	@Column(name = "instn_id")
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Column(name = "merchant_id")
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	@Column(name = "merch_name")
	public String getMerch_name() {
		return merch_name;
	}
	public void setMerch_name(String merch_name) {
		this.merch_name = merch_name;
	}
	@Column(name = "merch_mobile_num")
	public String getMerch_mobile_num() {
		return merch_mobile_num;
	}
	public void setMerch_mobile_num(String merch_mobile_num) {
		this.merch_mobile_num = merch_mobile_num;
	}
	@Column(name = "merch_email_id")
	public String getMerch_email_id() {
		return merch_email_id;
	}
	public void setMerch_email_id(String merch_email_id) {
		this.merch_email_id = merch_email_id;
	}
	@Column(name = "addnl_info")
	public Blob getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(Blob addnl_info) {
		this.addnl_info = addnl_info;
	}
	@Column(name = "created_at")
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name = "created_by")
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "last_edited_at")
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Column(name = "last_edited_by")
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Column(name = "mod_count")
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	
}
