package com.fonepaisa.portal.db.core;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "APSM")
public class APSM extends TimestampFields implements Serializable{

	private static final long serialVersionUID = -964964325821448150L;
	private String epg_id; 
	private String epg_err_code; 
	private String epg_err_msg; 
	private String epg_err_sub_code; 
	private Character status_flg; 
	private Character auto_refund; 
	private Character refund_charges; 
	private Character retry_neft; 

	@Id
	@Column(name = "epg_id")
	public String getEpg_id() {
		return epg_id;
	}
	public void setEpg_id(String epg_id) {
		this.epg_id = epg_id;
	}
	@Id
	@Column(name = "epg_err_code")
	public String getEpg_err_code() {
		return epg_err_code;
	}
	public void setEpg_err_code(String epg_err_code) {
		this.epg_err_code = epg_err_code;
	}
	@Column(name = "epg_err_msg")
	public String getEpg_err_msg() {
		return epg_err_msg;
	}
	public void setEpg_err_msg(String epg_err_msg) {
		this.epg_err_msg = epg_err_msg;
	}
	@Column(name = "epg_err_sub_code")
	public String getEpg_err_sub_code() {
		return epg_err_sub_code;
	}
	public void setEpg_err_sub_code(String epg_err_sub_code) {
		this.epg_err_sub_code = epg_err_sub_code;
	}
	@Column(name = "status_flg")
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}
	@Column(name = "auto_refund")
	public Character getAuto_refund() {
		return auto_refund;
	}
	public void setAuto_refund(Character auto_refund) {
		this.auto_refund = auto_refund;
	}
	@Column(name = "refund_charges")
	public Character getRefund_charges() {
		return refund_charges;
	}
	public void setRefund_charges(Character refund_charges) {
		this.refund_charges = refund_charges;
	}
	@Column(name = "retry_neft")
	public Character getRetry_neft() {
		return retry_neft;
	}
	public void setRetry_neft(Character retry_neft) {
		this.retry_neft = retry_neft;
	}
	

	
}
