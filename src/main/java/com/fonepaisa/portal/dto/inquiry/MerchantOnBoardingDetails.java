package com.fonepaisa.portal.dto.inquiry;

public class MerchantOnBoardingDetails {
	private String merchant_id;
	private String merchant_name;
	private String agg_name;
	private String agg_id;
	private String sales_person;
	private String onboarding_date;
	
	public MerchantOnBoardingDetails() {
		merchant_id = "";
		merchant_name = "";
		agg_name = "";
		agg_id = "" ;
		sales_person = "";
		onboarding_date = "";	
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
	public String getAgg_name() {
		return agg_name;
	}
	public void setAgg_name(String agg_name) {
		this.agg_name = agg_name;
	}
	public String getAgg_id() {
		return agg_id;
	}
	public void setAgg_id(String agg_id) {
		this.agg_id = agg_id;
	}
	public String getSales_person() {
		return sales_person;
	}
	public void setSales_person(String sales_person) {
		this.sales_person = sales_person;
	}
	public String getOnboarding_date() {
		return onboarding_date;
	}
	public void setOnboarding_date(String onboarding_date) {
		this.onboarding_date = onboarding_date;
	}

	
}
