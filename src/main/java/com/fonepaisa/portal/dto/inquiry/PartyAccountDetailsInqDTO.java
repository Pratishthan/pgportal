package com.fonepaisa.portal.dto.inquiry;

import java.math.BigDecimal;
import java.util.ArrayList;

import com.fonepaisa.portal.aatma.vo.TranInfoVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class PartyAccountDetailsInqDTO extends InquiryRequestDTO{
	
	private String party_instn_id;
	private String party_id;
	private String party_code;
	private String only_wallet_balance;
	private BigDecimal avail_bal;
	private String dr_cr_ind;
	private ArrayList<TranInfoVO> requests;
	private String merchant_id;
	private String from_date;
	private String end_date;
	public PartyAccountDetailsInqDTO() {
		party_instn_id = "";
		party_id = "";
		party_code = "";
		only_wallet_balance = "";
		avail_bal = CommonUtil.initAmount();
		requests = new ArrayList<TranInfoVO>();
		merchant_id= "";
		from_date = "";
		end_date   = "";
	}
	public String getParty_instn_id() {
		return party_instn_id;
	}
	public void setParty_instn_id(String party_instn_id) {
		this.party_instn_id = party_instn_id;
	}
	public String getParty_id() {
		return party_id;
	}
	public void setParty_id(String party_id) {
		this.party_id = party_id;
	}
	public String getParty_code() {
		return party_code;
	}
	public void setParty_code(String party_code) {
		this.party_code = party_code;
	}
	public String getOnly_wallet_balance() {
		return only_wallet_balance;
	}
	public void setOnly_wallet_balance(String only_wallet_balance) {
		this.only_wallet_balance = only_wallet_balance;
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
	public ArrayList<TranInfoVO> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<TranInfoVO> requests) {
		this.requests = requests;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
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
	
	
	

}
