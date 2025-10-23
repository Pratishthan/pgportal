package com.fonepaisa.portal.db.core;

import javax.persistence.Entity;
import javax.persistence.Table;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Version;

@Entity
@Table(name = "VIRTUAL_ADDRESS_MAP")
public class VirtualAddressMapTable implements Serializable {
	private static final long serialVersionUID = -3234371239871322258L;

	@Id
	@Column(name = "instn_id")
	private String instn_id;
	
	@Id
	@Column(name = "virtual_address")
	private String virtual_address;
	
	@Column(name = "user_id")
	private String user_id;
	
	@Column(name = "type")
	private String type;
	
	@Version
	@Column(name = "mod_count")
	private Integer mod_count;

	@Column(name = "created_by")
	private String created_by;

	@Column(name = "created_at")
	private Date created_at;

	@Column(name = "last_edited_by")
	private String last_edited_by;

	@Column(name = "last_edited_at")
	private Date last_edited_at;
	
	public VirtualAddressMapTable() {
		instn_id = "";
		virtual_address = "";
		user_id = "";
		type = "";		
		mod_count = 0;
		created_by = "";
		last_edited_by = "";
		created_at = new Date(System.currentTimeMillis());
		last_edited_at = new Date(System.currentTimeMillis());
	}

	public String getInstn_id() {
		return instn_id;
	}

	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}

	public String getVirtual_address() {
		return virtual_address;
	}

	public void setVirtual_address(String virtual_address) {
		this.virtual_address = virtual_address;
	}

	public String getUser_id() {
		return user_id;
	}

	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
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
}
