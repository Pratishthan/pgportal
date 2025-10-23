package com.fonepaisa.portal.dto.inquiry;


public class PCCData {

	private String payment_reference;
	private String srl_num;
	private String chrg_event_id;
	private String payment_date;
	private Double merchant_payout_amt;
	private Double invoice_amt;
	private Character dr_cr_ind;
	private Double tdr;
	private Double tax_amt;
	private Double fee;
	private Double fee_tax;
	private String pg_id;
	private String pg_payment_reference;
	private Double tran_amt;
	private Double chrg_amt;
	private Double chrg_tax_amt;
	private Double expected_amt;
	private String calc_src;
	private String merchant_id;
	private String excp_payment_date;
	private String created_at;
	private String created_by;
	private String last_edited_at;
	private String last_edited_by;
	private Integer mod_count;
	private String epg_id;
	private String key;
	private String merchant_name;
	
	 public PCCData() {
		 payment_reference = "";
		 srl_num = "";
		 chrg_event_id = "";
		 payment_date = "";
		 merchant_payout_amt = 0.0;
		 invoice_amt = 0.0;
		 tdr = 0.0;
		 tax_amt = 0.0;
		 fee = 0.0;
		 fee_tax = 0.0;
		 pg_id = "";
		 pg_payment_reference = "";
		 tran_amt = 0.0;
		 chrg_amt = 0.0;
		 chrg_tax_amt = 0.0;
		 expected_amt = 0.0;
		 calc_src = "";
		 merchant_id = "";
		 excp_payment_date = "";
		 created_at = "";
		 created_by = "";
		 last_edited_at = "";
		 last_edited_by = "";
		 epg_id = "";
		 key = "";
		 merchant_name ="";
	}

	
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	public String getChrg_event_id() {
		return chrg_event_id;
	}
	public void setChrg_event_id(String chrg_event_id) {
		this.chrg_event_id = chrg_event_id;
	}
	public String getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(String payment_date) {
		this.payment_date = payment_date;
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
	public Character getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(Character dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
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
	public String getPg_id() {
		return pg_id;
	}
	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}
	public String getPg_payment_reference() {
		return pg_payment_reference;
	}
	public void setPg_payment_reference(String pg_payment_reference) {
		this.pg_payment_reference = pg_payment_reference;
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
	public String getCalc_src() {
		return calc_src;
	}
	public void setCalc_src(String calc_src) {
		this.calc_src = calc_src;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getExcp_payment_date() {
		return excp_payment_date;
	}
	public void setExcp_payment_date(String excp_payment_date) {
		this.excp_payment_date = excp_payment_date;
	}
	public String getCreated_at() {
		return created_at;
	}
	public void setCreated_at(String created_at) {
		this.created_at = created_at;
	}
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	public String getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(String last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	public String getEpg_id() {
		return epg_id;
	}
	public void setEpg_id(String epg_id) {
		this.epg_id = epg_id;
	}
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}
	public String getMerchant_name() {
		return merchant_name;
	}
	public void setMerchant_name(String merchant_name) {
		this.merchant_name = merchant_name;
	}
}
