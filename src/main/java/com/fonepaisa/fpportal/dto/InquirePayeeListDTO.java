package com.fonepaisa.fpportal.dto;

import com.fonepaisa.portal.dto.common.InquirePayList;

public class InquirePayeeListDTO extends InquirePayList{
	private static final long serialVersionUID = 5851399647449890206L;
	private String resp_code;
	private String resp_msg;
	private String request_id;
	public String getResp_code() {
		return resp_code;
	}
	public void setResp_code(String resp_code) {
		this.resp_code = resp_code;
	}
	public String getResp_msg() {
		return resp_msg;
	}
	public void setResp_msg(String resp_msg) {
		this.resp_msg = resp_msg;
	}
	public String getRequest_id() {
		return request_id;
	}
	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}
	@Override
	public String toString() {
		return "InquirePayeeListDTO [resp_code=" + resp_code + ", resp_msg="
				+ resp_msg + ", request_id=" + request_id +super.toString()+"]";
	}
}
