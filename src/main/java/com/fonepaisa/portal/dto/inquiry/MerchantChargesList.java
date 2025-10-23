package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class MerchantChargesList  extends BatchProcessRecordDTO{

//	private String merch_id;
	private String code;
	private String merchant_name;
	private String fund_source_name;
	private String calc_src;
	private String version;
	private String srl_num;
	private String start_date;
	private String end_date;
	private Double range_start_value;
	private Double range_end_value;
	private String calculation_type;
	private Double percentage_value;
	private Double fix_value;
	private String product;
	private String event;
	private String impacted_merchants;
//	private String type_of_charge;
	
	public MerchantChargesList() {
		percentage_value = null;
		fix_value =null;
		range_start_value= null;
		range_end_value= null;
	}
	
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public String getMerchant_name() {
		return merchant_name;
	}
	public void setMerchant_name(String merchant_name) {
		this.merchant_name = merchant_name;
	}
	public String getFund_source_name() {
		return fund_source_name;
	}
	public void setFund_source_name(String fund_source_name) {
		this.fund_source_name = fund_source_name;
	}
	public String getCalc_src() {
		return calc_src;
	}
	public void setCalc_src(String calc_src) {
		this.calc_src = calc_src;
	}
	public String getVersion() {
		return version;
	}
	public void setVersion(String version) {
		this.version = version;
	}
	public String getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	public String getStart_date() {
		return start_date;
	}
	public void setStart_date(String start_date) {
		this.start_date = start_date;
	}
	public String getEnd_date() {
		return end_date;
	}
	public void setEnd_date(String end_date) {
		this.end_date = end_date;
	}
	
	public Double getRange_start_value() {
		return range_start_value;
	}


	public void setRange_start_value(Double range_start_value) {
		this.range_start_value = range_start_value;
	}


	public Double getRange_end_value() {
		return range_end_value;
	}


	public void setRange_end_value(Double range_end_value) {
		this.range_end_value = range_end_value;
	}


	public String getCalculation_type() {
		return calculation_type;
	}
	public void setCalculation_type(String calculation_type) {
		this.calculation_type = calculation_type;
	}
	public Double getPercentage_value() {
		return percentage_value;
	}
	public void setPercentage_value(Double percentage_value) {
		this.percentage_value = percentage_value;
	}
	public Double getFix_value() {
		return fix_value;
	}
	public void setFix_value(Double fix_value) {
		this.fix_value = fix_value;
	}
	public String getProduct() {
		return product;
	}
	public void setProduct(String product) {
		this.product = product;
	}
	public String getEvent() {
		return event;
	}
	public void setEvent(String event) {
		this.event = event;
	}

	public String getImpacted_merchants() {
		return impacted_merchants;
	}

	public void setImpacted_merchants(String impacted_merchants) {
		this.impacted_merchants = impacted_merchants;
	}
	
	
}
