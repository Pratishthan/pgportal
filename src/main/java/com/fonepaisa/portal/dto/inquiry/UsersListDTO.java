package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.process.UserDetailsObj;

public class UsersListDTO extends InquiryRequestDTO{
	private ArrayList<UserDetailsObj> users;
	private String mobile_no;
	private String req_fmt_user_id;
	private String req_instn_id;
	private String from_date;
	private String end_date;
	private String roles;
	private Integer max_records;

	public UsersListDTO() {
		super();
		users 	  	=  new ArrayList<>();
		req_fmt_user_id= "";
		req_instn_id 	= "";
		from_date 	= "";
		end_date 	= "";
		max_records = -1;
	}
	public ArrayList<UserDetailsObj> getUsers() {
		return users;
	}
	public void setUsers(ArrayList<UserDetailsObj> users) {
		this.users = users;
	}
	public String getMobile_no() {
		return mobile_no;
	}
	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}
	public String getReq_fmt_user_id() {
		return req_fmt_user_id;
	}
	public void setReq_fmt_user_id(String req_user_id) {
		this.req_fmt_user_id = req_user_id;
	}
	public String getReq_instn_id() {
		return req_instn_id;
	}
	public void setReq_instn_id(String req_instn_id) {
		this.req_instn_id = req_instn_id;
	}
	public String getFrom_date() {
		return from_date;
	}
	public void setFrom_date(String from_date) {
		this.from_date = from_date;
	}
	public String getEnd_date() {
		return end_date;
	}
	public void setEnd_date(String end_date) {
		this.end_date = end_date;
	}
	public String getRoles() {
		return roles;
	}
	public void setRoles(String roles) {
		this.roles = roles;
	}
	public Integer getMax_records() {
		return max_records;
	}
	public void setMax_records(Integer max_records) {
		this.max_records = max_records;
	}
	
	
}
