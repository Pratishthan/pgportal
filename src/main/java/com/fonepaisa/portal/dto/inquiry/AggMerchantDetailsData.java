package com.fonepaisa.portal.dto.inquiry;

import java.math.BigDecimal;
import java.math.BigInteger;

import com.fonepaisa.portal.common.CommonUtil;

public class AggMerchantDetailsData {

	private String merchant_id;
	private String merchant_name;
	private String product_id;
	private String agg_name;
	private String agg_id;
	private String onboarding_date;
	private BigDecimal tot_vol_today;
	private BigDecimal tot_vol_week;
	private BigDecimal tot_vol_month;
	private BigDecimal tot_vol_year;
	private BigDecimal tot_vol_till_date;
	private BigInteger tot_cnt_today;
	private BigInteger tot_cnt_week;
	private BigInteger tot_cnt_month;
	private BigInteger tot_cnt_year;
	private BigInteger tot_cnt_till_date;
	private BigDecimal tot_tdr_today;
	private BigDecimal tot_tdr_week;
	private BigDecimal tot_tdr_month;
	private BigDecimal tot_tdr_year;
	private BigDecimal tot_tdr_till_date;
	private BigDecimal tot_tax_today;
	private BigDecimal tot_tax_week;
	private BigDecimal tot_tax_month;
	private BigDecimal tot_tax_year;
	private BigDecimal tot_tax_till_date;
	

	public AggMerchantDetailsData() {
		merchant_id = "";
		merchant_name = "";
		product_id = "";
		agg_name = "";
		agg_id = "";
		onboarding_date = "";
		tot_vol_today = CommonUtil.initAmount();
		tot_vol_week = CommonUtil.initAmount();
		tot_vol_month = CommonUtil.initAmount();
		tot_vol_year = CommonUtil.initAmount();
		tot_vol_till_date = CommonUtil.initAmount();
		tot_cnt_today = new BigInteger("0");
		tot_cnt_week = new BigInteger("0");
		tot_cnt_month = new BigInteger("0");
		tot_cnt_year = new BigInteger("0");
		tot_cnt_till_date = new BigInteger("0");
		tot_tdr_today = CommonUtil.initAmount();
		tot_tdr_week = CommonUtil.initAmount();
		tot_tdr_month = CommonUtil.initAmount();
		tot_tdr_year = CommonUtil.initAmount();
		tot_tdr_till_date = CommonUtil.initAmount();
		tot_tax_today = CommonUtil.initAmount();
		tot_tax_week = CommonUtil.initAmount();
		tot_tax_month = CommonUtil.initAmount();
		tot_tax_year = CommonUtil.initAmount();
		tot_tax_till_date = CommonUtil.initAmount();
		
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
	public String getProduct_id() {
		return product_id;
	}
	public void setProduct_id(String product_id) {
		this.product_id = product_id;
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
	public String getOnboarding_date() {
		return onboarding_date;
	}
	public void setOnboarding_date(String onboarding_date) {
		this.onboarding_date = onboarding_date;
	}
	public BigDecimal getTot_vol_today() {
		return tot_vol_today;
	}
	public void setTot_vol_today(BigDecimal tot_vol_today) {
		this.tot_vol_today = tot_vol_today;
	}
	public BigDecimal getTot_vol_week() {
		return tot_vol_week;
	}
	public void setTot_vol_week(BigDecimal tot_vol_week) {
		this.tot_vol_week = tot_vol_week;
	}
	public BigDecimal getTot_vol_month() {
		return tot_vol_month;
	}
	public void setTot_vol_month(BigDecimal tot_vol_month) {
		this.tot_vol_month = tot_vol_month;
	}
	public BigDecimal getTot_vol_year() {
		return tot_vol_year;
	}
	public void setTot_vol_year(BigDecimal tot_vol_year) {
		this.tot_vol_year = tot_vol_year;
	}
	public BigDecimal getTot_vol_till_date() {
		return tot_vol_till_date;
	}
	public void setTot_vol_till_date(BigDecimal tot_vol_till_date) {
		this.tot_vol_till_date = tot_vol_till_date;
	}
	public BigInteger getTot_cnt_today() {
		return tot_cnt_today;
	}
	public void setTot_cnt_today(BigInteger tot_cnt_today) {
		this.tot_cnt_today = tot_cnt_today;
	}
	public BigInteger getTot_cnt_week() {
		return tot_cnt_week;
	}
	public void setTot_cnt_week(BigInteger tot_cnt_week) {
		this.tot_cnt_week = tot_cnt_week;
	}
	public BigInteger getTot_cnt_month() {
		return tot_cnt_month;
	}
	public void setTot_cnt_month(BigInteger tot_cnt_month) {
		this.tot_cnt_month = tot_cnt_month;
	}
	public BigInteger getTot_cnt_year() {
		return tot_cnt_year;
	}
	public void setTot_cnt_year(BigInteger tot_cnt_year) {
		this.tot_cnt_year = tot_cnt_year;
	}
	public BigInteger getTot_cnt_till_date() {
		return tot_cnt_till_date;
	}
	public void setTot_cnt_till_date(BigInteger tot_cnt_till_date) {
		this.tot_cnt_till_date = tot_cnt_till_date;
	}
	public BigDecimal getTot_tdr_today() {
		return tot_tdr_today;
	}
	public void setTot_tdr_today(BigDecimal tot_tdr_today) {
		this.tot_tdr_today = tot_tdr_today;
	}
	public BigDecimal getTot_tdr_week() {
		return tot_tdr_week;
	}
	public void setTot_tdr_week(BigDecimal tot_tdr_week) {
		this.tot_tdr_week = tot_tdr_week;
	}
	public BigDecimal getTot_tdr_month() {
		return tot_tdr_month;
	}
	public void setTot_tdr_month(BigDecimal tot_tdr_month) {
		this.tot_tdr_month = tot_tdr_month;
	}
	public BigDecimal getTot_tdr_year() {
		return tot_tdr_year;
	}
	public void setTot_tdr_year(BigDecimal tot_tdr_year) {
		this.tot_tdr_year = tot_tdr_year;
	}
	public BigDecimal getTot_tdr_till_date() {
		return tot_tdr_till_date;
	}
	public void setTot_tdr_till_date(BigDecimal tot_tdr_till_date) {
		this.tot_tdr_till_date = tot_tdr_till_date;
	}
	public BigDecimal getTot_tax_today() {
		return tot_tax_today;
	}
	public void setTot_tax_today(BigDecimal tot_tax_today) {
		this.tot_tax_today = tot_tax_today;
	}
	public BigDecimal getTot_tax_week() {
		return tot_tax_week;
	}
	public void setTot_tax_week(BigDecimal tot_tax_week) {
		this.tot_tax_week = tot_tax_week;
	}
	public BigDecimal getTot_tax_month() {
		return tot_tax_month;
	}
	public void setTot_tax_month(BigDecimal tot_tax_month) {
		this.tot_tax_month = tot_tax_month;
	}
	public BigDecimal getTot_tax_year() {
		return tot_tax_year;
	}
	public void setTot_tax_year(BigDecimal tot_tax_year) {
		this.tot_tax_year = tot_tax_year;
	}
	public BigDecimal getTot_tax_till_date() {
		return tot_tax_till_date;
	}
	public void setTot_tax_till_date(BigDecimal tot_tax_till_date) {
		this.tot_tax_till_date = tot_tax_till_date;
	}
	
	
}
