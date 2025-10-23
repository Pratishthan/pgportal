package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = " ERROR_MAP_TABLE")

public class EMT implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8246077241378042923L;
	//private String EPG_ID;
	private String epg_id;                                   
	private String epg_err_msg ;                             
	private char status_flg   ;                            
	private String error_code ;                              
	private int mod_count    ;                            
	private String created_by  ;                             
	private Date created_at ;                              
	private String last_edited_by;                           
	private Date last_edited_at ;
	
	@Id
	@Column(name="epg_id")
	public String getEpg_id() {
		return epg_id;
	}
	public void setEpg_id(String epg_id) {
		this.epg_id = epg_id;
	}
	@Id
	@Column(name="epg_err_msg")
	public String getEpg_err_msg() {
		return epg_err_msg;
	}
	public void setEpg_err_msg(String epg_err_msg) {
		this.epg_err_msg = epg_err_msg;
	}
	@Id
	@Column(name="status_flg")
	public char getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(char status_flg) {
		this.status_flg = status_flg;
	}
	
	@Column(name="error_code")
	public String getError_code() {
		return error_code;
	}
	public void setError_code(String error_code) {
		this.error_code = error_code;
	}
	@Column(name="mod_count")
	@Version
	public int getMod_count() {
		return mod_count;
	}
	public void setMod_count(int mod_count) {
		this.mod_count = mod_count;
	}
	
	@Column(name="created_by")
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	
	@Column(name="created_at")
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	
	@Column(name="last_edited_by")
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	
	@Column(name="last_edited_at")
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	
	
	
}
