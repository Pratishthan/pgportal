package com.fonepaisa.portal.dto;

import javax.persistence.Transient;

import org.springframework.stereotype.Component;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Component
public class BatchProcessRecordDTO {
	
	@Transient
	private String resp_code;
	@Transient
	private String resp_msg;
	@Transient
	private Character _status_flg;
	
	public BatchProcessRecordDTO(){
		resp_code="";
		resp_msg="";
	}
	
	public String getResp_msg() {
		return resp_msg;
	}
	public void setResp_msg(String resp_msg) {
		this.resp_msg = resp_msg;
	}
	public String getResp_code() {
		return resp_code;
	}
	public void setResp_code(String resp_code) {
		this.resp_code = resp_code;
	}

	public Character get_status_flg() {
		return _status_flg;
	}

	public void set_status_flg(Character status_flg) {
		this._status_flg = status_flg;
	}

	
}
