package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.OneToOne;
import javax.persistence.Table;

@Entity
@Table(name = "POS_DEVICE_TABLE")
public class POS implements Serializable{
	private static final long serialVersionUID = 8858832923375517335L;
	private String dev_owner_instn_id;
	private String dev_id;
	private String pos_provider;
	private Character tid_type;
	private String device_serial_number;
	private String tid_number;
	private Character international_card_allowed;
	private String tid_sim_provider;
	private String tid_sim_number;
	private String tid_mobile_number;
	private String addnl_info;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	private Integer mod_count;
	@Id
	@Column(name = "dev_owner_instn_id") 
	public String getDev_owner_instn_id() {
		return dev_owner_instn_id;
	}
	
	public void setDev_owner_instn_id(String dev_owner_instn_id) {
		this.dev_owner_instn_id = dev_owner_instn_id;
	}
	@Id
	@Column(name = "dev_id") 
	public String getDev_id() {
		return dev_id;
	}
	public void setDev_id(String dev_id) {
		this.dev_id = dev_id;
	}
	@Column(name = "pos_provider") 
	public String getPos_provider() {
		return pos_provider;
	}
	public void setPos_provider(String pos_provider) {
		this.pos_provider = pos_provider;
	}
	@Column(name = "tid_type") 
	public Character getTid_type() {
		return tid_type;
	}
	public void setTid_type(Character tid_type) {
		this.tid_type = tid_type;
	}
	@Column(name = "device_serial_number") 
	public String getDevice_serial_number() {
		return device_serial_number;
	}
	public void setDevice_serial_number(String device_serial_number) {
		this.device_serial_number = device_serial_number;
	}
	@Column(name = "tid_number") 
	public String getTid_number() {
		return tid_number;
	}
	public void setTid_number(String tid_number) {
		this.tid_number = tid_number;
	}
	@Column(name = "international_card_allowed") 
	public Character getInternational_card_allowed() {
		return international_card_allowed;
	}
	public void setInternational_card_allowed(Character international_card_allowed) {
		this.international_card_allowed = international_card_allowed;
	}
	@Column(name = "tid_sim_provider") 
	public String getTid_sim_provider() {
		return tid_sim_provider;
	}
	public void setTid_sim_provider(String tid_sim_provider) {
		this.tid_sim_provider = tid_sim_provider;
	}
	@Column(name = "tid_sim_number") 
	public String getTid_sim_number() {
		return tid_sim_number;
	}
	public void setTid_sim_number(String tid_sim_number) {
		this.tid_sim_number = tid_sim_number;
	}
	@Column(name = "tid_mobile_number") 
	public String getTid_mobile_number() {
		return tid_mobile_number;
	}
	public void setTid_mobile_number(String tid_mobile_number) {
		this.tid_mobile_number = tid_mobile_number;
	}
	@Column(name = "addnl_info") 
	public String getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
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
	@Column(name = "mod_count") 
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}	
}
