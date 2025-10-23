package com.fonepaisa.fpportal.entity;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

@Entity
@Table(name="SCHOOL_PARAMETER_TABLE")
public class SchoolParamTable implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String SCHOOL_ID;
	private String COLUMN_ID;
	private String COLUMN_VALUES;
	private  String created_by; 
	private  Date created_at;
	private  String Last_edited_by; 
	private  Date Last_edited_at;
	
	@Id
	@Column(name = "SCHOOL_ID") 
	public String getSCHOOL_ID() {
		return SCHOOL_ID;
	}
	public void setSCHOOL_ID(String sCHOOL_ID) {
		SCHOOL_ID = sCHOOL_ID;
	}
	@Id
	@Column(name = "COLUMN_ID") 
	public String getCOLUMN_ID() {
		return COLUMN_ID;
	}
	public void setCOLUMN_ID(String cOLUMN_ID) {
		COLUMN_ID = cOLUMN_ID;
	}
	@Column(name = "COLUMN_VALUES") 
	@Lob
	public String getCOLUMN_VALUES() {
		return COLUMN_VALUES;
	}
	public void setCOLUMN_VALUES(String cOLUMN_VALUES) {
		COLUMN_VALUES = cOLUMN_VALUES;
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
}
