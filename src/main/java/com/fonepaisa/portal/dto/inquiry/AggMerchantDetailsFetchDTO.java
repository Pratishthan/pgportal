package com.fonepaisa.portal.dto.inquiry;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class AggMerchantDetailsFetchDTO extends InquiryRequestDTO{
	private ArrayList<AggMerchantDetailsData> requests;
	private String merchant_id;
	private String name;
	private String sales_person;
	private String onboarding_date;
	private BigDecimal ag_tot_vol_today;
	private BigDecimal ag_tot_vol_week;
	private BigDecimal ag_tot_vol_month;
	private BigDecimal ag_tot_vol_year;
	private BigDecimal ag_tot_vol_till_date;
	private BigInteger ag_tot_cnt_today;
	private BigInteger ag_tot_cnt_week;
	private BigInteger ag_tot_cnt_month;
	private BigInteger ag_tot_cnt_year;
	private BigInteger ag_tot_cnt_till_date;
	private BigDecimal ag_tot_tdr_today;
	private BigDecimal ag_tot_tdr_week;
	private BigDecimal ag_tot_tdr_month;
	private BigDecimal ag_tot_tdr_year;
	private BigDecimal ag_tot_tdr_till_date;
	private BigDecimal ag_tot_tax_today;
	private BigDecimal ag_tot_tax_week;
	private BigDecimal ag_tot_tax_month;
	private BigDecimal ag_tot_tax_year;
	private BigDecimal ag_tot_tax_till_date;

	
	public AggMerchantDetailsFetchDTO() {
		requests =  new ArrayList<AggMerchantDetailsData>();
		merchant_id = "";
		name		= "";
		sales_person = "";
		onboarding_date = "";
		ag_tot_vol_today = CommonUtil.initAmount();
		ag_tot_vol_week = CommonUtil.initAmount();
		ag_tot_vol_month = CommonUtil.initAmount();
		ag_tot_vol_year = CommonUtil.initAmount();
		ag_tot_vol_till_date = CommonUtil.initAmount();
		ag_tot_cnt_today = new BigInteger("0");
		ag_tot_cnt_week = new BigInteger("0");
		ag_tot_cnt_month = new BigInteger("0");
		ag_tot_cnt_year = new BigInteger("0");
		ag_tot_cnt_till_date = new BigInteger("0");
		ag_tot_tdr_today = CommonUtil.initAmount();
		ag_tot_tdr_week = CommonUtil.initAmount();
		ag_tot_tdr_month = CommonUtil.initAmount();
		ag_tot_tdr_year = CommonUtil.initAmount();
		ag_tot_tdr_till_date = CommonUtil.initAmount();
		ag_tot_tax_today = CommonUtil.initAmount();
		ag_tot_tax_week = CommonUtil.initAmount();
		ag_tot_tax_month = CommonUtil.initAmount();
		ag_tot_tax_year = CommonUtil.initAmount();
		ag_tot_tax_till_date = CommonUtil.initAmount();

	}



	public ArrayList<AggMerchantDetailsData> getRequests() {
		return requests;
	}



	public void setRequests(ArrayList<AggMerchantDetailsData> requests) {
		this.requests = requests;
	}



	public String getMerchant_id() {
		return merchant_id;
	}



	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}



	public String getName() {
		return name;
	}



	public void setName(String name) {
		this.name = name;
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



	public BigDecimal getAg_tot_vol_today() {
		return ag_tot_vol_today;
	}



	public void setAg_tot_vol_today(BigDecimal ag_tot_vol_today) {
		this.ag_tot_vol_today = ag_tot_vol_today;
	}



	public BigDecimal getAg_tot_vol_week() {
		return ag_tot_vol_week;
	}



	public void setAg_tot_vol_week(BigDecimal ag_tot_vol_week) {
		this.ag_tot_vol_week = ag_tot_vol_week;
	}



	public BigDecimal getAg_tot_vol_month() {
		return ag_tot_vol_month;
	}



	public void setAg_tot_vol_month(BigDecimal ag_tot_vol_month) {
		this.ag_tot_vol_month = ag_tot_vol_month;
	}



	public BigDecimal getAg_tot_vol_year() {
		return ag_tot_vol_year;
	}



	public void setAg_tot_vol_year(BigDecimal ag_tot_vol_year) {
		this.ag_tot_vol_year = ag_tot_vol_year;
	}



	public BigDecimal getAg_tot_vol_till_date() {
		return ag_tot_vol_till_date;
	}



	public void setAg_tot_vol_till_date(BigDecimal ag_tot_vol_till_date) {
		this.ag_tot_vol_till_date = ag_tot_vol_till_date;
	}



	public BigInteger getAg_tot_cnt_today() {
		return ag_tot_cnt_today;
	}



	public void setAg_tot_cnt_today(BigInteger ag_tot_cnt_today) {
		this.ag_tot_cnt_today = ag_tot_cnt_today;
	}



	public BigInteger getAg_tot_cnt_week() {
		return ag_tot_cnt_week;
	}



	public void setAg_tot_cnt_week(BigInteger ag_tot_cnt_week) {
		this.ag_tot_cnt_week = ag_tot_cnt_week;
	}



	public BigInteger getAg_tot_cnt_month() {
		return ag_tot_cnt_month;
	}



	public void setAg_tot_cnt_month(BigInteger ag_tot_cnt_month) {
		this.ag_tot_cnt_month = ag_tot_cnt_month;
	}



	public BigInteger getAg_tot_cnt_year() {
		return ag_tot_cnt_year;
	}



	public void setAg_tot_cnt_year(BigInteger ag_tot_cnt_year) {
		this.ag_tot_cnt_year = ag_tot_cnt_year;
	}



	public BigInteger getAg_tot_cnt_till_date() {
		return ag_tot_cnt_till_date;
	}



	public void setAg_tot_cnt_till_date(BigInteger ag_tot_cnt_till_date) {
		this.ag_tot_cnt_till_date = ag_tot_cnt_till_date;
	}



	public BigDecimal getAg_tot_tdr_today() {
		return ag_tot_tdr_today;
	}



	public void setAg_tot_tdr_today(BigDecimal ag_tot_tdr_today) {
		this.ag_tot_tdr_today = ag_tot_tdr_today;
	}



	public BigDecimal getAg_tot_tdr_week() {
		return ag_tot_tdr_week;
	}



	public void setAg_tot_tdr_week(BigDecimal ag_tot_tdr_week) {
		this.ag_tot_tdr_week = ag_tot_tdr_week;
	}



	public BigDecimal getAg_tot_tdr_month() {
		return ag_tot_tdr_month;
	}



	public void setAg_tot_tdr_month(BigDecimal ag_tot_tdr_month) {
		this.ag_tot_tdr_month = ag_tot_tdr_month;
	}



	public BigDecimal getAg_tot_tdr_year() {
		return ag_tot_tdr_year;
	}



	public void setAg_tot_tdr_year(BigDecimal ag_tot_tdr_year) {
		this.ag_tot_tdr_year = ag_tot_tdr_year;
	}



	public BigDecimal getAg_tot_tdr_till_date() {
		return ag_tot_tdr_till_date;
	}



	public void setAg_tot_tdr_till_date(BigDecimal ag_tot_tdr_till_date) {
		this.ag_tot_tdr_till_date = ag_tot_tdr_till_date;
	}



	public BigDecimal getAg_tot_tax_today() {
		return ag_tot_tax_today;
	}



	public void setAg_tot_tax_today(BigDecimal ag_tot_tax_today) {
		this.ag_tot_tax_today = ag_tot_tax_today;
	}



	public BigDecimal getAg_tot_tax_week() {
		return ag_tot_tax_week;
	}



	public void setAg_tot_tax_week(BigDecimal ag_tot_tax_week) {
		this.ag_tot_tax_week = ag_tot_tax_week;
	}



	public BigDecimal getAg_tot_tax_month() {
		return ag_tot_tax_month;
	}



	public void setAg_tot_tax_month(BigDecimal ag_tot_tax_month) {
		this.ag_tot_tax_month = ag_tot_tax_month;
	}



	public BigDecimal getAg_tot_tax_year() {
		return ag_tot_tax_year;
	}



	public void setAg_tot_tax_year(BigDecimal ag_tot_tax_year) {
		this.ag_tot_tax_year = ag_tot_tax_year;
	}



	public BigDecimal getAg_tot_tax_till_date() {
		return ag_tot_tax_till_date;
	}



	public void setAg_tot_tax_till_date(BigDecimal ag_tot_tax_till_date) {
		this.ag_tot_tax_till_date = ag_tot_tax_till_date;
	}


	
}