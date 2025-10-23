package com.fonepaisa.portal.dto;

import java.io.Serializable;

import org.json.JSONObject;

public class BatchSessionDTO implements Serializable {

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
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	
	public String getUpload_flg() {
		return upload_flg;
	}
	public void setUpload_flg(String upload_flg) {
		this.upload_flg = upload_flg;
	}
	public String getAction_flg() {
		return action_flg;
	}
	public void setAction_flg(String action_flg) {
		this.action_flg = action_flg;
	}
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	public String getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(String status_flg) {
		this.status_flg = status_flg;
	}
	public String getStart_date() {
		return start_date;
	}
	public void setStart_date(String start_date) {
		this.start_date = start_date;
	}
	public String getLast_update_date() {
		return last_update_date;
	}
	public void setLast_update_date(String last_update_date) {
		this.last_update_date = last_update_date;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	public String getMessage_log() {
		return message_log;
	}
	public void setMessage_log(String message_log) {
		this.message_log = message_log;
	}
	private static final long serialVersionUID = -7034722403941485586L;
	private String session_id;
	private String batch_id;
	private String event_id;
	private String id;
	private String instn_id;
	private String device_id;
	private String user_id;
	private String message_log;
	private String upload_flg;
	private String action_flg;
	private String note;
	private String status_flg;
	private String start_date;
	private String last_update_date;
	
}
