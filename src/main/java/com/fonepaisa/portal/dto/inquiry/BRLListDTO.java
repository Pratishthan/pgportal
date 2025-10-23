package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class BRLListDTO extends InquiryRequestDTO{
	private ArrayList<BRLFetchData> requests;
	private Character status_flag;
	private Character verify_flag;
	private String event_id;
	private Character cur_user;
	private String from_date;
	private String end_date;
	private String merchant_id;
	private String session_id;
	private String batch_id;
	private String checked_by_instn_id;
	private String checked_by;
	private Character final_status;
	private Character action_flag;
	private Character upload_flag;
	public BRLListDTO() {
		requests = new ArrayList<BRLFetchData>();
		event_id = "";
		from_date = "";
		end_date = "";
		merchant_id = "";
		session_id = "";
		batch_id = "";
		checked_by_instn_id = "";
		checked_by = "";
		action_flag = null;
		upload_flag = Constants.Y;	
	}
	public ArrayList<BRLFetchData> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<BRLFetchData> requests) {
		this.requests = requests;
	}
	public Character getStatus_flag() {
		return status_flag;
	}
	public void setStatus_flag(Character status_flag) {
		this.status_flag = status_flag;
	}
	public Character getVerify_flag() {
		return verify_flag;
	}
	public void setVerify_flag(Character verify_flag) {
		this.verify_flag = verify_flag;
	}
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	public Character getCur_user() {
		return cur_user;
	}
	public void setCur_user(Character cur_user) {
		this.cur_user = cur_user;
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
	public String getSession_id() {
		return session_id;
	}
	public void setSession_id(String session_id) {
		this.session_id = session_id;
	}
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	public String getChecked_by_instn_id() {
		return checked_by_instn_id;
	}
	public void setChecked_by_instn_id(String checked_by_instn_id) {
		this.checked_by_instn_id = checked_by_instn_id;
	}
	public String getChecked_by() {
		return checked_by;
	}
	public void setChecked_by(String checked_by) {
		this.checked_by = checked_by;
	}
	public Character getFinal_status() {
		return final_status;
	}
	public void setFinal_status(Character final_status) {
		this.final_status = final_status;
	}
	public Character getAction_flag() {
		return action_flag;
	}
	public void setAction_flag(Character action_flag) {
		this.action_flag = action_flag;
	}
	public Character getUpload_flag() {
		return upload_flag;
	}
	public void setUpload_flag(Character upload_flag) {
		this.upload_flag = upload_flag;
	}
	
	
}
