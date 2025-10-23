package com.fonepaisa.fpportal.dto;

public class RevTranDTO {
	private String orig_pay_ref;
	private String rev_pay_ref;
	private char status;
	private float rev_amt;
	private String invoice_id;
	public String getOrig_pay_ref() {
		return orig_pay_ref;
	}
	public void setOrig_pay_ref(String orig_pay_ref) {
		this.orig_pay_ref = orig_pay_ref;
	}
	public String getRev_pay_ref() {
		return rev_pay_ref;
	}
	public void setRev_pay_ref(String rev_pay_ref) {
		this.rev_pay_ref = rev_pay_ref;
	}
	public char getStatus() {
		return status;
	}
	public void setStatus(char status) {
		this.status = status;
	}
	public float getRev_amt() {
		return rev_amt;
	}
	public void setRev_amt(float rev_amt) {
		this.rev_amt = rev_amt;
	}
	
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}
	@Override
	public String toString() {
		return "RevTranDTO [orig_pay_ref=" + orig_pay_ref + ", rev_pay_ref="
				+ rev_pay_ref + ", status=" + status + ", rev_amt=" + rev_amt
				+ ", reference=" + invoice_id + "]";
	}
	
}
