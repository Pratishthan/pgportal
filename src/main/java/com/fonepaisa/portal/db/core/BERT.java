package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "BERT")
public class BERT implements Serializable{
	private String batch_id;
	private String srl_num;
	private String msg_type;
	private String msg_part_01;
	private String msg_part_02;
	private String msg_part_03;
	private String msg_part_04;
	private String msg_part_05;
	private String msg_part_06;
	private String msg_part_07;
	private String msg_part_08;
	private String msg_part_09;
	private String msg_part_10;
	private String resp_code;
	private String resp_msg;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;

	@Id
	@Column(name = "batch_id")
	public String getBatch_id() {
		return batch_id;
	}

	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	
	@Id
	@Column(name = "srl_num")
	public String getSrl_num() {
		return srl_num;
	}

	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}

	@Column(name = "msg_type")
	public String getMsg_type() {
		return msg_type;
	}

	public void setMsg_type(String msg_type) {
		this.msg_type = msg_type;
	}

	@Column(name = "msg_part_01")
	public String getMsg_part_01() {
		return msg_part_01;
	}

	public void setMsg_part_01(String msg_part_01) {
		this.msg_part_01 = msg_part_01;
	}

	@Column(name = "msg_part_02")
	public String getMsg_part_02() {
		return msg_part_02;
	}

	public void setMsg_part_02(String msg_part_02) {
		this.msg_part_02 = msg_part_02;
	}

	@Column(name = "msg_part_03")
	public String getMsg_part_03() {
		return msg_part_03;
	}

	public void setMsg_part_03(String msg_part_03) {
		this.msg_part_03 = msg_part_03;
	}

	@Column(name = "msg_part_04")
	public String getMsg_part_04() {
		return msg_part_04;
	}

	public void setMsg_part_04(String msg_part_04) {
		this.msg_part_04 = msg_part_04;
	}

	@Column(name = "msg_part_05")
	public String getMsg_part_05() {
		return msg_part_05;
	}

	public void setMsg_part_05(String msg_part_05) {
		this.msg_part_05 = msg_part_05;
	}

	@Column(name = "msg_part_06")
	public String getMsg_part_06() {
		return msg_part_06;
	}

	public void setMsg_part_06(String msg_part_06) {
		this.msg_part_06 = msg_part_06;
	}

	@Column(name = "msg_part_07")
	public String getMsg_part_07() {
		return msg_part_07;
	}

	public void setMsg_part_07(String msg_part_07) {
		this.msg_part_07 = msg_part_07;
	}

	@Column(name = "msg_part_08")
	public String getMsg_part_08() {
		return msg_part_08;
	}

	public void setMsg_part_08(String msg_part_08) {
		this.msg_part_08 = msg_part_08;
	}

	@Column(name = "msg_part_09")
	public String getMsg_part_09() {
		return msg_part_09;
	}

	public void setMsg_part_09(String msg_part_09) {
		this.msg_part_09 = msg_part_09;
	}

	@Column(name = "msg_part_10")
	public String getMsg_part_10() {
		return msg_part_10;
	}

	public void setMsg_part_10(String msg_part_10) {
		this.msg_part_10 = msg_part_10;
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
