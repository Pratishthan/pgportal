package com.fonepaisa.fpportal.entity;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

@Entity
@Table(name = "DCT")
public class DataCacheTable implements Serializable {
	
	private static final long serialVersionUID = -98779891967823961L;
	private String type = "";
	private String key1 = "";
	private String key2 = "";
	private String key3 = "";
	private Integer keyn1 = 0;
	private Integer keyn2 = 0;
	private String data;
	private Date expiry_date;
	private Integer mod_count;
	private String created_by; 
	private Date created_at;
	private String Last_edited_by; 
	private Date Last_edited_at;
	
	@Id
	@Column(name = "type") 
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	@Id
	@Column(name = "key1") 
	public String getKey1() {
		return key1;
	}
	public void setKey1(String key1) {
		this.key1 = key1;
	}
	@Id
	@Column(name = "key2") 
	public String getKey2() {
		return key2;
	}
	public void setKey2(String key2) {
		this.key2 = key2;
	}
	@Id
	@Column(name = "key3") 
	public String getKey3() {
		return key3;
	}
	public void setKey3(String key3) {
		this.key3 = key3;
	}
	@Id
	@Column(name = "keyn1") 
	public Integer getKeyn1() {
		return keyn1;
	}
	public void setKeyn1(Integer keyn1) {
		this.keyn1 = keyn1;
	}
	@Id
	@Column(name = "keyn2") 
	public Integer getKeyn2() {
		return keyn2;
	}
	public void setKeyn2(Integer keyn2) {
		this.keyn2 = keyn2;
	}
	@Column(name = "data") 
	@Lob
	public String getData() {
		return data;
	}
	public void setData(String data) {
		this.data = data;
	}
	@Column(name = "expiry_date") 
	public Date getExpiry_date() {
		return expiry_date;
	}
	public void setExpiry_date(Date expiry_date) {
		this.expiry_date = expiry_date;
	}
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
	@Column(name = "Last_edited_by") 
	public String getLast_edited_by() {
		return Last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		Last_edited_by = last_edited_by;
	}
	@Column(name = "Last_edited_at") 
	public Date getLast_edited_at() {
		return Last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		Last_edited_at = last_edited_at;
	}
	@Override
	public String toString() {
		return "DataCacheTable [type=" + type + ", key1=" + key1 + ", key2="
				+ key2 + ", key3=" + key3 + ", keyn1=" + keyn1 + ", keyn2="
				+ keyn2 + ", data=" + data + ", expiry_date=" + expiry_date
				+ ", mod_count=" + mod_count + ", created_by=" + created_by
				+ ", created_at=" + created_at + ", Last_edited_by="
				+ Last_edited_by + ", Last_edited_at=" + Last_edited_at + "]";
	}
	
	
}
