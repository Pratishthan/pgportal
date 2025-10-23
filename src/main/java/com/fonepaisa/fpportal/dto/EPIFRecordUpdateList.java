package com.fonepaisa.fpportal.dto;

public class EPIFRecordUpdateList {

	private String remarks;
	private String urn;
	private String merchant_id;
	public String getRemarks() {
		return remarks;
	}
	public String getUrn() {
		return urn;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public void setUrn(String urn) {
		this.urn = urn;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	@Override
	public String toString() {
		return "EPIFRecordUpdateList [remarks=" + remarks + ", urn=" + urn
				+ ", merchant_id=" + merchant_id + "]";
	}

}
