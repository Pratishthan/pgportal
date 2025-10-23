package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Blob;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "EVENT_PROCESSING_META_TABLE")
public class EPM implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -5069657586035986038L;
	@Id
	@Column(name = "EVENT_ID")
	private String event_id;
	@Id
	@Column(name = "INSTN_ID")
	private String instn_id;
	@Column(name = "VERIFY_REQD")
	private Character verify_reqd;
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
	
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public Character getVerify_reqd() {
		return verify_reqd;
	}
	public void setVerify_reqd(Character verify_reqd) {
		this.verify_reqd = verify_reqd;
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
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
		
	
	
}
