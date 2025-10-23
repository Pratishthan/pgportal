package com.fonepaisa.portal.dto;

public class BatchRequestLogDTO extends CommonRequestDTO {
	private String session_id;
	private String batch_id;
	public BatchRequestLogDTO(){
		this.session_id="";
		this.batch_id="";
	}

	public String getSession_id() {
		return session_id;
	}

	public void setSession_id(String session_id) {
		this.session_id = session_id;
	}

	public String getBatch_id() {
		return batch_id;
	}

	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
}
