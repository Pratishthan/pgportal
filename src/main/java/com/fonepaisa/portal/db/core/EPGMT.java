package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="EXT_PG_MASTER")
public class EPGMT implements Serializable{
	private static final long serialVersionUID = 2012223558452545047L;
	private String pg_id;
	private String epg_id;
	private String epg_name;
	private int mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	private String bank_acct_id;
	private String xfer_charge_code;
	private String instn_classes;
	private Character merch_onb_reqd;
	@Id
	@Column(name = "pg_id") 
	public String getPg_id() {
		return pg_id;
	}
	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}
	@Column(name = "epg_id") 
	public String getEpg_id() {
		return epg_id;
	}
	public void setEpg_id(String epg_id) {
		this.epg_id = epg_id;
	}
	@Column(name = "epg_name") 
	public String getEpg_name() {
		return epg_name;
	}
	public void setEpg_name(String epg_name) {
		this.epg_name = epg_name;
	}
	@Column(name = "mod_count") 
	public int getMod_count() {
		return mod_count;
	}
	public void setMod_count(int mod_count) {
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
	@Column(name = "bank_acct_id") 
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}
	@Column(name = "xfer_charge_code") 
	public String getXfer_charge_code() {
		return xfer_charge_code;
	}
	public void setXfer_charge_code(String xfer_charge_code) {
		this.xfer_charge_code = xfer_charge_code;
	}
	@Column(name = "instn_classes") 
	public String getInstn_classes() {
		return instn_classes;
	}
	public void setInstn_classes(String instn_classes) {
		this.instn_classes = instn_classes;
	}
	@Column(name = "merch_onb_reqd") 
	public Character getMerch_onb_reqd() {
		return merch_onb_reqd;
	}
	public void setMerch_onb_reqd(Character merch_onb_reqd) {
		this.merch_onb_reqd = merch_onb_reqd;
	}
	@Override
	public String toString() {
		return "EPGMT [pg_id=" + pg_id + ", epg_id=" + epg_id + ", epg_name="
				+ epg_name + ", mod_count=" + mod_count + ", created_by="
				+ created_by + ", created_at=" + created_at
				+ ", last_edited_by=" + last_edited_by + ", last_edited_at="
				+ last_edited_at + ", bank_acct_id=" + bank_acct_id
				+ ", xfer_charge_code=" + xfer_charge_code + ", instn_class="
				+ instn_classes + ", merch_onb_reqd=" + merch_onb_reqd + "]";
	}
}
