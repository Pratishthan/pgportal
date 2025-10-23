package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "INVOICE_PARTY_MASTER")
public class PartyMaster implements Serializable{

	private static final long serialVersionUID = 1L;
	private String party_id;
	private String party_instn_id;
	private String party_category;
	private String reln_code;
	private String reln_merchant_id;
	private String bene_id;
	private String status_flg;
	private String last_status_upd_date;
	private Integer due_date_offset;
	
	private String name;
	private String address1;
	private String address2;
	private String city;
	private String state;
	private String country;
	private String pincode;
	private String email;
	private String mobile_no;
	private String verified_by;
	private Date verified_date;
	private String gstin;
	private String ext_id;
	
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	
	public PartyMaster() {
		party_id = "";
		party_instn_id = "";
		party_category = "";
		reln_code = "";
		reln_merchant_id = "";
		bene_id = "";
		status_flg = "";
		last_status_upd_date = "";
		
		name = "";
		address1 = "";
		address2 = "";
		city = "";
		state = "";
		country = "";
		pincode = "";
		email = "";
		mobile_no = "";
		verified_by = "";
		gstin = "";
		mod_count = 0;
		created_by = "";
		last_edited_by = "";
		created_at = new Date(System.currentTimeMillis());
		ext_id = "";
	}
	@Id
	@Column(name = "party_id")
	public String getParty_id() {
		return party_id;
	}

	public void setParty_id(String party_id) {
		this.party_id = party_id;
	}
	
	@Column(name = "party_instn_id")
	public String getParty_instn_id() {
		return party_instn_id;
	}
	public void setParty_instn_id(String party_instn_id) {
		this.party_instn_id = party_instn_id;
	}
	@Column(name = "reln_code")
	public String getReln_code() {
		return reln_code;
	}

	public void setReln_code(String reln_code) {
		this.reln_code = reln_code;
	}
	@Column(name = "reln_merchant_id")
	public String getReln_merchant_id() {
		return reln_merchant_id;
	}

	public void setReln_merchant_id(String reln_merchant_id) {
		this.reln_merchant_id = reln_merchant_id;
	}
	
	@Column(name = "party_category")
	public String getParty_category() {
		return party_category;
	}
	public void setParty_category(String party_category) {
		this.party_category = party_category;
	}

	@Column(name = "bene_id")
	public String getBene_id() {
		return bene_id;
	}

	public void setBene_id(String bene_id) {
		this.bene_id = bene_id;
	}

	@Column(name = "status_flg")
	public String getStatus_flg() {
		return status_flg;
	}

	public void setStatus_flg(String status_flg) {
		this.status_flg = status_flg;
	}

	@Column(name = "last_status_upd_date")
	public String getLast_status_upd_date() {
		return last_status_upd_date;
	}

	public void setLast_status_upd_date(String last_status_upd_date) {
		this.last_status_upd_date = last_status_upd_date;
	}
	@Column(name = "due_date_offset")
	public Integer getDue_date_offset() {
		return due_date_offset;
	}
	public void setDue_date_offset(Integer due_date_offset) {
		this.due_date_offset = due_date_offset;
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
	
	@Column(name = "ext_id")
	public String getExt_id() {
		return ext_id;
	}
	public void setExt_id(String ext_id) {
		this.ext_id = ext_id;
	}
	
	@Column(name = "name")
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	
	@Column(name = "address1")
	public String getAddress1() {
		return address1;
	}
	public void setAddress1(String address1) {
		this.address1 = address1;
	}
	
	@Column(name = "address2")
	public String getAddress2() {
		return address2;
	}
	public void setAddress2(String address2) {
		this.address2 = address2;
	}
	
	@Column(name = "city")
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	
	@Column(name = "state")
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	
	@Column(name = "country")
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	
	@Column(name = "pincode")
	public String getPincode() {
		return pincode;
	}
	public void setPincode(String pincode) {
		this.pincode = pincode;
	}
	
	@Column(name = "email")
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	
	@Column(name = "mobile_no")
	public String getMobile_no() {
		return mobile_no;
	}
	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}
	
	@Column(name = "verified_by")
	public String getVerified_by() {
		return verified_by;
	}
	public void setVerified_by(String verified_by) {
		this.verified_by = verified_by;
	}
	
	@Column(name = "verified_date")
	public Date getVerified_date() {
		return verified_date;
	}
	public void setVerified_date(Date verified_date) {
		this.verified_date = verified_date;
	}
	
	@Column(name = "gstin")
	public String getGstin() {
		return gstin;
	}
	public void setGstin(String gstin) {
		this.gstin = gstin;
	}
}
