package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="PARAMETER_MAP_TABLE")
public class PMP implements Serializable{
	
	private static final long serialVersionUID = 2378186121811154875L;
	private String parameter_name;
    private String parameter_value;
    private String created_by;
    private Date created_at;
    private String last_edited_by;
    private Date last_edited_at;
    @Id
    @Column(name="PARAMETER_NAME")
    public String getParameter_name() {
		return parameter_name;
	}
	public void setParameter_name(String parameter_name) {
		this.parameter_name = parameter_name;
	}
	
	@Column(name="PARAMETER_VALUE")
	public String getParameter_value() {
		return parameter_value;
	}
	public void setParameter_value(String parameter_value) {
		this.parameter_value = parameter_value;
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
