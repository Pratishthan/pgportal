package com.fonepaisa.portal.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

public abstract class InquiryRequestDTO extends CommonRequestDTO {
	private String more_exists;
	private String last_index;
	private String download_flg;
	private String download_format;
	private String download_ref;
	private String inbox_ref;
	@JsonIgnore
	private String download_subject;
	@JsonIgnore
	private String download_ref_str;
	public InquiryRequestDTO() {
		super();
		setMore_exists("");
		setLast_index("");
		setDownload_flg("N");
		setDownload_subject("Inquire");
		setDownload_ref_str("");
	}

	public String getMore_exists() {
		return more_exists;
	}
	public void setMore_exists(String more_exists) {
		this.more_exists = more_exists;
	}
	public String getLast_index() {
		return last_index;
	}
	public void setLast_index(String last_index) {
		this.last_index = last_index;
	}
	public String getDownload_flg() {
		return download_flg;
	}
	public void setDownload_flg(String download_flg) {
		this.download_flg = download_flg;
	}
	public String getDownload_format() {
		return download_format;
	}
	public void setDownload_format(String download_format) {
		this.download_format = download_format;
	}
	public String getDownload_ref() {
		return download_ref;
	}
	public void setDownload_ref(String download_ref) {
		this.download_ref = download_ref;
	}
	public String getInbox_ref() {
		return inbox_ref;
	}
	public void setInbox_ref(String inbox_ref) {
		this.inbox_ref = inbox_ref;
	}
	public String getDownload_subject() {
		return download_subject;
	}
	public void setDownload_subject(String download_subject) {
		this.download_subject = download_subject;
	}
	public String getDownload_ref_str() {
		return download_ref_str;
	}
	public void setDownload_ref_str(String download_ref_str) {
		this.download_ref_str = download_ref_str;
	}
	
}
