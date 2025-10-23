package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class AddUserVO extends BatchProcessRecordDTO{
	public String id;
	public String name;
	public String mobile_no;
	public String password;
	public String email;
	public String merchant_id;
	public String role;
	public String sys_role;
	public AddUserVO() {
		super();
		id = "";
		name = "";
		mobile_no = "";
		password = "";
		email = "";
		merchant_id = "";
		role = "";
		sys_role = "";
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getMobile_no() {
		return mobile_no;
	}
	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}
	public String getSys_role() {
		return sys_role;
	}
	public void setSys_role(String sys_role) {
		this.sys_role = sys_role;
	}
	
	
	
	
}
