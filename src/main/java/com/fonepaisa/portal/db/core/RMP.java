package com.fonepaisa.portal.db.core;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "RMP")
public class RMP {
	
    private String udf_role;
    private String roles;
    private String role_desc;
    private Integer mod_count;
    private String created_by;
    private Date created_at;
    private String last_edited_by;
    private Date last_edited_at;
    @Id
	@Column(name = "udf_role")
	public String getUdf_role() {
		return udf_role;
	}
	public void setUdf_role(String udf_role) {
		this.udf_role = udf_role;
	}
	@Column(name = "roles")
	public String getRoles() {
		return roles;
	}
	public void setRoles(String roles) {
		this.roles = roles;
	}
	@Column(name = "role_desc")
	public String getRole_desc() {
		return role_desc;
	}
	public void setRole_desc(String role_desc) {
		this.role_desc = role_desc;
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
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	
    
    
        
}
