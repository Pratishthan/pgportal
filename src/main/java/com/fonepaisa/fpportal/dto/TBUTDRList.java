package com.fonepaisa.fpportal.dto;

public class TBUTDRList {
	public String payment_reference;
	public Double tdr;
	public Double tax_amt;
	public Character tax_applicable;
	public String tax_calc_source;
	public Double merchant_payout_amt;

	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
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
	public Character getTax_applicable() {
		return tax_applicable;
	}
	public void setTax_applicable(Character tax_applicable) {
		this.tax_applicable = tax_applicable;
	}
	public String getTax_calc_source() {
		return tax_calc_source;
	}
	public void setTax_calc_source(String tax_calc_source) {
		this.tax_calc_source = tax_calc_source;
	}
	public Double getMerchant_payout_amt() {
		return merchant_payout_amt;
	}
	public void setMerchant_payout_amt(Double merchant_payout_amt) {
		this.merchant_payout_amt = merchant_payout_amt;
	}
	@Override
	public String toString() {
		return "TBUTDRList [payment_reference=" + payment_reference + ", tdr="
				+ tdr + ", tax_amt=" + tax_amt + ", tax_applicable="
				+ tax_applicable + ", tax_calc_source=" + tax_calc_source
				+ ", merchant_payout_amt=" + merchant_payout_amt + "]";
	}
		
	
}
