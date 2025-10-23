package com.fonepaisa.portal.db.core;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "INTIMATION_EVENT_MAPPER_TABLE")
public class IEMP implements Serializable {
	private static final long serialVersionUID = 1L;
	private String bank_id;
	private String bank_acct_number;
	private String virtual_id;
	private String cr_dr_ind;
	private String event_id;
	private String instn_id;
	private String srl_num;
	private String virtual_str;
	
	@Id
	@Column(name = "BANK_ID")
	public String getBank_id() {
		return bank_id;
	}
	public void setBank_id(String bank_id) {
		this.bank_id = bank_id;
	}
	@Id
	@Column(name = "BANK_ACCT_NUMBER")
	public String getBank_acct_number() {
		return bank_acct_number;
	}
	public void setBank_acct_number(String bank_acct_number) {
		this.bank_acct_number = bank_acct_number;
	}
	@Id
	@Column(name = "VIRTUAL_ID")
	public String getVirtual_id() {
		return virtual_id;
	}
	public void setVirtual_id(String virtual_id) {
		this.virtual_id = virtual_id;
	}
	@Id
	@Column(name = "CR_DR_IND")
	public String getCr_dr_ind() {
		return cr_dr_ind;
	}
	public void setCr_dr_ind(String cr_dr_ind) {
		this.cr_dr_ind = cr_dr_ind;
	}
	@Column(name = "EVENT_ID")
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	@Column(name = "INSTN_ID")
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Id
	@Column(name = "SRL_NUM")
	public String getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	@Column(name = "VIRTUAL_STR")
	public String getVirtual_str() {
		return virtual_str;
	}
	public void setVirtual_str(String virtual_str) {
		this.virtual_str = virtual_str;
	}
}

