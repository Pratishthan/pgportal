package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
@Entity
@Table(name = "PG_BIN_CACHE_SYN")
public class PG_BIN_CACHE_SYN  implements Serializable{
	private static final long serialVersionUID = 9053256272451649088L;
	private String bin;
	private Character type;
	private String bank_desc;
	private String card_desc;
	private String card_brand;
	private String country_code;
	private Character international;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	@Id
	@Column(name = "bin") 
	public String getBin() {
		return bin;
	}
	public void setBin(String bin) {
		this.bin = bin;
	}
	@Column(name = "type") 
	public Character getType() {
		return type;
	}
	public void setType(Character type) {
		this.type = type;
	}
	@Column(name = "bank_desc") 
	public String getBank_desc() {
		return bank_desc;
	}
	public void setBank_desc(String bank_desc) {
		this.bank_desc = bank_desc;
	}
	@Column(name = "card_desc") 
	public String getCard_desc() {
		return card_desc;
	}
	public void setCard_desc(String card_desc) {
		this.card_desc = card_desc;
	}
	@Column(name = "card_brand") 
	public String getCard_brand() {
		return card_brand;
	}
	public void setCard_brand(String card_brand) {
		this.card_brand = card_brand;
	}
	@Column(name = "country_code") 
	public String getCountry_code() {
		return country_code;
	}
	public void setCountry_code(String country_code) {
		this.country_code = country_code;
	}
	@Column(name = "international") 
	public Character getInternational() {
		return international;
	}
	public void setInternational(Character international) {
		this.international = international;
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
