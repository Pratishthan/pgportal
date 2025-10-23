package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Blob;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "AUDIT_TABLE")
public class ADT implements Serializable{

	private static final long serialVersionUID = 7845280712469958398L;
	@Id
	@Column(name = "SESSION_ID")
    private String session_id;
	@Column(name = "VFY_SESSION_ID")
    private String vfy_session_id;
	@Column(name = "EVENT_ID")
    private String event_id;
	@Column(name = "ENTITY_KEY")
    private String entity_key;
	@Column(name = "ACTION_FLG")
	private Character action_flg;
	@Column(name = "STATUS_FLG")
	private Character status_flg;
	@Column(name = "VERIFY_FLG")
	private Character verify_flg;
	@Column(name = "IO_MSG")
    private Blob io_msg;
	@Column(name = "ID")
	private String id;
	@Column(name = "INSTN_ID")
	private String instn_id;
	@Column(name = "DEVICE_ID")
	private String device_id;
	@Column(name = "USER_ID")
	private String user_id;
	@Column(name = "INITIATED_DATE")
	private Date initiated_date;	
	@Column(name = "CHECKED_BY_ID")
	private String checked_by_id;
	@Column(name = "CHECKED_BY_INSTN")
	private String checked_by_instn;
	@Column(name = "CHECKED_BY")
	private String checked_by;
	@Column(name = "CHECKED_DATE")
	private Date checked_date;	
	@Column(name = "CHECKED_NOTE")
    private String checked_note;
	@Column(name = "CREATED_BY")
	private String created_by;
	@Column(name = "CREATED_AT")
	private Date created_at;
	@Column(name = "LAST_EDITED_BY")
	private String last_edited_by;
	@Column(name = "LAST_EDITED_AT")
	private Date last_edited_at;
	@Column(name = "MOD_COUNT")
	private Integer mod_count;
	@Column(name = "BUSINESS_ENTITY")
	private String business_entity;
	public String getSession_id() {
		return session_id;
	}
	public void setSession_id(String session_id) {
		this.session_id = session_id;
	}
	public String getVfy_session_id() {
		return vfy_session_id;
	}
	public void setVfy_session_id(String vfy_session_id) {
		this.vfy_session_id = vfy_session_id;
	}
	
	public String getEntity_key() {
		return entity_key;
	}
	public void setEntity_key(String entity_key) {
		this.entity_key = entity_key;
	}
	public Character getAction_flg() {
		return action_flg;
	}
	public void setAction_flg(Character action_flg) {
		this.action_flg = action_flg;
	}
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}
	public Blob getIo_msg() {
		return io_msg;
	}
	public void setIo_msg(Blob io_msg) {
		this.io_msg = io_msg;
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
	public Date getInitiated_date() {
		return initiated_date;
	}
	public void setInitiated_date(Date initiated_date) {
		this.initiated_date = initiated_date;
	}
	public String getChecked_by_id() {
		return checked_by_id;
	}
	public void setChecked_by_id(String checked_by_id) {
		this.checked_by_id = checked_by_id;
	}
	public String getChecked_by_instn() {
		return checked_by_instn;
	}
	public void setChecked_by_instn(String checked_by_instn) {
		this.checked_by_instn = checked_by_instn;
	}
	public String getChecked_by() {
		return checked_by;
	}
	public void setChecked_by(String checked_by) {
		this.checked_by = checked_by;
	}
	public Date getChecked_date() {
		return checked_date;
	}
	public void setChecked_date(Date checked_date) {
		this.checked_date = checked_date;
	}
	public String getChecked_note() {
		return checked_note;
	}
	public void setChecked_note(String checked_note) {
		this.checked_note = checked_note;
	}
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	public String getBusiness_entity() {
		return business_entity;
	}
	public void setBusiness_entity(String business_entity) {
		this.business_entity = business_entity;
	}
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	public Character getVerify_flg() {
		return verify_flg;
	}
	public void setVerify_flg(Character verify_flg) {
		this.verify_flg = verify_flg;
	}
	
   	
}
