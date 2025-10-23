package com.fonepaisa.portal.db.core;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.MappedSuperclass;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Version;

@MappedSuperclass
public class TimestampFields {
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	
	public  TimestampFields() {
		mod_count = 0;
		created_by = "";
		last_edited_by = "";
		
	}
	@Version
	@Column(name = "mod_count")
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	@Column(name = "created_by")
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "created_at")
	@Temporal(TemporalType.TIMESTAMP)
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name = "last_edited_by")
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Column(name = "last_edited_at")
	@Temporal(TemporalType.TIMESTAMP)
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	
	/*@PrePersist
	protected void onCreate() {
		 created_at = last_edited_at = new Date(System.currentTimeMillis());
	}

	@PreUpdate
	protected void onUpdate() {
		last_edited_at = new Date(System.currentTimeMillis());
	}*/
}
