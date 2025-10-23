package com.fonepaisa.portal.dto.inquiry;

import java.math.BigDecimal;
import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class AccountTranInqDTO extends InquiryRequestDTO{
	private String start_date;
	private String end_date;
	private ArrayList<?> tran_list;   // regular cases it will be TranDetailDTO else it will be TranInfoVO
	private String req_instn_id;
	private String tran_date;
	private String tran_id;
	private BigDecimal avail_bal;
	private String dr_cr_ind;
	private String merchant_id;
	
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public BigDecimal getAvail_bal() {
		return avail_bal;
	}
	public void setAvail_bal(BigDecimal avail_bal) {
		this.avail_bal = avail_bal;
	}
	public String getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(String dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	
	public String getTran_date() {
		return tran_date;
	}
	public void setTran_date(String tran_date) {
		this.tran_date = tran_date;
	}
	public String getTran_id() {
		return tran_id;
	}
	public void setTran_id(String tran_id) {
		this.tran_id = tran_id;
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
	public ArrayList<?> getTran_list() {
		return tran_list;
	}
	public void setTran_list(ArrayList<?> tran_list) {
		this.tran_list = tran_list;
	}
	public String getReq_instn_id() {
		return req_instn_id;
	}
	public void setReq_instn_id(String req_instn_id) {
		this.req_instn_id = req_instn_id;
	}
	
}
