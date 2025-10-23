package com.fonepaisa.fpportal.entity;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "INTIMATION_EVENT_MAPPER_TABLE")
public class Intimation_Event_Mapper implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private String bank_id;
	private String bank_acct_number;
	private String virtual_id;
	private String cr_dr_ind;
	private String event_id;
	private String instn_id;
	private String srl_num;
	private String virtual_str;
	private String consumer_lookup;
	private String notif;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;

	
	@Id
	@Column(name = "bank_id")
	public String getBank_id() {
		return bank_id;
	}
	public void setBank_id(String bank_id) {
		this.bank_id = bank_id;
	}
	@Id
	@Column(name = "bank_acct_number")
	public String getBank_acct_number() {
		return bank_acct_number;
	}
	public void setBank_acct_number(String bank_acct_number) {
		this.bank_acct_number = bank_acct_number;
	}
	@Id
	@Column(name = "virtual_id")
	public String getVirtual_id() {
		return virtual_id;
	}
	public void setVirtual_id(String virtual_id) {
		this.virtual_id = virtual_id;
	}
	@Id
	@Column(name = "cr_dr_ind")
	public String getCr_dr_ind() {
		return cr_dr_ind;
	}
	public void setCr_dr_ind(String cr_dr_ind) {
		this.cr_dr_ind = cr_dr_ind;
	}
	@Column(name = "event_id")
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	@Column(name = "instn_id")
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Id
	@Column(name = "srl_num")
	public String getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	@Column(name = "virtual_str")
	public String getVirtual_str() {
		return virtual_str;
	}
	public void setVirtual_str(String virtual_str) {
		this.virtual_str = virtual_str;
	}
	
	@Column(name = "consumer_lookup")
	public String getConsumer_lookup() {
		return consumer_lookup;
	}
	public void setConsumer_lookup(String consumer_lookup) {
		this.consumer_lookup = consumer_lookup;
	}
	@Column(name = "notif")
	public String getNotif() {
		return notif;
	}
	public void setNotif(String notif) {
		this.notif = notif;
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
	@Override
	public String toString() {
		return "Intimation_Event_Mapper [bank_id=" + bank_id + ", bank_acct_number=" + bank_acct_number
				+ ", virtual_id=" + virtual_id + ", cr_dr_ind=" + cr_dr_ind + ", event_id=" + event_id + ", instn_id="
				+ instn_id + ", srl_num=" + srl_num + ", virtual_str=" + virtual_str + "]";
	}
	

}

