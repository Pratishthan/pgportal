package com.fonepaisa.portal.dto.inquiry;

public class TransferDTO {
	private String merchant_id;
	private String merchant_name;
	private String utr_no;
	private String Payout_amt;
	private String Payout_date;
	private String Settlement_date;
	private Character payout_amt_dr_cr_ind;
	private Double adjustment_amt = 0.0;
	private Character adjustment_amt_dr_cr_ind;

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
	public String getUtr_no() {
		return utr_no;
	}
	public void setUtr_no(String utr_no) {
		this.utr_no = utr_no;
	}
	public String getPayout_amt() {
		return Payout_amt;
	}
	public void setPayout_amt(String payout_amt) {
		Payout_amt = payout_amt;
	}
	public String getPayout_date() {
		return Payout_date;
	}
	public void setPayout_date(String payout_date) {
		Payout_date = payout_date;
	}
	public String getSettlement_date() {
		return Settlement_date;
	}
	public void setSettlement_date(String settlement_date) {
		Settlement_date = settlement_date;
	}
	public Character getPayout_amt_dr_cr_ind() {
		return payout_amt_dr_cr_ind;
	}
	public void setPayout_amt_dr_cr_ind(Character payout_amt_dr_cr_ind) {
		this.payout_amt_dr_cr_ind = payout_amt_dr_cr_ind;
	}
	public Double getAdjustment_amt() {
		return adjustment_amt;
	}
	public void setAdjustment_amt(Double adjustment_amt) {
		this.adjustment_amt = adjustment_amt;
	}
	public Character getAdjustment_amt_dr_cr_ind() {
		return adjustment_amt_dr_cr_ind;
	}
	public void setAdjustment_amt_dr_cr_ind(Character adjustment_amt_dr_cr_ind) {
		this.adjustment_amt_dr_cr_ind = adjustment_amt_dr_cr_ind;
	}
	@Override
	public String toString() {
		return "TransferDTO [merchant_id=" + merchant_id + ", merchant_name=" + merchant_name + ", utr_no=" + utr_no
				+ ", Payout_amt=" + Payout_amt + ", Payout_date=" + Payout_date + ", Settlement_date=" + Settlement_date
				+ ", payout_amt_dr_cr_ind=" + payout_amt_dr_cr_ind + ", adjustment_amt=" + adjustment_amt
				+ ", adjustment_amt_dr_cr_ind=" + adjustment_amt_dr_cr_ind + "]";
	}

}
