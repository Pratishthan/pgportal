package com.fonepaisa.portal.dto.process;

import java.io.Serializable;

import com.fonepaisa.portal.dto.ProcessDTO;

public class RequestReconcileDTO extends ProcessDTO implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String type;
	private String code;
	private String response;
	private String url;
	private String status;
	public RequestReconcileDTO(){
		code="";
		response="";
		url="";
		status="";
		type="";
	}
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public String getResponse() {
		return response;
	}
	public void setResponse(String response) {
		this.response = response;
	}
	public String getUrl() {
		return url;
	}
	public void setUrl(String url) {
		this.url = url;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
}
