package com.fonepaisa.fpportal.entity1;

import java.io.Serializable;
import java.sql.Blob;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "PORTAL_MQP")
public class Portal_MQP implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1377085781354287158L;
	private String merch_form_id;
	private String display_name;
	private String merchId;
	private String orig_entity;
	private String description;
	private Blob form_elements;
	private String callback_success;
	private String callback_failure;
	private String referer;
    private  String created_by; 
    private  Date created_at;
    private  String Last_edited_by; 
    private  Date Last_edited_at;
	
	@Id
	@Column(name="MERCH_FORM_ID")
	public String getMerch_form_id() {
		return merch_form_id;
	}
	public void setMerch_form_id(String merch_form_id) {
		this.merch_form_id = merch_form_id;
	}
	@Column(name="MERCHANT_DISPLAY")
	public String getDisplay_name() {
		return display_name;
	}
	public void setDisplay_name(String display_name) {
		this.display_name = display_name;
	}
	@Column(name="MERCHANT_ID")
	public String getMerchId() {
		return merchId;
	}
	public void setMerchId(String merchId) {
		this.merchId = merchId;
	}
	@Column(name="ORIGINATOR_ENTITY")
	public String getOrig_entity() {
		return orig_entity;
	}
	public void setOrig_entity(String orig_entity) {
		this.orig_entity = orig_entity;
	}
	@Column(name="DESCRIPTION")
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	@Column(name="FORM_ELEMENTS")
	public Blob getForm_elements() {
		return form_elements;
	}
	public void setForm_elements(Blob form_elements) {
		this.form_elements = form_elements;
	}
	@Column(name="CALLBACK_SUCCESS")
	public String getCallback_success() {
		return callback_success;
	}
	public void setCallback_success(String callback_success) {
		this.callback_success = callback_success;
	}
	@Column(name="CALLBACK_FAILURE")
	public String getCallback_failure() {
		return callback_failure;
	}
	public void setCallback_failure(String callback_failure) {
		this.callback_failure = callback_failure;
	}
	@Column(name="REFERER")
	public String getReferer() {
		return referer;
	}
	public void setReferer(String referer) {
		this.referer = referer;
	}
	@Column(name = "created_by")
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "created_at") 
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date sqlTimestamp) {
		this.created_at = sqlTimestamp;
	}	
	
	@Column(name = "last_edited_by") 
	public String getLast_edited_by() {
		return Last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		Last_edited_by = last_edited_by;
	}
	@Column(name = "last_edited_at") 
	public Date getLast_edited_at() {
		return Last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		Last_edited_at = last_edited_at;
	}
	@Override
	public String toString() {
		return "Portal_MQP [merch_form_id=" + merch_form_id + ", display_name="
				+ display_name + ", merchId=" + merchId + ", orig_entity="
				+ orig_entity + ", description=" + description
				+ ", form_elements=" + form_elements + ", callback_success="
				+ callback_success + ", callback_failure=" + callback_failure
				+ ", referer=" + referer + ", created_by=" + created_by
				+ ", created_at=" + created_at + ", Last_edited_by="
				+ Last_edited_by + ", Last_edited_at=" + Last_edited_at + "]";
	}
}
