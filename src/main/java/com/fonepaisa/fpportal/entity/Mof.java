package com.fonepaisa.fpportal.entity;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "MERCHANT_ONBOARDING_FORM")
public class  Mof implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -3019355666570772424L;
	private String form_id;
	private String instn_id;
	private String user_id;
	private Date last_edited_at;
	private byte[] form_data;
	private String created_for;
	private String created_for_name;
	private String verified_by;
	private String verified_flag;
	private Date verified_at;
	private Integer mod_count;
	private String form_type;
	private String action;
	
	@Column(name = "FORM_ID")
	public String getForm_id() {
		return form_id;
	}
	public void setForm_id(String form_id) {
		this.form_id = form_id;
	}
	@Column(name = "instn_id")
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Column(name = "user_id")
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	@Column(name = "last_edited_at")
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Column(name = "form_data")
	public byte[] getForm_data() {
		return form_data;
	}
	public void setForm_data(byte[] form_data) {
		this.form_data = form_data;
	}
	@Id
	@Column(name = "created_for")
	public String getCreated_for() {
		return created_for;
	}
	public void setCreated_for(String created_for) {
		this.created_for = created_for;
	}
	@Column(name = "created_for_name")
	public String getCreated_for_name() {
		return created_for_name;
	}
	public void setCreated_for_name(String created_for_name) {
		this.created_for_name = created_for_name;
	}
	@Column(name = "verified_by")
	public String getVerified_by() {
		return verified_by;
	}
	public void setVerified_by(String verified_by) {
		this.verified_by = verified_by;
	}
	@Column(name = "verified_flag")
	public String getVerified_flag() {
		return verified_flag;
	}
	public void setVerified_flag(String verified_flag) {
		this.verified_flag = verified_flag;
	}
	@Column(name = "verified_at")
	public Date getVerified_at() {
		return verified_at;
	}
	public void setVerified_at(Date verified_at) {
		this.verified_at = verified_at;
	}
	@Column(name = "mod_count")
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	@Id
	@Column(name = "form_type")
	public String getForm_type() {
		return form_type;
	}
	public void setForm_type(String form_type) {
		this.form_type = form_type;
	}
	@Column(name = "action")
	public String getAction() {
		return action;
	}
	public void setAction(String action) {
		this.action = action;
	}
}