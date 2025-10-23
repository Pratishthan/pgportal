package com.fonepaisa.portal.dto.inquiry;


public class BRLFetchData {
	private static final long serialVersionUID = -3177347156013065305L;
	private String session_id = "";
	private String batch_id = "";
	private String event_id = "";
	private String instn_id = "";
	private String device_id = "";
	private String user_id = "";
	private String note = "";
	private String validation_summary = "";
	private String edit_summary = "";
	private String process_summary = "";
	private Character status_flg;
	private Character verify_flg;
	private int mod_count;
	private String created_by = "";
	private String created_at = "";
	private String last_edited_by = "";
	private String last_edited_at = "";
	private String checked_by = "";
	private String checked_by_instn = "";
	private String business_entity = "";
	private String fmt_user_id = "";
	private String checked_by_fmt_user_id = "";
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
	public Character getVerify_flg() {
		return verify_flg;
	}
	public void setVerify_flg(Character verify_flg) {
		this.verify_flg = verify_flg;
	}
	public int getMod_count() {
		return mod_count;
	}
	public void setMod_count(int mod_count) {
		this.mod_count = mod_count;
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
	public static long getSerialversionuid() {
		return serialVersionUID;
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
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getChecked_by_fmt_user_id() {
		return checked_by_fmt_user_id;
	}
	public void setChecked_by_fmt_user_id(String checked_by_fmt_user_id) {
		this.checked_by_fmt_user_id = checked_by_fmt_user_id;
	}
	@Override
	public String toString() {
		return "BRLFetchData [session_id=" + session_id + ", batch_id=" + batch_id + ", event_id=" + event_id
				+ ", instn_id=" + instn_id + ", device_id=" + device_id + ", user_id=" + user_id + ", note=" + note
				+ ", validation_summary=" + validation_summary + ", edit_summary=" + edit_summary + ", process_summary="
				+ process_summary + ", status_flg=" + status_flg + ", verify_flg=" + verify_flg + ", mod_count="
				+ mod_count + ", created_by=" + created_by + ", created_at=" + created_at + ", last_edited_by="
				+ last_edited_by + ", last_edited_at=" + last_edited_at + ", checked_by=" + checked_by
				+ ", checked_by_instn=" + checked_by_instn + ", business_entity=" + business_entity + ", fmt_user_id="
				+ fmt_user_id + ", checked_by_fmt_user_id=" + checked_by_fmt_user_id + "]";
	}
	
	

}
