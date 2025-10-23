package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "EHT")
public class EHT implements Serializable{

	private static final long serialVersionUID = 1L;
	private String seq_no;
	private String req_type;
	private String req_id;
	private String category;
	private String data;
	private String excp_reason;
	private String excp_code;
	private String status_flg;
	private String app_type;
	private String device_type;
	private String handled_by;
	private Date raised_on;
	private Date handled_on;
	private String remarks;
	private String fp_ref;
	private String ext_ref;
	private Double tran_amt;
	private String severity;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	@Id
	@Column(name = "seq_no")
	public String getSeq_no() {
		return seq_no;
	}
	public void setSeq_no(String seq_no) {
		this.seq_no = seq_no;
	}
	@Id
	@Column(name = "req_type")
	public String getReq_type() {
		return req_type;
	}
	public void setReq_type(String req_type) {
		this.req_type = req_type;
	}
	@Id
	@Column(name = "req_id")
	public String getReq_id() {
		return req_id;
	}
	public void setReq_id(String req_id) {
		this.req_id = req_id;
	}
	@Column(name = "category")
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	@Column(name = "data")
	@Lob
	public String getData() {
		return data;
	}
	public void setData(String data) {
		this.data = data;
	}
	@Column(name = "excp_reason")
	public String getExcp_reason() {
		return excp_reason;
	}
	public void setExcp_reason(String excp_reason) {
		this.excp_reason = excp_reason;
	}
	@Column(name = "excp_code")
	public String getExcp_code() {
		return excp_code;
	}
	public void setExcp_code(String excp_code) {
		this.excp_code = excp_code;
	}
	@Column(name = "status_flg")
	public String getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(String status_flg) {
		this.status_flg = status_flg;
	}
	@Column(name = "app_type")
	public String getApp_type() {
		return app_type;
	}
	public void setApp_type(String app_type) {
		this.app_type = app_type;
	}
	@Column(name = "device_type")
	public String getDevice_type() {
		return device_type;
	}
	public void setDevice_type(String device_type) {
		this.device_type = device_type;
	}
	@Column(name = "handled_by")
	public String getHandled_by() {
		return handled_by;
	}
	public void setHandled_by(String handled_by) {
		this.handled_by = handled_by;
	}
	@Column(name = "raised_on")
	public Date getRaised_on() {
		return raised_on;
	}
	public void setRaised_on(Date raised_on) {
		this.raised_on = raised_on;
	}
	@Column(name = "handled_on")
	public Date getHandled_on() {
		return handled_on;
	}
	public void setHandled_on(Date handled_on) {
		this.handled_on = handled_on;
	}
	@Column(name = "remarks")
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	@Column(name = "fp_ref")
	public String getFp_ref() {
		return fp_ref;
	}
	public void setFp_ref(String fp_ref) {
		this.fp_ref = fp_ref;
	}
	@Column(name = "ext_ref")
	public String getExt_ref() {
		return ext_ref;
	}
	public void setExt_ref(String ext_ref) {
		this.ext_ref = ext_ref;
	}
	@Column(name = "tran_amt")
	public Double getTran_amt() {
		return tran_amt;
	}
	public void setTran_amt(Double tran_amt) {
		this.tran_amt = tran_amt;
	}
	@Column(name = "severity")
	public String getSeverity() {
		return severity;
	}
	public void setSeverity(String severity) {
		this.severity = severity;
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
	
	

}
