package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.db.core.PMETNew;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.process.PMETFetchData;

public class HoldReleaseTransactionDTO extends InquiryRequestDTO{
	private ArrayList<PMETFetchData> requests;
	private String merch_id;
	private Character status_flg;
	private String payment_reference;
	private Double amount;
	private String tran_start_date;
	private String tran_end_date;
	
	public ArrayList<PMETFetchData> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<PMETFetchData> resultList) {
		this.requests = resultList;
	}
	public String getMerch_id() {
		return merch_id;
	}
	public void setMerch_id(String merch_id) {
		this.merch_id = merch_id;
	}
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public Double getAmount() {
		return amount;
	}
	public void setAmount(Double amount) {
		this.amount = amount;
	}
	public String getTran_start_date() {
		return tran_start_date;
	}
	public void setTran_start_date(String tran_start_date) {
		this.tran_start_date = tran_start_date;
	}
	public String getTran_end_date() {
		return tran_end_date;
	}
	public void setTran_end_date(String tran_end_date) {
		this.tran_end_date = tran_end_date;
	}
	
	
	

}
