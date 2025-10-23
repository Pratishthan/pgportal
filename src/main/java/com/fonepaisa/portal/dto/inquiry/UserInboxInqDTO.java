package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class UserInboxInqDTO extends InquiryRequestDTO{
	private ArrayList<UserInboxData> requests;
	private Character user_type;
	private String group_id;
	private String from_date;
	private String to_date;
	private Character ibx_req_type;
	private String merchant_id;
	private String fetch_user_id;
	
	public UserInboxInqDTO() {
		requests = new ArrayList<UserInboxData> ();
		group_id = "";
		from_date = "";
		to_date = "";
		ibx_req_type = null;
		merchant_id = "";
		fetch_user_id = "";
	}

	public ArrayList<UserInboxData> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<UserInboxData> requests) {
		this.requests = requests;
	}

	public Character getUser_type() {
		return user_type;
	}

	public void setUser_type(Character user_type) {
		this.user_type = user_type;
	}

	public String getGroup_id() {
		return group_id;
	}

	public void setGroup_id(String group_id) {
		this.group_id = group_id;
	}

	public String getFrom_date() {
		return from_date;
	}

	public void setFrom_date(String from_date) {
		this.from_date = from_date;
	}

	public String getTo_date() {
		return to_date;
	}

	public void setTo_date(String to_date) {
		this.to_date = to_date;
	}

	public Character getIbx_req_type() {
		return ibx_req_type;
	}

	public void setIbx_req_type(Character ibx_req_type) {
		this.ibx_req_type = ibx_req_type;
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public String getFetch_user_id() {
		return fetch_user_id;
	}

	public void setFetch_user_id(String fetch_user_id) {
		this.fetch_user_id = fetch_user_id;
	}

	
}
