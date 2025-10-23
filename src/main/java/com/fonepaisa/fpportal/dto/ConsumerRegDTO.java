package com.fonepaisa.fpportal.dto;


public class ConsumerRegDTO {
	private String ver;
	private String msg_type;
	private String date;
	private String time;
	private String token;
	private String msg_hash;
	private String instn_id;
	private String login_user_id;
	private String login_fmt_user_id;
	private String fmt_user_id_TBC;
	private String wallet_fmt_id_TBC;
	private String mobile_no_TBC;
	private String password_TBC;
	private String email_TBC;
	private String resp_code;
	private String resp_msg;
	
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
	}
	public String getMsg_type() {
		return msg_type;
	}
	public void setMsg_type(String msg_type) {
		this.msg_type = msg_type;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public String getTime() {
		return time;
	}
	public void setTime(String time) {
		this.time = time;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getMsg_hash() {
		return msg_hash;
	}
	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getLogin_user_id() {
		return login_user_id;
	}
	public void setLogin_user_id(String login_user_id) {
		this.login_user_id = login_user_id;
	}
	public String getLogin_fmt_user_id() {
		return login_fmt_user_id;
	}
	public void setLogin_fmt_user_id(String login_fmt_user_id) {
		this.login_fmt_user_id = login_fmt_user_id;
	}
	public String getFmt_user_id_TBC() {
		return fmt_user_id_TBC;
	}
	public void setFmt_user_id_TBC(String fmt_user_id_TBC) {
		this.fmt_user_id_TBC = fmt_user_id_TBC;
	}
	public String getWallet_fmt_id_TBC() {
		return wallet_fmt_id_TBC;
	}
	public void setWallet_fmt_id_TBC(String wallet_fmt_id_TBC) {
		this.wallet_fmt_id_TBC = wallet_fmt_id_TBC;
	}
	public String getMobile_no_TBC() {
		return mobile_no_TBC;
	}
	public void setMobile_no_TBC(String mobile_no_TBC) {
		this.mobile_no_TBC = mobile_no_TBC;
	}
	public String getPassword_TBC() {
		return password_TBC;
	}
	public void setPassword_TBC(String password_TBC) {
		this.password_TBC = password_TBC;
	}
	public String getEmail_TBC() {
		return email_TBC;
	}
	public void setEmail_TBC(String Email_TBC) {
		email_TBC = Email_TBC;
	}
	public String getResp_code() {
		return resp_code;
	}
	public void setResp_code(String resp_code) {
		this.resp_code = resp_code;
	}
	public String getResp_msg() {
		return resp_msg;
	}
	public void setResp_msg(String resp_msg) {
		this.resp_msg = resp_msg;
	}
	@Override
	public String toString() {
		return "ConsumerRegDTO [ver=" + ver + ", msg_type=" + msg_type
				+ ", date=" + date + ", time=" + time + ", token=" + token
				+ ", msg_hash=" + msg_hash + ", instn_id=" + instn_id
				+ ", login_user_id=" + login_user_id + ", login_fmt_user_id="
				+ login_fmt_user_id + ", fmt_user_id_TBC=" + fmt_user_id_TBC
				+ ", wallet_fmt_id_TBC=" + wallet_fmt_id_TBC
				+ ", mobile_no_TBC=" + mobile_no_TBC + ", password_TBC="
				+ password_TBC + ", resp_code=" + resp_code + ", resp_msg="
				+ resp_msg + "]";
	}
	

}
