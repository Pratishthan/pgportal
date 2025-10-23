package com.fonepaisa.portal.db.core;

import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "BET")
public class BET {
	private String batch_id;
	private String prog_id;
	private String event_id;
	private Character status_flg;
	private Date req_date;
	private Date exec_date;
	private String req_instn_id;
	private String req_device_id;
	private String req_user_id;
	private String data_01;
	private String data_02;
	private String data_03;
	private String data_04;
	private String data_05;
	private String data_06;
	private String data_07;
	private String data_08;
	private String data_09;
	private String data_10;
	private String cb_url;
	private String remarks;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	private Integer tot_rec_cnt;
	private Integer pending_processing;
	private Integer succ_rec_cnt;
	private Integer failed_rec_cnt;
	private String session_id;
	private String call_back_action;

	@Id
	@Column(name = "batch_id")
	public String getBatch_id() {
		return batch_id;
	}

	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}

	@Column(name = "prog_id")
	public String getProg_id() {
		return prog_id;
	}

	public void setProg_id(String prog_id) {
		this.prog_id = prog_id;
	}

	@Column(name = "event_id")
	public String getEvent_id() {
		return event_id;
	}

	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}

	@Column(name = "status_flg")
	public Character getStatus_flg() {
		return status_flg;
	}

	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}

	@Column(name = "req_date")
	public Date getReq_date() {
		return req_date;
	}

	public void setReq_date(Date req_date) {
		this.req_date = req_date;
	}

	@Column(name = "exec_date")
	public Date getExec_date() {
		return exec_date;
	}

	public void setExec_date(Date exec_date) {
		this.exec_date = exec_date;
	}

	@Column(name = "req_instn_id")
	public String getReq_instn_id() {
		return req_instn_id;
	}

	public void setReq_instn_id(String req_instn_id) {
		this.req_instn_id = req_instn_id;
	}

	@Column(name = "req_device_id")
	public String getReq_device_id() {
		return req_device_id;
	}

	public void setReq_device_id(String req_device_id) {
		this.req_device_id = req_device_id;
	}

	@Column(name = "req_user_id")
	public String getReq_user_id() {
		return req_user_id;
	}

	public void setReq_user_id(String req_user_id) {
		this.req_user_id = req_user_id;
	}

	@Column(name = "data_01")
	public String getData_01() {
		return data_01;
	}

	public void setData_01(String data_01) {
		this.data_01 = data_01;
	}

	@Column(name = "data_02")
	public String getData_02() {
		return data_02;
	}

	public void setData_02(String data_02) {
		this.data_02 = data_02;
	}

	@Column(name = "data_03")
	public String getData_03() {
		return data_03;
	}

	public void setData_03(String data_03) {
		this.data_03 = data_03;
	}

	@Column(name = "data_04")
	public String getData_04() {
		return data_04;
	}

	public void setData_04(String data_04) {
		this.data_04 = data_04;
	}

	@Column(name = "data_05")
	public String getData_05() {
		return data_05;
	}

	public void setData_05(String data_05) {
		this.data_05 = data_05;
	}

	@Column(name = "data_06")
	public String getData_06() {
		return data_06;
	}

	public void setData_06(String data_06) {
		this.data_06 = data_06;
	}

	@Column(name = "data_07")
	public String getData_07() {
		return data_07;
	}

	public void setData_07(String data_07) {
		this.data_07 = data_07;
	}

	@Column(name = "data_08")
	public String getData_08() {
		return data_08;
	}

	public void setData_08(String data_08) {
		this.data_08 = data_08;
	}

	@Column(name = "data_09")
	public String getData_09() {
		return data_09;
	}

	public void setData_09(String data_09) {
		this.data_09 = data_09;
	}

	@Column(name = "data_10")
	public String getData_10() {
		return data_10;
	}

	public void setData_10(String data_10) {
		this.data_10 = data_10;
	}

	@Column(name = "cb_url")
	public String getCb_url() {
		return cb_url;
	}

	public void setCb_url(String cb_url) {
		this.cb_url = cb_url;
	}

	@Column(name = "remarks")
	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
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

	@Column(name = "tot_rec_cnt")
	public Integer getTot_rec_cnt() {
		return tot_rec_cnt;
	}

	public void setTot_rec_cnt(Integer tot_rec_cnt) {
		this.tot_rec_cnt = tot_rec_cnt;
	}

	@Column(name = "pending_processing")
	public Integer getPending_processing() {
		return pending_processing;
	}

	public void setPending_processing(Integer pending_processing) {
		this.pending_processing = pending_processing;
	}

	@Column(name = "succ_rec_cnt")
	public Integer getSucc_rec_cnt() {
		return succ_rec_cnt;
	}

	public void setSucc_rec_cnt(Integer succ_rec_cnt) {
		this.succ_rec_cnt = succ_rec_cnt;
	}

	@Column(name = "failed_rec_cnt")
	public Integer getFailed_rec_cnt() {
		return failed_rec_cnt;
	}

	public void setFailed_rec_cnt(Integer failed_rec_cnt) {
		this.failed_rec_cnt = failed_rec_cnt;
	}

	@Column(name = "session_id")
	public String getSession_id() {
		return session_id;
	}

	public void setSession_id(String session_id) {
		this.session_id = session_id;
	}

	@Column(name = "call_back_action")
	public String getCall_back_action() {
		return call_back_action;
	}

	public void setCall_back_action(String call_back_action) {
		this.call_back_action = call_back_action;
	}

}
