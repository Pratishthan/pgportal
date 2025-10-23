package com.fonepaisa.fpportal.dto;

public class TransactionList {
	private String merchant_id;
	private String utr_no;
	private String Payout_amt;
	private String Payout_date;
	private String Settlement_date;
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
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
	@Override
	public String toString() {
		return "TransactionList [merchant_id=" + merchant_id + ", utr_no="
				+ utr_no + ", Payout_amt=" + Payout_amt + ", Payout_date="
				+ Payout_date + ", Settlement_date=" + Settlement_date + "]";
	}

}
