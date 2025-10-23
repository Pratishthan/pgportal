package com.fonepaisa.portal.dto.process;

public class TransResponseData {
	private String payment_reference;
	private String err_msg;
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getErr_msg() {
		return err_msg;
	}
	public void setErr_msg(String err_msg) {
		this.err_msg = err_msg;
	}
	@Override
	public String toString() {
		return "TransResponseData [payment_reference=" + payment_reference + ", err_msg=" + err_msg + "]";
	}
	

}
