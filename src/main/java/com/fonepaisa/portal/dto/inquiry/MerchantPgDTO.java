package com.fonepaisa.portal.dto.inquiry;

public class MerchantPgDTO {
	private String merchant_id;
	private String srl_num;
	private String pg_id;
	private String addnl_params;
	private Integer priority;
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	public String getPg_id() {
		return pg_id;
	}
	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}
	public String getAddnl_params() {
		return addnl_params;
	}
	public void setAddnl_params(String addnl_params) {
		this.addnl_params = addnl_params;
	}
	public Integer getPriority() {
		return priority;
	}
	public void setPriority(Integer priority) {
		this.priority = priority;
	}
}
