package com.fonepaisa.fpportal.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="SCHOOL_PARAMETER_TABLE")
public class School_paramtable implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String SCHOOL_ID;
	private String COLUMN_ID;
	private String COLUMN_VALUES;
	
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
	public String getCOLUMN_VALUES() {
		return COLUMN_VALUES;
	}
	public void setCOLUMN_VALUES(String cOLUMN_VALUES) {
		COLUMN_VALUES = cOLUMN_VALUES;
	}

}
