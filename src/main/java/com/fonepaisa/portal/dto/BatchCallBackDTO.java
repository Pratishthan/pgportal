package com.fonepaisa.portal.dto;

public class BatchCallBackDTO extends CommonRequestDTO {
	private String session_id;
	private String batch_id;
	private String callback_action;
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
	public String getCallback_action() {
		return callback_action;
	}
	public void setCallback_action(String callback_action) {
		this.callback_action = callback_action;
	}
}
