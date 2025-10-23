package com.fonepaisa.portal.dto;

public class ProcessRequestDTO extends CommonRequestDTO {
	private String session_id;
	private Character action;
	
	public ProcessRequestDTO(){
		this.session_id="";
	}

	public String getSession_id() {
		return session_id;
	}

	public void setSession_id(String session_id) {
		this.session_id = session_id;
	}

	public Character getAction() {
		return action;
	}

	public void setAction(Character action) {
		this.action = action;
	}
}
