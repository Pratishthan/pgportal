package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "PAYMENT_CHRG_CALC")
public class PCC extends TimestampFields implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 7955086964418918501L;
	private String payment_reference;
	private String srl_num;
	private String chrg_event_id;
	private Date payment_date;
	private Double merchant_payout_amt;
	private Double invoice_amt;
	private Character dr_cr_ind;
	private Double tdr;
	private Double tax_amt;
	private Double fee_amt;
	private Double fee_tax;
	private String pg_id;
	private String pg_payment_reference;
	private Double tran_amt;
	private Double chrg_amt;
	private Double chrg_tax_amt;
	private Double expected_amt;
	private String calc_src;
	private String merchant_id;
	private Date excp_payment_date;
	
	@Id
	@Column(name = "payment_reference")
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	@Id
	@Column(name = "srl_num")
	public String getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	@Id
	@Column(name = "chrg_event_id")
	public String getChrg_event_id() {
		return chrg_event_id;
	}
	public void setChrg_event_id(String chrg_event_id) {
		this.chrg_event_id = chrg_event_id;
	}
	@Column(name = "payment_date")
	public Date getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(Date payment_date) {
		this.payment_date = payment_date;
	}
	@Column(name = "merchant_payout_amt")
	public Double getMerchant_payout_amt() {
		return merchant_payout_amt;
	}
	public void setMerchant_payout_amt(Double merchant_payout_amt) {
		this.merchant_payout_amt = merchant_payout_amt;
	}
	@Column(name = "invoice_amt")
	public Double getInvoice_amt() {
		return invoice_amt;
	}
	public void setInvoice_amt(Double invoice_amt) {
		this.invoice_amt = invoice_amt;
	}
	@Column(name = "dr_cr_ind")
	public Character getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(Character dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	@Column(name = "tdr")
	public Double getTdr() {
		return tdr;
	}
	public void setTdr(Double tdr) {
		this.tdr = tdr;
	}
	@Column(name = "tax_amt")
	public Double getTax_amt() {
		return tax_amt;
	}
	public void setTax_amt(Double tax_amt) {
		this.tax_amt = tax_amt;
	}
	@Column(name = "fee_amt")
	public Double getFee_amt() {
		return fee_amt;
	}
	public void setFee_amt(Double fee_amt) {
		this.fee_amt = fee_amt;
	}
	@Column(name = "fee_tax")
	public Double getFee_tax() {
		return fee_tax;
	}
	public void setFee_tax(Double fee_tax) {
		this.fee_tax = fee_tax;
	}
	@Column(name = "pg_id")
	public String getPg_id() {
		return pg_id;
	}
	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}
	@Column(name = "pg_payment_reference")
	public String getPg_payment_reference() {
		return pg_payment_reference;
	}
	public void setPg_payment_reference(String pg_payment_reference) {
		this.pg_payment_reference = pg_payment_reference;
	}
	@Column(name = "tran_amt")
	public Double getTran_amt() {
		return tran_amt;
	}
	public void setTran_amt(Double tran_amt) {
		this.tran_amt = tran_amt;
	}
	@Column(name = "chrg_amt")
	public Double getChrg_amt() {
		return chrg_amt;
	}
	public void setChrg_amt(Double chrg_amt) {
		this.chrg_amt = chrg_amt;
	}
	@Column(name = "chrg_tax_amt")
	public Double getChrg_tax_amt() {
		return chrg_tax_amt;
	}
	public void setChrg_tax_amt(Double chrg_tax_amt) {
		this.chrg_tax_amt = chrg_tax_amt;
	}
	@Column(name = "expected_amt")
	public Double getExpected_amt() {
		return expected_amt;
	}
	public void setExpected_amt(Double expected_amt) {
		this.expected_amt = expected_amt;
	}
	@Column(name = "calc_src")
	public String getCalc_src() {
		return calc_src;
	}
	public void setCalc_src(String calc_src) {
		this.calc_src = calc_src;
	}
	@Column(name = "merchant_id")
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	@Column(name = "excp_payment_date")
	public Date getExcp_payment_date() {
		return excp_payment_date;
	}
	public void setExcp_payment_date(Date excp_payment_date) {
		this.excp_payment_date = excp_payment_date;
	}

	

}
