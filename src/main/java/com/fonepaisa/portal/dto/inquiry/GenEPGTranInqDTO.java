package com.fonepaisa.portal.dto.inquiry;

import java.io.Serializable;


public class GenEPGTranInqDTO implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 11212122;
	private String pg_txn_id = "";//reqtest_portal_start.sh
	private String app_id = "";
	private String cust_id = "";//req
	private String partner_ref = "";//resp
	private String sign = "";
	private String cust_ref = "";
	private Double amt = 0.0;
	private String virtual_address = "";
	private String merchant_name = "";
	private String note = "";
	private String upi_txn_id = "";
	private String bank_ref_no = "";//resp
	private String bene_ref_no = "";
	private String tran_date = "";//resp
	private String status = "";
	private String err_code = "";//resp
	private String err_msg = "";//resp
	private String name_in_bank = "";
	private String async_response=  "";
	private String callback_url=  "";
	private String bank_name=  "";
	public String getPg_txn_id() {
		return pg_txn_id;
	}
	public void setPg_txn_id(String pg_txn_id) {
		this.pg_txn_id = pg_txn_id;
	}
	public String getApp_id() {
		return app_id;
	}
	public void setApp_id(String app_id) {
		this.app_id = app_id;
	}
	public String getCust_id() {
		return cust_id;
	}
	public void setCust_id(String cust_id) {
		this.cust_id = cust_id;
	}
	
	
	public String getPartner_ref() {
		return partner_ref;
	}
	public void setPartner_ref(String partner_ref) {
		this.partner_ref = partner_ref;
	}
	public String getSign() {
		return sign;
	}
	public void setSign(String sign) {
		this.sign = sign;
	}
	public String getCust_ref() {
		return cust_ref;
	}
	public void setCust_ref(String cust_ref) {
		this.cust_ref = cust_ref;
	}
	public Double getAmt() {
		return amt;
	}
	public void setAmt(Double amt) {
		this.amt = amt;
	}
	public String getVirtual_address() {
		return virtual_address;
	}
	public void setVirtual_address(String virtual_address) {
		this.virtual_address = virtual_address;
	}
	public String getMerchant_name() {
		return merchant_name;
	}
	public void setMerchant_name(String merchant_name) {
		this.merchant_name = merchant_name;
	}
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	public String getUpi_txn_id() {
		return upi_txn_id;
	}
	public void setUpi_txn_id(String upi_txn_id) {
		this.upi_txn_id = upi_txn_id;
	}
	public String getBank_ref_no() {
		return bank_ref_no;
	}
	public void setBank_ref_no(String bank_ref_no) {
		this.bank_ref_no = bank_ref_no;
	}
	public String getBene_ref_no() {
		return bene_ref_no;
	}
	public void setBene_ref_no(String bene_ref_no) {
		this.bene_ref_no = bene_ref_no;
	}
	public String getTran_date() {
		return tran_date;
	}
	public void setTran_date(String tran_date) {
		this.tran_date = tran_date;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getErr_code() {
		return err_code;
	}
	public void setErr_code(String err_code) {
		this.err_code = err_code;
	}
	public String getErr_msg() {
		return err_msg;
	}
	public void setErr_msg(String err_msg) {
		this.err_msg = err_msg;
	}
	public String getName_in_bank() {
		return name_in_bank;
	}
	public void setName_in_bank(String name_in_bank) {
		this.name_in_bank = name_in_bank;
	}
	public String getAsync_response() {
		return async_response;
	}
	public void setAsync_response(String async_response) {
		this.async_response = async_response;
	}
	public String getCallback_url() {
		return callback_url;
	}
	public void setCallback_url(String callback_url) {
		this.callback_url = callback_url;
	}
	public String getBank_name() {
		return bank_name;
	}
	public void setBank_name(String bank_name) {
		this.bank_name = bank_name;
	}
	@Override
	public String toString() {
		return "GenEPGTranInqDTO [pg_txn_id=" + pg_txn_id + ", app_id=" + app_id + ", cust_id=" + cust_id
				+ ", partner_ref=" + partner_ref + ", sign=" + sign + ", cust_ref=" + cust_ref + ", amt=" + amt
				+ ", virtual_address=" + virtual_address + ", merchant_name=" + merchant_name + ", note=" + note
				+ ", upi_txn_id=" + upi_txn_id
				+ ", bank_ref_no=" + bank_ref_no + ", bene_ref_no=" + bene_ref_no
				+ ", tran_date=" + tran_date + ", status=" + status + ", err_code=" + err_code + ", err_msg=" + err_msg
				+ ", name_in_bank=" + name_in_bank + ", async_response=" + async_response + ", callback_url="
				+ callback_url + ", bank_name=" + bank_name + "]";
	}
	
	
}
