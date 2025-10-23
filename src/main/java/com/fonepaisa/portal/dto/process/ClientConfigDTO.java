package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.ProcessDTO;

public class ClientConfigDTO extends ProcessDTO {
	private String app_type;
	private String content;
	public ClientConfigDTO(){
		super();
		this.setApp_type("");
		this.setContent("");
	}
	public String getApp_type() {
		return app_type;
	}
	public void setApp_type(String app_type) {
		this.app_type = app_type;
	}
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
}
