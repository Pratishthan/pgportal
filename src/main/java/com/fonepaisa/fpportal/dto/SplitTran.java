package com.fonepaisa.fpportal.dto;

import java.sql.Date;

/*
 * payment_reference->spi/pmet
bene_id->spi
bene_name->mbt
payment_date->pmet
payout_date->spi
split_invoice_amt->spi
split_payout_reference->spi
payout_reference->spi
payout_amt->spi
tdr->spi
tax_amt->spi
original_invoice_amt->pmet
total_tdr->pmet.tdr
total_tax->pmet.tax_amt
payout_reference->pmet.payout_reference

 */
public class SplitTran {
	private String payment_reference ;
	private String bene_id ;
	private String bene_name ;
	private String payment_date;
	private Date payout_date ;
	private Date instruction_date ;
	private Double split_invoice_amount;
	private String split_payout_reference ;
	private String payout_reference ;
	private Double payout_amt ;
	private Double tdr_amt ;
	private Double tax_amt ;
	private Double orig_invoice_amt ;
	private String total_tdr_amt ;
	private String total_tax_amt ;
	private String merchant_id ;
	private String merchant_name ;
	private String invoice_id;
	private Character cr_dr_ind;
	
	public Character getCr_dr_ind() {
		return cr_dr_ind;
	}

	public void setCr_dr_ind(Character cr_dr_ind) {
		this.cr_dr_ind = cr_dr_ind;
	}

	public String getPayment_reference() {
		return payment_reference;
	}

	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}

	public String getBene_id() {
		return bene_id;
	}

	public void setBene_id(String bene_id) {
		this.bene_id = bene_id;
	}

	public String getBene_name() {
		return bene_name;
	}

	public void setBene_name(String bene_name) {
		this.bene_name = bene_name;
	}

	public String getPayment_date() {
		return payment_date;
	}

	public void setPayment_date(String payment_date) {
		this.payment_date = payment_date;
	}

	public Date getInstruction_date() {
		return instruction_date;
	}

	public void setInstruction_date(Date instruction_date) {
		this.instruction_date = instruction_date;
	}

	public Date getPayout_date() {
		return payout_date;
	}

	public void setPayout_date(Date payout_date) {
		this.payout_date = payout_date;
	}

	public Double getSplit_invoice_amount() {
		return split_invoice_amount;
	}

	public void setSplit_invoice_amount(Double split_invoice_amount) {
		this.split_invoice_amount = split_invoice_amount;
	}

	public String getSplit_payout_reference() {
		return split_payout_reference;
	}

	public void setSplit_payout_reference(String split_payout_reference) {
		this.split_payout_reference = split_payout_reference;
	}

	public String getPayout_reference() {
		return payout_reference;
	}

	public void setPayout_reference(String payout_reference) {
		this.payout_reference = payout_reference;
	}

	public Double getPayout_amt() {
		return payout_amt;
	}

	public void setPayout_amt(Double payout_amt) {
		this.payout_amt = payout_amt;
	}

	public Double getTdr_amt() {
		return tdr_amt;
	}

	public void setTdr_amt(Double tdr_amt) {
		this.tdr_amt = tdr_amt;
	}

	public Double getTax_amt() {
		return tax_amt;
	}

	public void setTax_amt(Double tax_amt) {
		this.tax_amt = tax_amt;
	}

	public Double getOrig_invoice_amt() {
		return orig_invoice_amt;
	}

	public void setOrig_invoice_amt(Double orig_invoice_amt) {
		this.orig_invoice_amt = orig_invoice_amt;
	}
	
	
	
	public String getTotal_tdr_amt() {
		return total_tdr_amt;
	}

	public void setTotal_tdr_amt(String total_tdr_amt) {
		this.total_tdr_amt = total_tdr_amt;
	}

	public String getTotal_tax_amt() {
		return total_tax_amt;
	}

	public void setTotal_tax_amt(String total_tax_amt) {
		this.total_tax_amt = total_tax_amt;
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public String getMerchant_name() {
		return merchant_name;
	}

	public void setMerchant_name(String merchant_name) {
		this.merchant_name = merchant_name;
	}
	public String getInvoice_id() {
		return invoice_id;
	}

	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}

	@Override
	public String toString() {
		return "SplitTran [payment_reference=" + payment_reference
				+ ", bene_id=" + bene_id + ", bene_name=" + bene_name
				+ ", payment_date=" + payment_date + ", payout_date="
				+ payout_date + ", split_invoice_amount="
				+ split_invoice_amount + ", split_payout_reference="
				+ split_payout_reference + ", payout_reference="
				+ payout_reference + ", payout_amt=" + payout_amt
				+ ", tdr_amt=" + tdr_amt + ", tax_amt=" + tax_amt
				+ ", orig_invoice_amt=" + orig_invoice_amt + ", total_tdr_amt="
				+ total_tdr_amt + ", total_tax_amt=" + total_tax_amt
				+ ", merchant_id=" + merchant_id + ", merchant_name="
				+ merchant_name + "]";
	}
	
}
