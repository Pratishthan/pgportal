package com.fonepaisa.fpportal.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "branchIO_credits")
public class BranchIO_credits_table {
	private String evt_id;
	private String transaction_date;
	private String referring_user_id;
	private String event_type;
	private String referred_user_cre;
	private String custom_user_cre;
	private String referred_user_id;
	private String custom_user_id;
	private String referring_user_cre;
	private String event_metadata;
	
	@Id
	@Column(name = "EVT_ID")	
	public String getEvt_id() {
		return evt_id;
	}
	public void setEvt_id(String evt_id) {
		this.evt_id = evt_id;
	}
	
	@Column(name = "TRANSACTION_DATE")
	public String getTransaction_date() {
		return transaction_date;
	}
	public void setTransaction_date(String transaction_date) {
		this.transaction_date = transaction_date;
	}
	
	@Column(name = "REFERRING_USER_ID")
	public String getReferring_user_id() {
		return referring_user_id;
	}
	public void setReferring_user_id(String referring_user_id) {
		this.referring_user_id = referring_user_id;
	}
	
	@Column(name = "EVENT_TYPE")
	public String getEvent_type() {
		return event_type;
	}
	public void setEvent_type(String event_type) {
		this.event_type = event_type;
	}
	
	@Column(name = "REFERRED_USER_CRE")
	public String getReferred_user_cre() {
		return referred_user_cre;
	}
	public void setReferred_user_cre(String referred_user_cre) {
		this.referred_user_cre = referred_user_cre;
	}
	
	@Column(name = "CUSTOM_USER_CRE")
	public String getCustom_user_cre() {
		return custom_user_cre;
	}
	public void setCustom_user_cre(String custom_user_cre) {
		this.custom_user_cre = custom_user_cre;
	}
	
	@Column(name = "REFERRED_USER_ID")
	public String getReferred_user_id() {
		return referred_user_id;
	}
	public void setReferred_user_id(String referred_user_id) {
		this.referred_user_id = referred_user_id;
	}
	
	@Column(name = "CUSTOM_USER_ID")
	public String getCustom_user_id() {
		return custom_user_id;
	}
	public void setCustom_user_id(String custom_user_id) {
		this.custom_user_id = custom_user_id;
	}
	
	@Column(name = "REFERRING_USER_CRE")
	public String getReferring_user_cre() {
		return referring_user_cre;
	}
	public void setReferring_user_cre(String referring_user_cre) {
		this.referring_user_cre = referring_user_cre;
	}
	
	@Column(name = "EVENT_METADATA")
	public String getEvent_metadata() {
		return event_metadata;
	}
	public void setEvent_metadata(String event_metadata) {
		this.event_metadata = event_metadata;
	}
}
