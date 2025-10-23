package com.fonepaisa.fpportal.dto;

import java.math.BigDecimal;

public class TxnData {
	private String merchant_id;
	private Integer period_id;
	private String fy;
	private Integer mth;
	private BigDecimal invoice_amt;
	private Integer tran_count;
	
	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public Integer getPeriod_id() {
		return period_id;
	}

	public void setPeriod_id(Integer period_id) {
		this.period_id = period_id;
	}

	public String getFy() {
		return fy;
	}

	public void setFy(String fy) {
		this.fy = fy;
	}

	public Integer getMth() {
		return mth;
	}

	public void setMth(Integer mth) {
		this.mth = mth;
	}

	public BigDecimal getInvoice_amt() {
		return invoice_amt;
	}

	public void setInvoice_amt(BigDecimal invoice_amt) {
		this.invoice_amt = invoice_amt;
	}

	public Integer getTran_count() {
		return tran_count;
	}

	public void setTran_count(Integer tran_count) {
		this.tran_count = tran_count;
	}

	@Override
	public String toString() {
		return "TxnData [merchant_id=" + merchant_id + ", period_id="
				+ period_id + ", fy=" + fy + ", mth=" + mth + ", invoice_amt="
				+ invoice_amt + ", tran_count=" + tran_count + "]";
	}
}
