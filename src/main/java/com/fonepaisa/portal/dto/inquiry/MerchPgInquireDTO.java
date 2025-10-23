package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.db.core.PG_MPM;
import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class MerchPgInquireDTO  extends InquiryRequestDTO{
	private String pg_id;
	private String merchant_id;
	private ArrayList<MerchantPgDTO> merch_dmn_list;
	public MerchPgInquireDTO(){
		super();
		pg_id 			= "";
		merchant_id 	= "";
		merch_dmn_list 	= new ArrayList<MerchantPgDTO>();
	}
	public String getPg_id() {
		return pg_id;
	}
	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public ArrayList<MerchantPgDTO> getMerch_dmn_list() {
		return merch_dmn_list;
	}
	public void setMerch_dmn_list(ArrayList<MerchantPgDTO> merch_dmn_list) {
		this.merch_dmn_list = merch_dmn_list;
	}
	@Override
	public String toString() {
		return "MerchDmnInquireDTO [pg_id=" + pg_id + ", merchant_id="
				+ merchant_id + ", merch_dmn_list=" + merch_dmn_list
				+ ", getResp_code()=" + getResp_code() + ", getResp_msg()="
				+ getResp_msg() + ", getId()=" + getId() + ", getInstn_id()="
				+ getInstn_id() + ", getDevice_id()=" + getDevice_id()
				+ ", getToken()=" + getToken() + ", getSign()=" + getSign()
				+ ", getFmt_user_id()=" + getFmt_user_id() + ", getUser_id()="
				+ getUser_id() + ", getTime()=" + getTime()
				+ ", getHash_input()=" + getHash_input() + ", getReq_type()="
				+ getReq_type() + ", getClass()=" + getClass()
				+ ", hashCode()=" + hashCode() + ", toString()="
				+ super.toString() + "]";
	}
	
}
