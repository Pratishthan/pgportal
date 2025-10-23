package com.fonepaisa.portal.dto;

public abstract class  BatchProcessDTO extends CommonRequestDTO {
	private String request_id;
	private int record_count;
	private int error_count;
	private int success_count;
	public int getRecord_count() {
		return record_count;
	}
	public void setRecord_count(int record_count) {
		this.record_count = record_count;
	}
	public int getError_count() {
		return error_count;
	}
	public void setError_count(int error_count) {
		this.error_count = error_count;
	}
	public int getSuccess_count() {
		return success_count;
	}
	public void setSuccess_count(int success_count) {
		this.success_count = success_count;
	}
	public String getRequest_id() {
		return request_id;
	}
	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}
	
	
}
