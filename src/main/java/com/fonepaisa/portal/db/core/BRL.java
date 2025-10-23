package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Blob;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "BATCH_REQUEST_LOG_TABLE")
public class BRL implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = -3177347156013065305L;
	@Id
	@Column(name = "SESSION_ID")
	private String session_id;
	@Column(name = "BATCH_ID")
	private String batch_id;
	@Column(name = "EVENT_ID")
	private String event_id;
	@Column(name = "ID")
	private String id;
	@Column(name = "INSTN_ID")
	private String instn_id;
	@Column(name = "DEVICE_ID")
	private String device_id;
	@Column(name = "USER_ID")
	private String user_id;
	@Column(name = "MESSAGE_LOG")
	private Blob message_log;
	@Column(name = "UPLOAD_FLG")
	private Character upload_flg;
	@Column(name = "ACTION_FLG")
	private Character action_flg;
	@Column(name = "NOTE")
	private String note;
	@Column(name = "VALIDATION_SUMMARY")
	private String validation_summary;
	@Column(name = "EDIT_SUMMARY")
	private String edit_summary;
	@Column(name = "PROCESS_SUMMARY")
	private String process_summary;
	@Column(name = "STATUS_FLG")
	private Character status_flg;
	@Column(name = "MOD_COUNT")
	private Integer mod_count;
	@Column(name = "CREATED_BY")
	private String created_by;
	@Column(name = "CREATED_AT")
	private Date created_at; //Could have used CreatedAtTimeStamp, but need this information on as is basis
	@Column(name = "LAST_EDITED_BY")
	private String last_edited_by;
	@Column(name = "LAST_EDITED_AT")
	private Date last_edited_at; //Could have used LastEditedTimeStamp, but need this information on as is basis
	@Column(name = "VERIFY_FLG")
	private Character verify_flg;
	@Column(name = "CHECKED_BY")
	private String checked_by;
	@Column(name = "CHECKED_BY_INSTN")
	private String checked_by_instn;
	@Column(name = "BUSINESS_ENTITY")
	private String business_entity;
	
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
	public Blob getMessage_log() {
		return message_log;
	}
	public void setMessage_log(Blob message_log) {
		this.message_log = message_log;
	}
	public Character getUpload_flg() {
		return upload_flg;
	}
	public void setUpload_flg(Character upload_flg) {
		this.upload_flg = upload_flg;
	}
	public Character getAction_flg() {
		return action_flg;
	}
	public void setAction_flg(Character action_flg) {
		this.action_flg = action_flg;
	}
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	public String getValidation_summary() {
		return validation_summary;
	}
	public void setValidation_summary(String validation_summary) {
		this.validation_summary = validation_summary;
	}
	public String getEdit_summary() {
		return edit_summary;
	}
	public void setEdit_summary(String edit_summary) {
		this.edit_summary = edit_summary;
	}
	public String getProcess_summary() {
		return process_summary;
	}
	public void setProcess_summary(String process_summary) {
		this.process_summary = process_summary;
	}
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	public Character getVerify_flg() {
		return verify_flg;
	}
	public void setVerify_flg(Character verify_flg) {
		this.verify_flg = verify_flg;
	}
	public String getChecked_by() {
		return checked_by;
	}
	public void setChecked_by(String checked_by) {
		this.checked_by = checked_by;
	}
	public String getChecked_by_instn() {
		return checked_by_instn;
	}
	public void setChecked_by_instn(String checked_by_instn) {
		this.checked_by_instn = checked_by_instn;
	}
	public String getBusiness_entity() {
		return business_entity;
	}
	public void setBusiness_entity(String business_entity) {
		this.business_entity = business_entity;
	}
	
	
	
	

}
