package com.fonepaisa.portal.dto.process;


import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.inquiry.UserInboxData;

public class UserInboxHandlerDTO extends FileMaintenanceDTO{
	private String ibx_seq_no;
	private Character ref_type;
	private String ref_num;
	private String subject;
	private Character user_type;
	private String group_id;
	private Character status; 
	private UserInboxData inbox_data;
	private String merchant_id;
	private String fetch_user_id;

	public UserInboxHandlerDTO(){
		super();
		ibx_seq_no = "";
		ref_num = "";
		subject = "";
		group_id = "";
		inbox_data = new UserInboxData();
		merchant_id = "";
		fetch_user_id = "";
	}
	
	public String getIbx_seq_no() {
		return ibx_seq_no;
	}
	public void setIbx_seq_no(String ibx_seq_no) {
		this.ibx_seq_no = ibx_seq_no;
	}
	public Character getRef_type() {
		return ref_type;
	}
	public void setRef_type(Character ref_type) {
		this.ref_type = ref_type;
	}
	public String getRef_num() {
		return ref_num;
	}
	public void setRef_num(String ref_num) {
		this.ref_num = ref_num;
	}
	public String getSubject() {
		return subject;
	}
	public void setSubject(String subject) {
		this.subject = subject;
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
	public Character getStatus() {
		return status;
	}
	public void setStatus(Character status) {
		this.status = status;
	}
	public UserInboxData getInbox_data() {
		return inbox_data;
	}
	public void setInbox_data(UserInboxData inbox_data) {
		this.inbox_data = inbox_data;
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