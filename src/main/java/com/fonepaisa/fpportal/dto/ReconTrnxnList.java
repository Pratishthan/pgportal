package com.fonepaisa.fpportal.dto;

import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

public class ReconTrnxnList{
	
	private String payment_reference;
	private String pg_txn_id;
	private String pg_payment_reference;
	private String pg_id;
	private String address_type;
	private String pay_instn_id;
	private String amt;
	private String dr_cr_ind;
	private String payment_date;
	private String xfer_date;
	
	public String getAmt() {
		return amt;
	}
	public void setAmt(String amt) {
		this.amt = amt;
	}
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getPg_txn_id() {
		return pg_txn_id;
	}
	public void setPg_txn_id(String pg_txn_id) {
		this.pg_txn_id = pg_txn_id;
	}
	public String getPg_payment_reference() {
		return pg_payment_reference;
	}
	public void setPg_payment_reference(String pg_payment_reference) {
		this.pg_payment_reference = pg_payment_reference;
	}
	public String getAddress_type() {
		return address_type;
	}
	public void setAddress_type(String address_type) {
		this.address_type = address_type;
	}
	public String getPay_instn_id() {
		return pay_instn_id;
	}
	public void setPay_instn_id(String pay_instn_id) {
		this.pay_instn_id = pay_instn_id;
	}
	public String getPg_id() {
		return pg_id;
	}
	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}
	public String getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(String dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	public String getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(String payment_date) {
		this.payment_date = payment_date;
	}
	public String getXfer_date() {
		return xfer_date;
	}
	public void setXfer_date(String xfer_date) {
		this.xfer_date = xfer_date;
	}
	@Override
	public String toString() {
		return "ReconTrnxnList [payment_reference=" + payment_reference
				+ ", pg_txn_id=" + pg_txn_id + ", pg_payment_reference="
				+ pg_payment_reference + ", pg_id=" + pg_id + ", address_type="
				+ address_type + ", pay_instn_id=" + pay_instn_id + ", amt="
				+ amt + ", dr_cr_ind=" + dr_cr_ind + ", payment_date="
				+ payment_date + ", xfer_date=" + xfer_date + "]";
	}

	
	
}