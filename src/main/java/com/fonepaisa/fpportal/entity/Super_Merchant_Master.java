package com.fonepaisa.fpportal.entity;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "SMMT")
public class Super_Merchant_Master implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = -5524828444256360313L;
	@Id
	@Column(name = "INSTITUTION_ID")
	private String instn_id;
	@Column(name = "ALLWD_ADDRESS_TYPES")
	private String allwd_addr_type;
	@Column(name = "ALLWD_TXN_TYPES")
	private String allwd_txn_type;
	@Column(name = "API_KEY")
	private String api_key;
	@Column(name = "TRAN_AUTH")
	private String tran_auth;
	@Column(name = "MOD_COUNT")
	private String mod_count;
	@Column(name = "CREATED_BY")
	private String create_by;
	@Column(name = "CREATED_AT")
	private Date created_at;
	@Column(name = "LAST_EDITED_BY")
	private String last_edited_by;
	@Column(name = "LAST_EDITED_AT")
	private Date last_edited_at;
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getAllwd_addr_type() {
		return allwd_addr_type;
	}
	public void setAllwd_addr_type(String allwd_addr_type) {
		this.allwd_addr_type = allwd_addr_type;
	}
	public String getAllwd_txn_type() {
		return allwd_txn_type;
	}
	public void setAllwd_txn_type(String allwd_txn_type) {
		this.allwd_txn_type = allwd_txn_type;
	}
	public String getApi_key() {
		return api_key;
	}
	public void setApi_key(String api_key) {
		this.api_key = api_key;
	}
	public String getTran_auth() {
		return tran_auth;
	}
	public void setTran_auth(String tran_auth) {
		this.tran_auth = tran_auth;
	}
	public String getMod_count() {
		return mod_count;
	}
	public void setMod_count(String mod_count) {
		this.mod_count = mod_count;
	}
	public String getCreate_by() {
		return create_by;
	}
	public void setCreate_by(String create_by) {
		this.create_by = create_by;
	}
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
}
