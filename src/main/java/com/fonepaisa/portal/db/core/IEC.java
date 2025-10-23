package com.fonepaisa.portal.db.core;
import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "INSTN_EVENT_CHARGE_TABLE")
public class IEC  implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -4566197527407125921L;
	private String instn_id;
	private String event_id;
	private String chrg_code;
	private Integer round_off;
	private String round_off_ind;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	@Id
	@Column(name = "instn_id")
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Id
	@Column(name = "event_id")
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	@Column(name = "chrg_code")
	public String getChrg_code() {
		return chrg_code;
	}
	public void setChrg_code(String chrg_code) {
		this.chrg_code = chrg_code;
	}
	@Column(name = "round_off")
	public Integer getRound_off() {
		return round_off;
	}
	public void setRound_off(Integer round_off) {
		this.round_off = round_off;
	}
	@Column(name = "round_off_ind")
	public String getRound_off_ind() {
		return round_off_ind;
	}
	public void setRound_off_ind(String round_off_ind) {
		this.round_off_ind = round_off_ind;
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
}
