package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class WTDListDTO extends InquiryRequestDTO{
	private ArrayList<WTDFetched> requests;
	private String from_date;
	private String end_date;
	private String merchant_id;
	private String entity_id;
	private String req_user_id;
	private String evt_id_list;
	
	public WTDListDTO(){
		requests = new ArrayList<WTDFetched>();
		from_date = "";
		end_date = "";
		merchant_id = "";
		entity_id = "";
		req_user_id = "";
		evt_id_list = "";
	}
	public ArrayList<WTDFetched> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<WTDFetched> requests) {
		this.requests = requests;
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
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getEntity_id() {
		return entity_id;
	}
	public void setEntity_id(String entity_id) {
		this.entity_id = entity_id;
	}
	public String getReq_user_id() {
		return req_user_id;
	}
	public void setReq_user_id(String req_user_id) {
		this.req_user_id = req_user_id;
	}
	public String getEvt_id_list() {
		return evt_id_list;
	}
	public void setEvt_id_list(String evt_id_list) {
		this.evt_id_list = evt_id_list;
	}
	

}
