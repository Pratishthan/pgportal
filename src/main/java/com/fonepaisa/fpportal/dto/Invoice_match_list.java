package com.fonepaisa.fpportal.dto;

public class Invoice_match_list {

	private String invoice_id;
	private String pay_ref;
	private String amount;
	private String tot_amt;
	private String partial_flag;
	private String partial_amt;
	private String inv_date;
	
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}
	public String getPay_ref() {
		return pay_ref;
	}
	public void setPay_ref(String pay_ref) {
		this.pay_ref = pay_ref;
	}
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public String getTot_amt() {
		return tot_amt;
	}
	public void setTot_amt(String tot_amt) {
		this.tot_amt = tot_amt;
	}
	public String getPartial_flag() {
		return partial_flag;
	}
	public void setPartial_flag(String partial_flag) {
		this.partial_flag = partial_flag;
	}
	public String getPartial_amt() {
		return partial_amt;
	}
	public void setPartial_amt(String partial_amt) {
		this.partial_amt = partial_amt;
	}
	public String getInv_date() {
		return inv_date;
	}
	public void setInv_date(String inv_date) {
		this.inv_date = inv_date;
	}
	@Override
	public String toString() {
		return "Invoice_match_list [invoice_id=" + invoice_id + ", pay_ref="
				+ pay_ref + ", amount=" + amount + ", tot_amt=" + tot_amt
				+ ", partial_flag=" + partial_flag + ", partial_amt="
				+ partial_amt + ", inv_date=" + inv_date + "]";
	}

	
}
