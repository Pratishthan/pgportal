package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Blob;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "EEB")
public class EEB implements Serializable{
	

	private static final long serialVersionUID = 1L;
	private String entity_id;
	private Character entity_type;
	private Date from_date;
	private Date to_date;
	private Double closing_bal;
	private Character closing_bal_dr_cr_ind;
	private Double tot_cr_amt;
	private Double tot_dr_amt;
	private Blob addnl_info;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	@Id
	@Column(name = "entity_id")
	public String getEntity_id() {
		return entity_id;
	}
	public void setEntity_id(String entity_id) {
		this.entity_id = entity_id;
	}
	@Id
	@Column(name = "entity_type")
	public Character getEntity_type() {
		return entity_type;
	}
	public void setEntity_type(Character entity_type) {
		this.entity_type = entity_type;
	}
	@Id
	@Column(name = "from_date")
	public Date getFrom_date() {
		return from_date;
	}
	public void setFrom_date(Date from_date) {
		this.from_date = from_date;
	}
	@Id
	@Column(name = "to_date")
	public Date getTo_date() {
		return to_date;
	}
	public void setTo_date(Date to_date) {
		this.to_date = to_date;
	}
	@Column(name = "closing_bal")
	public Double getClosing_bal() {
		return closing_bal;
	}
	public void setClosing_bal(Double closing_bal) {
		this.closing_bal = closing_bal;
	}
	@Column(name = "closing_bal_dr_cr_ind")
	public Character getClosing_bal_dr_cr_ind() {
		return closing_bal_dr_cr_ind;
	}
	public void setClosing_bal_dr_cr_ind(Character closing_bal_dr_cr_ind) {
		this.closing_bal_dr_cr_ind = closing_bal_dr_cr_ind;
	}
	@Column(name = "tot_cr_amt")
	public Double getTot_cr_amt() {
		return tot_cr_amt;
	}
	public void setTot_cr_amt(Double tot_cr_amt) {
		this.tot_cr_amt = tot_cr_amt;
	}
	@Column(name = "tot_dr_amt")
	public Double getTot_dr_amt() {
		return tot_dr_amt;
	}
	public void setTot_dr_amt(Double tot_dr_amt) {
		this.tot_dr_amt = tot_dr_amt;
	}
	@Column(name = "addnl_info")
	public Blob getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(Blob addnl_info) {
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
	@Column(name = "serialversionuid")
	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	

}
