package com.fonepaisa.portal.dto.process;


import com.fonepaisa.portal.dto.ProcessDTO;

public class ReportDownloadDTO extends ProcessDTO {
	private String user_ibx_seq;
	private Character user_type;
	private String group_id;
	private String file_path;
	private String file_type;
	private String merchant_id;
	private String fetch_user_id;

	public ReportDownloadDTO(){
		super();
		user_ibx_seq ="";
		file_path = "";
		file_type ="";
		group_id ="";
		merchant_id = "";
		fetch_user_id = "";
	}

	public String getUser_ibx_seq() {
		return user_ibx_seq;
	}

	public void setUser_ibx_seq(String user_ibx_seq) {
		this.user_ibx_seq = user_ibx_seq;
	}

	public String getFile_path() {
		return file_path;
	}

	public void setFile_path(String file_path) {
		this.file_path = file_path;
	}

	public Character getUser_type() {
		return user_type;
	}

	public void setUser_type(Character user_type) {
		this.user_type = user_type;
	}

	public String getGroup_id() {
		return group_id;
	}

	public void setGroup_id(String group_id) {
		this.group_id = group_id;
	}

	public String getFile_type() {
		return file_type;
	}

	public void setFile_type(String file_type) {
		this.file_type = file_type;
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public String getFetch_user_id() {
		return fetch_user_id;
	}

	public void setFetch_user_id(String fetch_user_id) {
		this.fetch_user_id = fetch_user_id;
	}

}
