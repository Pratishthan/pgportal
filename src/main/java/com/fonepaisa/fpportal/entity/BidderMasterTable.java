package com.fonepaisa.fpportal.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
@Entity
@Table(name = "BIDDER_MASTER_TABLE")
public class BidderMasterTable implements Serializable{
	private static final long serialVersionUID = -347895179909672965L;
	private long srl_num;
	private String app_num;
	private String instn_id;
	private String tender_id;
	private String name;
	private String bidder_company;
	private String email;
	private String mobile;
	private String address;
	private String city;
	private String postal_code;
	private String addnl_info;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	@Id
	@Column(name = "srl_num") 
	public long getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(long srl_num) {
		this.srl_num = srl_num;
	}
	@Column(name = "app_num") 
	public String getApp_num() {
		return app_num;
	}
	public void setApp_num(String app_num) {
		this.app_num = app_num;
	}
	@Column(name = "instn_id") 
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Column(name = "tender_id") 
	public String getTender_id() {
		return tender_id;
	}
	public void setTender_id(String tender_id) {
		this.tender_id = tender_id;
	}
	@Column(name = "name") 
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	@Column(name = "bidder_company") 
	public String getBidder_company() {
		return bidder_company;
	}
	public void setBidder_company(String bidder_company) {
		this.bidder_company = bidder_company;
	}
	@Column(name = "email") 
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	@Column(name = "mobile") 
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	@Column(name = "address") 
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	@Column(name = "city") 
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	@Column(name = "postal_code") 
	public String getPostal_code() {
		return postal_code;
	}
	public void setPostal_code(String postal_code) {
		this.postal_code = postal_code;
	}
	@Column(name = "addnl_info")
	public String getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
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
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "BidderMasterTable [srl_num=" + srl_num + ", app_num=" + app_num
				+ ", instn_id=" + instn_id + ", tender_id=" + tender_id
				+ ", name=" + name + ", bidder_company=" + bidder_company
				+ ", email=" + email + ", mobile=" + mobile + ", address="
				+ address + ", city=" + city + ", postal_code=" + postal_code
				+ ", mod_count=" + mod_count + ", created_by=" + created_by
				+ ", created_at=" + created_at + ", last_edited_by="
				+ last_edited_by + ", last_edited_at=" + last_edited_at + "]";
	}
}
