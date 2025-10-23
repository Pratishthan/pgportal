package com.fonepaisa.portal.common.invoice;

public class UserDetailsVO {
	private String user_instn_id;
	private String user_id;
	private String fmt_user_id;
	
	public UserDetailsVO() {
		user_instn_id = "";
		user_id = "";
		fmt_user_id = "";
	}

	public String getUser_instn_id() {
		return user_instn_id;
	}

	public void setUser_instn_id(String user_instn_id) {
		this.user_instn_id = user_instn_id;
	}

	public String getUser_id() {
		return user_id;
	}

	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}

	public String getFmt_user_id() {
		return fmt_user_id;
	}

	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
}
