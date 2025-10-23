package com.fonepaisa.fpportal.dto;

public class UserDetailsFetch {
	private String user_instn_Id;         
	private String user_Id;
	private String fmt_user_id;
	private String disable_flg;
	private Long no_of_invalid_attempts;
	private String user_first_name;
	private String user_last_name;
	private String active_from_date;
	private String role;
	private String status;
	private String user_category;
	private String user_category_desc;
	private String mobile_num;
	private String udf_role;
	private String email;
	
	public String getUser_instn_Id() {
		return user_instn_Id;
	}
	public void setUser_instn_Id(String user_instn_Id) {
		this.user_instn_Id = user_instn_Id;
	}
	public String getUser_Id() {
		return user_Id;
	}
	public void setUser_Id(String user_Id) {
		this.user_Id = user_Id;
	}
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getDisable_flg() {
		return disable_flg;
	}
	public void setDisable_flg(String disable_flg) {
		this.disable_flg = disable_flg;
	}
	public Long getNo_of_invalid_attempts() {
		return no_of_invalid_attempts;
	}
	public void setNo_of_invalid_attempts(Long no_of_invalid_attempts) {
		this.no_of_invalid_attempts = no_of_invalid_attempts;
	}
	public String getUser_first_name() {
		return user_first_name;
	}
	public void setUser_first_name(String user_first_name) {
		this.user_first_name = user_first_name;
	}
	public String getUser_last_name() {
		return user_last_name;
	}
	public void setUser_last_name(String user_last_name) {
		this.user_last_name = user_last_name;
	}
	public String getActive_from_date() {
		return active_from_date;
	}
	public void setActive_from_date(String active_from_date) {
		this.active_from_date = active_from_date;
	}
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getUser_category() {
		return user_category;
	}
	public void setUser_category(String user_category) {
		this.user_category = user_category;
	}
	public String getUser_category_desc() {
		return user_category_desc;
	}
	public void setUser_category_desc(String user_category_desc) {
		this.user_category_desc = user_category_desc;
	}
	public String getMobile_num() {
		return mobile_num;
	}
	public void setMobile_num(String mobile_num) {
		this.mobile_num = mobile_num;
	}
	public String getUdf_role() {
		return udf_role;
	}
	public void setUdf_role(String udf_role) {
		this.udf_role = udf_role;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	@Override
	public String toString() {
		return "UserDetailsFetch [user_instn_Id=" + user_instn_Id + ", user_Id=" + user_Id + ", fmt_user_id="
				+ fmt_user_id + ", disable_flg=" + disable_flg + ", no_of_invalid_attempts=" + no_of_invalid_attempts
				+ ", user_first_name=" + user_first_name + ", user_last_name=" + user_last_name + ", active_from_date="
				+ active_from_date + ", role=" + role + ", status=" + status + ", user_category=" + user_category
				+ ", user_category_desc=" + user_category_desc + ", mobile_num=" + mobile_num + "]";
	}
	
}
