package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class MerchantsListDTO extends InquiryRequestDTO{

	private ArrayList<MerchantsList> merchants;
	private String req_fmt_user_id;
	private String req_instn_id;
	private String from_date;
	private String end_date;
	private String merStatus;
	private Integer max_records;

	public MerchantsListDTO() {
		super();
		merchants 	  	=  new ArrayList<>();
		req_fmt_user_id= "";
		req_instn_id 	= "";
		from_date 	= "";
		end_date 	= "";
		merStatus      ="";
		max_records = -1;
	}
	
	public ArrayList<MerchantsList> getMerchants() {
		return merchants;
	}
	public void setMerchants(ArrayList<MerchantsList> merchants) {
		this.merchants = merchants;
	}
	
	public String getReq_fmt_user_id() {
		return req_fmt_user_id;
	}
	public void setReq_fmt_user_id(String req_user_id) {
		this.req_fmt_user_id = req_user_id;
	}
	public String getReq_instn_id() {
		return req_instn_id;
	}
	public void setReq_instn_id(String req_instn_id) {
		this.req_instn_id = req_instn_id;
	}
	public String getFrom_date() {
		return from_date;
	}
	public void setFrom_date(String from_date) {
		this.from_date = from_date;
	}
	public String getEnd_date() {
		return end_date;
	}
	public void setEnd_date(String end_date) {
		this.end_date = end_date;
	}
	
	public Integer getMax_records() {
		return max_records;
	}
	public void setMax_records(Integer max_records) {
		this.max_records = max_records;
	}

	public String getMerStatus() {
		return merStatus;
	}

	public void setMerStatus(String merStatus) {
		this.merStatus = merStatus;
	}
	
}
