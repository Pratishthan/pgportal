package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Clob;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

@Entity
@Table(name = "PROGRAM_META_DATA_TABLE")
public class PDT implements Serializable {
	private static final long serialVersionUID = -235280215912031623L;

	@Id
	@Column(name = "PROG_ID")
	private String prog_id;
	
	@Id
	@Column(name = "EVENT_ID")
	private String event_id;
	
	@Id
	@Column(name = "ENTITY_ID")
	private String entity_id;
	
	@Lob
	@Column(name = "META_DATA")
	private String meta_data;
	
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

	public String getProg_id() {
		return prog_id;
	}

	public void setProg_id(String prog_id) {
		this.prog_id = prog_id;
	}

	public String getEvent_id() {
		return event_id;
	}

	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}

	public String getEntity_id() {
		return entity_id;
	}

	public void setEntity_id(String entity_id) {
		this.entity_id = entity_id;
	}

	public String getMeta_data() {
		return meta_data;
	}

	public void setMeta_data(String meta_data) {
		this.meta_data = meta_data;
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
}
