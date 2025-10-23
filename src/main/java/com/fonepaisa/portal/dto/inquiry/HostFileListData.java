package com.fonepaisa.portal.dto.inquiry;

public class HostFileListData {

	
	private String file_created_date;
	private String file_path;
	private String file_name;
	private String urn_list;
	
	public HostFileListData() {
		super();
		this.file_created_date = "";
		this.file_path = "";
		this.file_name = "";
	}

	public String getFile_created_date() {
		return file_created_date;
	}

	public void setFile_created_date(String file_created_date) {
		this.file_created_date = file_created_date;
	}

	public String getFile_path() {
		return file_path;
	}
	public void setFile_path(String file_path) {
		this.file_path = file_path;
	}
	public String getFile_name() {
		return file_name;
	}
	public void setFile_name(String file_name) {
		this.file_name = file_name;
	}

	public String getUrn_list() {
		return urn_list;
	}

	public void setUrn_list(String urn_list) {
		this.urn_list = urn_list;
	}
	
}
