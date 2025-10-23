package com.fonepaisa.portal.dto.common;

import java.io.Serializable;
import java.util.ArrayList;



public class InquirePayList implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 6983152032403246502L;
	private String name;
	private long ver;
	private String payment_reference;
	private String payment_date;
	private String invoice_id;
	private String store_id;
	private String operator_device_id;
	private String fmt_operator_id;
	private String cr_dr_ind;
	private String invoice_amt;
	private String total_amt;
	private String remarks;
	private String sub_status;
	private String related_reference;
	private String short_code;
	private String consumer_instn_id;
	private String consumer_id;
	private String fmt_consumer_id;
	private String consumer_first_name;
	private String consumer_last_name;
	private String orig_txn_type;
	private String address_type;
	private String address;
	private String index;
	private String pg_url_shortcode;
	private String invoice_date;
	private String addnl_info;
	private String revd_amt;
	private Double rev_amt;
	private String event_id;
	private String merch_id;
	private String card_holder_name;
	
	ArrayList<AttemptData> attempt_details;
	public String getRevd_amt() {
		return revd_amt;
	}
	public void setRevd_amt(String revd_amt) {
		this.revd_amt = revd_amt;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public long getVer() {
		return ver;
	}
	public void setVer(long ver) {
		this.ver = ver;
	}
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
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	public String getOperator_device_id() {
		return operator_device_id;
	}
	public void setOperator_device_id(String operator_device_id) {
		this.operator_device_id = operator_device_id;
	}
	public String getFmt_operator_id() {
		return fmt_operator_id;
	}
	public void setFmt_operator_id(String fmt_operator_id) {
		this.fmt_operator_id = fmt_operator_id;
	}
	public String getCr_dr_ind() {
		return cr_dr_ind;
	}
	public void setCr_dr_ind(String cr_dr_ind) {
		this.cr_dr_ind = cr_dr_ind;
	}
	public String getInvoice_amt() {
		return invoice_amt;
	}
	public void setInvoice_amt(String invoice_amt) {
		this.invoice_amt = invoice_amt;
	}
	public String getTotal_amt() {
		return total_amt;
	}
	public void setTotal_amt(String total_amt) {
		this.total_amt = total_amt;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getSub_status() {
		return sub_status;
	}
	public void setSub_status(String sub_status) {
		this.sub_status = sub_status;
	}
	public String getRelated_reference() {
		return related_reference;
	}
	public void setRelated_reference(String related_reference) {
		this.related_reference = related_reference;
	}
	public String getShort_code() {
		return short_code;
	}
	public void setShort_code(String short_code) {
		this.short_code = short_code;
	}
	public String getConsumer_instn_id() {
		return consumer_instn_id;
	}
	public void setConsumer_instn_id(String consumer_instn_id) {
		this.consumer_instn_id = consumer_instn_id;
	}
	public String getConsumer_id() {
		return consumer_id;
	}
	public void setConsumer_id(String consumer_id) {
		this.consumer_id = consumer_id;
	}
	public String getFmt_consumer_id() {
		return fmt_consumer_id;
	}
	public void setFmt_consumer_id(String fmt_consumer_id) {
		this.fmt_consumer_id = fmt_consumer_id;
	}
	public String getConsumer_first_name() {
		return consumer_first_name;
	}
	public void setConsumer_first_name(String consumer_first_name) {
		this.consumer_first_name = consumer_first_name;
	}
	public String getConsumer_last_name() {
		return consumer_last_name;
	}
	public void setConsumer_last_name(String consumer_last_name) {
		this.consumer_last_name = consumer_last_name;
	}
	public String getOrig_txn_type() {
		return orig_txn_type;
	}
	public void setOrig_txn_type(String orig_txn_type) {
		this.orig_txn_type = orig_txn_type;
	}
	public String getAddress_type() {
		return address_type;
	}
	public void setAddress_type(String address_type) {
		this.address_type = address_type;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	
	public String getIndex() {
		return index;
	}
	public void setIndex(String index) {
		this.index = index;
	}
	
	public String getPg_url_shortcode() {
		return pg_url_shortcode;
	}
	public void setPg_url_shortcode(String pg_url_shortcode) {
		this.pg_url_shortcode = pg_url_shortcode;
	}
	
	public String getInvoice_date() {
		return invoice_date;
	}
	public void setInvoice_date(String invoice_date) {
		this.invoice_date = invoice_date;
	}
	public String getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	
	public String getMerch_id() {
		return merch_id;
	}
	public void setMerch_id(String merch_id) {
		this.merch_id = merch_id;
	}
	public ArrayList<AttemptData> getAttempt_details() {
		return attempt_details;
	}
	public void setAttempt_details(ArrayList<AttemptData> attempt_details) {
		this.attempt_details = attempt_details;
	}
	public Double getRev_amt() {
		return rev_amt;
	}
	public void setRev_amt(Double rev_amt) {
		this.rev_amt = rev_amt;
	}
	public String getCard_holder_name() {
		return card_holder_name;
	}
	public void setCard_holder_name(String card_holder_name) {
		this.card_holder_name = card_holder_name;
	}
	@Override
	public String toString() {
		return "InquirePayList [name=" + name + ", ver=" + ver
				+ ", payment_reference=" + payment_reference
				+ ", payment_date=" + payment_date + ", invoice_id="
				+ invoice_id + ", store_id=" + store_id
				+ ", operator_device_id=" + operator_device_id
				+ ", fmt_operator_id=" + fmt_operator_id + ", cr_dr_ind="
				+ cr_dr_ind + ", invoice_amt=" + invoice_amt + ", total_amt="
				+ total_amt + ", remarks=" + remarks + ", sub_status="
				+ sub_status + ", related_reference=" + related_reference
				+ ", short_code=" + short_code + ", consumer_instn_id="
				+ consumer_instn_id + ", consumer_id=" + consumer_id
				+ ", fmt_consumer_id=" + fmt_consumer_id
				+ ", consumer_first_name=" + consumer_first_name
				+ ", consumer_last_name=" + consumer_last_name
				+ ", orig_txn_type=" + orig_txn_type + ", address_type="
				+ address_type + ", address=" + address + ", index=" + index
				+ ", pg_url_shortcode=" + pg_url_shortcode + ", invoice_date="
				+ invoice_date + ", addnl_info=" + addnl_info + ", revd_amt="
				+ revd_amt + ", rev_amt=" + rev_amt + ", event_id=" + event_id
				+ ", merch_id=" + merch_id + ", card_holder_name="
				+ card_holder_name + ", attempt_details=" + attempt_details
				+ "]";
	}
}
