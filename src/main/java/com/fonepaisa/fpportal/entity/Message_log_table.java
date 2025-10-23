package com.fonepaisa.fpportal.entity;

import java.sql.Blob;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "MESSAGE_LOG_TABLE")
public class Message_log_table {
	private String msg_id;
	private String orig_device;
	private String resp_device;
	private Blob orig_msg;
	private Blob resp_msg;
	private char status_flg;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	
	@Id
	@Column(name = "MSG_ID")
	public String getMsg_id() {
		return msg_id;
	}
	public void setMsg_id(String msg_id) {
		this.msg_id = msg_id;
	}
	@Column(name = "ORIG_DEVICE")
	public String getOrig_device() {
		return orig_device;
	}
	public void setOrig_device(String orig_device) {
		this.orig_device = orig_device;
	}
	@Column(name = "RESP_DEVICE")
	public String getResp_device() {
		return resp_device;
	}
	public void setResp_device(String resp_device) {
		this.resp_device = resp_device;
	}
	@Column(name = "ORIG_MSG")
	public Blob getOrig_msg() {
		return orig_msg;
	}
	public void setOrig_msg(Blob orig_msg) {
		this.orig_msg = orig_msg;
	}
	@Column(name = "RESP_MSG")
	public Blob getResp_msg() {
		return resp_msg;
	}
	public void setResp_msg(Blob resp_msg) {
		this.resp_msg = resp_msg;
	}
	@Column(name = "STATUS_FLG")
	public char getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(char status_flg) {
		this.status_flg = status_flg;
	}
	@Column(name = "CREATED_BY")
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "CREATED_AT")
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name = "LAST_EDITED_BY")
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Column(name = "LAST_EDITED_AT")
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	
}
