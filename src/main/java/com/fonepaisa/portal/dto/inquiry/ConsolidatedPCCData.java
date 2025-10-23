package com.fonepaisa.portal.dto.inquiry;

public class ConsolidatedPCCData {

	private String chrg_event_id;
	private Double merchant_payout_amt;
	private Double invoice_amt;
	private Double tdr;
	private Double tax_amt;
	private Double fee;
	private Double fee_tax;
	private Double tran_amt;
	private Double chrg_amt;
	private Double chrg_tax_amt;
	private Double expected_amt;
	private String excp_payment_date;
	private String key;
	private String consolidated_id;
	private String epg_name;
	public ConsolidatedPCCData() {
		chrg_event_id = "";
		merchant_payout_amt = 0.0;
		invoice_amt = 0.0;
		tdr = 0.0;
		tax_amt = 0.0;
		fee = 0.0;
		fee_tax = 0.0;
		tran_amt = 0.0;
		chrg_amt = 0.0;
		chrg_tax_amt = 0.0;
		expected_amt = 0.0;
		key ="";
		consolidated_id = "";
		epg_name = "";
	}
	public String getChrg_event_id() {
		return chrg_event_id;
	}
	public void setChrg_event_id(String chrg_event_id) {
		this.chrg_event_id = chrg_event_id;
	}
	public Double getMerchant_payout_amt() {
		return merchant_payout_amt;
	}
	public void setMerchant_payout_amt(Double merchant_payout_amt) {
		this.merchant_payout_amt = merchant_payout_amt;
	}
	public Double getInvoice_amt() {
		return invoice_amt;
	}
	public void setInvoice_amt(Double invoice_amt) {
		this.invoice_amt = invoice_amt;
	}
	public Double getTdr() {
		return tdr;
	}
	public void setTdr(Double tdr) {
		this.tdr = tdr;
	}
	public Double getTax_amt() {
		return tax_amt;
	}
	public void setTax_amt(Double tax_amt) {
		this.tax_amt = tax_amt;
	}
	public Double getFee() {
		return fee;
	}
	public void setFee(Double fee) {
		this.fee = fee;
	}
	public Double getFee_tax() {
		return fee_tax;
	}
	public void setFee_tax(Double fee_tax) {
		this.fee_tax = fee_tax;
	}
	public Double getTran_amt() {
		return tran_amt;
	}
	public void setTran_amt(Double tran_amt) {
		this.tran_amt = tran_amt;
	}
	public Double getChrg_amt() {
		return chrg_amt;
	}
	public void setChrg_amt(Double chrg_amt) {
		this.chrg_amt = chrg_amt;
	}
	public Double getChrg_tax_amt() {
		return chrg_tax_amt;
	}
	public void setChrg_tax_amt(Double chrg_tax_amt) {
		this.chrg_tax_amt = chrg_tax_amt;
	}
	public Double getExpected_amt() {
		return expected_amt;
	}
	public void setExpected_amt(Double expected_amt) {
		this.expected_amt = expected_amt;
	}
	public String getExcp_payment_date() {
		return excp_payment_date;
	}
	public void setExcp_payment_date(String excp_payment_date) {
		this.excp_payment_date = excp_payment_date;
	}
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}
	public String getConsolidated_id() {
		return consolidated_id;
	}
	public void setConsolidated_id(String consolidated_id) {
		this.consolidated_id = consolidated_id;
	}
	public String getEpg_name() {
		return epg_name;
	}
	public void setEpg_name(String epg_name) {
		this.epg_name = epg_name;
	}
	
	
}
