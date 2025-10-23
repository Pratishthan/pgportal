package com.fonepaisa.portal.db.core;

import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "RPT")
public class RPT {

	private String seq_no;
	private String type;
	private Date start_time;
	private Date creation_time;
	private Date expiry_time;
	private Character status_flg;
	private Character download_flg;
	private String file_path;
	private String inquiry_params;
	private String file_type;
	private String resp_code;
	private String resp_msg;
	private Date created_at;
	private String created_by;
	private Date last_edited_at;
	private String last_edited_by;
	private Integer mod_count;
	@Id
	@Column(name = "seq_no")
	public String getSeq_no() {
		return seq_no;
	}
	public void setSeq_no(String seq_no) {
		this.seq_no = seq_no;
	}
	@Column(name = "type")
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	@Column(name = "start_time")
	public Date getStart_time() {
		return start_time;
	}
	public void setStart_time(Date start_time) {
		this.start_time = start_time;
	}
	@Column(name = "creation_time")
	public Date getCreation_time() {
		return creation_time;
	}
	public void setCreation_time(Date creation_time) {
		this.creation_time = creation_time;
	}
	@Column(name = "expiry_time")
	public Date getExpiry_time() {
		return expiry_time;
	}
	public void setExpiry_time(Date expiry_time) {
		this.expiry_time = expiry_time;
	}
	@Column(name = "status_flg")
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}
	@Column(name = "download_flg")
	public Character getDownload_flg() {
		return download_flg;
	}
	public void setDownload_flg(Character download_flg) {
		this.download_flg = download_flg;
	}
	@Column(name = "file_path")
	public String getFile_path() {
		return file_path;
	}
	public void setFile_path(String file_path) {
		this.file_path = file_path;
	}
	@Lob
	@Column(name = "inquiry_params")
	public String getInquiry_params() {
		return inquiry_params;
	}
	public void setInquiry_params(String inquiry_params) {
		this.inquiry_params = inquiry_params;
	}
	@Column(name = "file_type")
	public String getFile_type() {
		return file_type;
	}
	public void setFile_type(String file_type) {
		this.file_type = file_type;
	}
	@Column(name = "resp_code")
	public String getResp_code() {
		return resp_code;
	}
	public void setResp_code(String resp_code) {
		this.resp_code = resp_code;
	}
	@Column(name = "resp_msg")
	public String getResp_msg() {
		return resp_msg;
	}
	public void setResp_msg(String resp_msg) {
		this.resp_msg = resp_msg;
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
		return "RPT [seq_no=" + seq_no + ", type=" + type + ", start_time=" + start_time + ", creation_time="
				+ creation_time + ", expiry_time=" + expiry_time + ", status_flg=" + status_flg + ", download_flg="
				+ download_flg + ", file_path=" + file_path + ", inquiry_params=" + inquiry_params + ", file_type="
				+ file_type + ", resp_code=" + resp_code + ", resp_msg=" + resp_msg + ", created_at=" + created_at
				+ ", created_by=" + created_by + ", last_edited_at=" + last_edited_at + ", last_edited_by="
				+ last_edited_by + ", mod_count=" + mod_count + "]";
	}

}
