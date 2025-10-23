package com.fonepaisa.fpportal.dto;

import java.util.Date;

public class Transaction_detail_list {
	private String consumer_id;
	private String Invoice_id;
	private String Fp_tran_id;
	private Date Invoice_date;
	private double Invoice_amt;
	private double TDR_amt;
	private double TDR_tax_amt;
	private double payout_amt;
	private String merchant_id;
	private char dr_or_cr;
	private String Payout_date;
	private Date Settlement_date;
	private double Convenience_fee;
	private char Nodal_or_escrow_acct;
	private String source_of_fund;
	private String customer_ref;
	private String merchant_name;
	private String store_id;
	private String dispaly_number = "";
	private String remarks = "";
	
	public String getMerchant_name() {
		return merchant_name;
	}
	public void setMerchant_name(String merchant_name) {
		this.merchant_name = merchant_name;
	}
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	public String getConsumer_id() {
		return consumer_id;
	}
	public void setConsumer_id(String consumer_id) {
		this.consumer_id = consumer_id;
	}
	public String getSource_of_fund() {
		return source_of_fund;
	}
	public void setSource_of_fund(String source_of_fund) {
		this.source_of_fund = source_of_fund;
	}
	public char getDr_or_cr() {
		return dr_or_cr;
	}
	public void setDr_or_cr(char dr_or_cr) {
		this.dr_or_cr = dr_or_cr;
	}
	public double getPayout_amt() {
		return payout_amt;
	}
	public void setPayout_amt(double payout_amt) {
		this.payout_amt = payout_amt;
	}
	public String getInvoice_id() {
		return Invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		Invoice_id = invoice_id;
	}
	public String getFp_tran_id() {
		return Fp_tran_id;
	}
	public void setFp_tran_id(String fp_tran_id) {
		Fp_tran_id = fp_tran_id;
	}
	public Date getInvoice_date() {
		return Invoice_date;
	}
	public void setInvoice_date(Date invoice_date) {
		Invoice_date = invoice_date;
	}
	public double getInvoice_amt() {
		return Invoice_amt;
	}
	public void setInvoice_amt(double d) {
		Invoice_amt = d;
	}
	public double getTDR_amt() {
		return TDR_amt;
	}
	public void setTDR_amt(double tDR_amt) {
		TDR_amt = tDR_amt;
	}
	public double getTDR_tax_amt() {
		return TDR_tax_amt;
	}
	public void setTDR_tax_amt(double tDR_tax_amt) {
		TDR_tax_amt = tDR_tax_amt;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getPayout_date() {
		return Payout_date;
	}
	public void setPayout_date(String payout_date) {
		Payout_date = payout_date;
	}
	public Date getSettlement_date() {
		return Settlement_date;
	}
	public void setSettlement_date(Date settlement_date) {
		Settlement_date = settlement_date;
	}
	public double getConvenience_fee() {
		return Convenience_fee;
	}
	public void setConvenience_fee(double convenience_fee) {
		Convenience_fee = convenience_fee;
	}
	public char getNodal_or_escrow_acct() {
		return Nodal_or_escrow_acct;
	}
	public void setNodal_or_escrow_acct(char character) {
		Nodal_or_escrow_acct = character;
	}
	
	public String getCustomer_ref() {
		return customer_ref;
	}
	public void setCustomer_ref(String customer_ref) {
		this.customer_ref = customer_ref;
	}
	
	public String getDispaly_number() {
		return dispaly_number;
	}
	public void setDispaly_number(String dispaly_number) {
		this.dispaly_number = dispaly_number;
	}
	
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	@Override
	public String toString() {
		return "Transaction_detail_list [consumer_id=" + consumer_id
				+ ", Invoice_id=" + Invoice_id + ", Fp_tran_id=" + Fp_tran_id
				+ ", Invoice_date=" + Invoice_date + ", Invoice_amt="
				+ Invoice_amt + ", TDR_amt=" + TDR_amt + ", TDR_tax_amt="
				+ TDR_tax_amt + ", payout_amt=" + payout_amt + ", merchant_id="
				+ merchant_id + ", dr_or_cr=" + dr_or_cr + ", Payout_date="
				+ Payout_date + ", Settlement_date=" + Settlement_date
				+ ", Convenience_fee=" + Convenience_fee
				+ ", Nodal_or_escrow_acct=" + Nodal_or_escrow_acct
				+ ", source_of_fund=" + source_of_fund + ", customer_ref="
				+ customer_ref + "]";
	}
	
	
}
