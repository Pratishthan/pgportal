package com.fonepaisa.portal.dto.inquiry;

import java.io.Serializable;
import javax.persistence.Entity;
import javax.persistence.Table;

import org.json.simple.JSONObject;

@Entity
@Table(name = "VERIFICATION_TABLE")
public class VFTFetchedData implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 3335848206408440677L;
	/**
	 * 
	 */
    private String session_id;
    private String event_id;
    private String entity_key;
	private Character action_flg;
	private Character verify_flg;
    private JSONObject data = new JSONObject();
	private String id;
	private String instn_id;
	private String device_id;
	private String user_id;
	private String fmt_user_id;
	private String initiated_date;	
	private String checked_by_id;
	private String checked_by_instn;
	private String checked_by;
	private String checked_by_fmt_user_id;
	private String checked_date;	
    private String checked_note;
	private String created_by;
	private String created_at;
	private String last_edited_by;
	private String last_edited_at;
	private Integer mod_count;
	private String business_entity;
	
	public String getSession_id() {
		return session_id;
	}
	public void setSession_id(String session_id) {
		this.session_id = session_id;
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
	public JSONObject getData() {
		return data;
	}
	public void setData(JSONObject data) {
		this.data = data;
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
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getInitiated_date() {
		return initiated_date;
	}
	public void setInitiated_date(String initiated_date) {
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
	public String getChecked_by_fmt_user_id() {
		return checked_by_fmt_user_id;
	}
	public void setChecked_by_fmt_user_id(String checked_by_fmt_user_id) {
		this.checked_by_fmt_user_id = checked_by_fmt_user_id;
	}
	public String getChecked_date() {
		return checked_date;
	}
	public void setChecked_date(String checked_date) {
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
	public String getCreated_at() {
		return created_at;
	}
	public void setCreated_at(String created_at) {
		this.created_at = created_at;
	}
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	public String getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(String last_edited_at) {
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
