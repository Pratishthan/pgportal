package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class MerchantsChargesListDTO  extends InquiryRequestDTO{

	private ArrayList<MerchantChargesList> merchantCharges;
	private String all_merchant_flg;
	private String req_fmt_user_id;
	private String req_instn_id;
	private String merchants;
	private Integer max_records;
	
	public MerchantsChargesListDTO() {
		super();
		all_merchant_flg= "";
		merchantCharges = new ArrayList<>();
		req_fmt_user_id= "";
		req_instn_id 	= "";
		merchants   = "";
		max_records = -1;
	}
	
	public String getAll_merchant_flg() {
		return all_merchant_flg;
	}

	public void setAll_merchant_flg(String all_merchant_flg) {
		this.all_merchant_flg = all_merchant_flg;
	}

	public String getMerchants() {
		return merchants;
	}
	public void setMerchants(String merchants) {
		this.merchants = merchants;
	}

	public ArrayList<MerchantChargesList> getMerchantCharges() {
		return merchantCharges;
	}

	public void setMerchantCharges(ArrayList<MerchantChargesList> merchantCharges) {
		this.merchantCharges = merchantCharges;
	}

	public String getReq_fmt_user_id() {
		return req_fmt_user_id;
	}

	public void setReq_fmt_user_id(String req_fmt_user_id) {
		this.req_fmt_user_id = req_fmt_user_id;
	}

	public String getReq_instn_id() {
		return req_instn_id;
	}

	public void setReq_instn_id(String req_instn_id) {
		this.req_instn_id = req_instn_id;
	}

	public Integer getMax_records() {
		return max_records;
	}

	public void setMax_records(Integer max_records) {
		this.max_records = max_records;
	}

	
}
