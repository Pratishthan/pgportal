package com.fonepaisa.portal.common.invoice;

public class AgentDetailsVO {
	private String instn_id;
	private String id;
	private String fmt_id;
	private String first_name;
	private String last_name;
	private String mobile_num;
	private String email;
	private String access_level;
	private String disable_flg;
	private String udf_role;
	private String role;
	
	public AgentDetailsVO() {
		instn_id = "";
		id = "";
		fmt_id = "";
		first_name ="";
		last_name ="";
		mobile_num = "";
		email = "";
		access_level = "";
		disable_flg ="";
		udf_role = "";
		role ="";
	}

	public String getInstn_id() {
		return instn_id;
	}

	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getFmt_id() {
		return fmt_id;
	}

	public void setFmt_id(String fmt_id) {
		this.fmt_id = fmt_id;
	}

	public String getFirst_name() {
		return first_name;
	}

	public void setFirst_name(String first_name) {
		this.first_name = first_name;
	}

	public String getLast_name() {
		return last_name;
	}

	public void setLast_name(String last_name) {
		this.last_name = last_name;
	}

	public String getMobile_num() {
		return mobile_num;
	}

	public void setMobile_num(String mobile_num) {
		this.mobile_num = mobile_num;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getAccess_level() {
		return access_level;
	}

	public void setAccess_level(String access_level) {
		this.access_level = access_level;
	}

	public String getDisable_flg() {
		return disable_flg;
	}

	public void setDisable_flg(String disable_flg) {
		this.disable_flg = disable_flg;
	}

	public String getUdf_role() {
		return udf_role;
	}

	public void setUdf_role(String udf_role) {
		this.udf_role = udf_role;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}
	

}
