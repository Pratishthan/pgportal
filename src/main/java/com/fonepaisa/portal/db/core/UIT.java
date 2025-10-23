package com.fonepaisa.portal.db.core;

import java.sql.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;


@Entity
@Table(name = "UIT")
public class UIT {
	private String seq_no;
	private Character user_type;
	private String user_id;
	private Character req_type;
	private String req_ref;
	private Date msg_date;
	private Character status_flg;
	private String subject;
	private String instn_id;
	private Date created_at;
	private String created_by;
	private Date last_edited_at;
	private String last_edited_by;
	private Integer mod_count;
	private RPT report_data;
	@OneToOne(targetEntity = RPT.class,cascade = CascadeType.ALL,fetch = FetchType.LAZY)	
	@JoinColumn(updatable=false,insertable=false,name="req_ref",referencedColumnName="seq_no")
	public RPT getReport_data() {
		return report_data;
	}
	public void setReport_data(RPT report_data) {
		this.report_data = report_data;
	}
	@Id
	@Column(name = "seq_no")
	public String getSeq_no() {
		return seq_no;
	}
	public void setSeq_no(String seq_no) {
		this.seq_no = seq_no;
	}

	@Column(name = "user_type")
	public Character getUser_type() {
		return user_type;
	}
	public void setUser_type(Character user_type) {
		this.user_type = user_type;
	}
	@Column(name = "user_id")
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	@Column(name = "req_type")
	public Character getReq_type() {
		return req_type;
	}
	public void setReq_type(Character req_type) {
		this.req_type = req_type;
	}
	@Column(name = "req_ref")
	public String getReq_ref() {
		return req_ref;
	}
	public void setReq_ref(String req_ref) {
		this.req_ref = req_ref;
	}
	@Column(name = "msg_date")
	public Date getMsg_date() {
		return msg_date;
	}
	public void setMsg_date(Date msg_date) {
		this.msg_date = msg_date;
	}
	@Column(name = "status_flg")
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}
	@Column(name = "subject")
	public String getSubject() {
		return subject;
	}
	public void setSubject(String subject) {
		this.subject = subject;
	}
	@Column(name = "instn_id")
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Column(name = "created_at")
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name = "created_by")
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "last_edited_at")
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Column(name = "last_edited_by")
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Version
	@Column(name = "mod_count")
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	@Override
	public String toString() {
		return "UIT [seq_no=" + seq_no + ", user_type=" + user_type + ", user_id=" + user_id + ", req_type=" + req_type
				+ ", req_ref=" + req_ref + ", msg_date=" + msg_date + ", status_flg=" + status_flg + ", subject="
				+ subject + ", instn_id=" + instn_id + ", created_at=" + created_at + ", created_by=" + created_by
				+ ", last_edited_at=" + last_edited_at + ", last_edited_by=" + last_edited_by + ", mod_count="
				+ mod_count + ", report_data=" + report_data + "]";
	}

	
}
