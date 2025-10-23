package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "PG_MPM") 
public class PG_MPM implements Serializable{
	private static final long serialVersionUID = 9053256272451649088L;
	private String merchant_id;
	private String srl_num;
	private String pg_id;
	private String addnl_params;
	private Integer priority;
	private Date created_at;
	private Date last_edited_at;
	private Integer mod_count;
	private String created_by;
	private String last_edited_by;
	@Id
	@Column(name = "merch_dmn")
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	@Id
	@Column(name = "SRL_NUM")
	public String getSrl_num() {
		return srl_num;
	}
	
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	@Column(name = "pgid") 
	public String getPg_id() {
		return pg_id;
	}
	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}
	@Column(name = "addnl_params") 
	public String getAddnl_params() {
		return addnl_params;
	}
	public void setAddnl_params(String addnl_params) {
		this.addnl_params = addnl_params;
	}
	@Column(name = "priority") 
	public Integer getPriority() {
		return priority;
	}
	public void setPriority(Integer priority) {
		this.priority = priority;
	}
	@Column(name = "created_at") 
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name = "last_edited_at") 
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Column(name = "created_by") 
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "last_edited_by") 
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Column(name = "mod_count")
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	@Override
	public String toString() {
		return "PG_MPM [merch_dmn=" + merchant_id + ", srl_num=" + srl_num
				+ ", pg_id=" + pg_id + ", addnl_params=" + addnl_params
				+ ", priority=" + priority + ", created_at=" + created_at
				+ ", last_edited_at=" + last_edited_at + ", mod_count="
				+ mod_count + ", created_by=" + created_by
				+ ", last_edited_by=" + last_edited_by + "]";
	}
	
}
