package com.fonepaisa.portal.dto;


public abstract class ProcessDTO extends CommonRequestDTO {
	
	public String file_name="";
	public ProcessDTO() {
		super();
	}
	public String getFile_name() {
		return file_name;
	}
	public void setFile_name(String file_name) {
		this.file_name = file_name;
	}
	
	
}

