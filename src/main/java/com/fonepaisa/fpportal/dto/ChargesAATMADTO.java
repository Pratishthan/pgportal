package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

public class ChargesAATMADTO {
	private String name;
	private String ver;
	private String msg_ver;
	private String MTI;
	private String stan;
	private String RRN;
	private String user_id;
	private String fmt_user_id;
	private String user_instn_id;
	private String device_id;
	private String instn_id;
	private String event_id;
	private String calc_src;
	private String calc_date;
	private ArrayList<Charge> charges_list;
	private String amt;
	private String msg_hash;
	private String responce_code;
	private String response_display_message;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
	}
	public String getMsg_ver() {
		return msg_ver;
	}
	public void setMsg_ver(String msg_ver) {
		this.msg_ver = msg_ver;
	}
	public String getMTI() {
		return MTI;
	}
	public void setMTI(String mTI) {
		MTI = mTI;
	}
	public String getStan() {
		return stan;
	}
	public void setStan(String stan) {
		this.stan = stan;
	}
	public String getRRN() {
		return RRN;
	}
	public void setRRN(String rRN) {
		RRN = rRN;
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
	public String getUser_instn_id() {
		return user_instn_id;
	}
	public void setUser_instn_id(String user_instn_id) {
		this.user_instn_id = user_instn_id;
	}
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	public String getCalc_src() {
		return calc_src;
	}
	public void setCalc_src(String calc_src) {
		this.calc_src = calc_src;
	}
	public String getCalc_date() {
		return calc_date;
	}
	public void setCalc_date(String calc_date) {
		this.calc_date = calc_date;
	}
	public ArrayList<Charge> getCharges_list() {
		return charges_list;
	}
	public void setCharges_list(ArrayList<Charge> charges_list) {
		this.charges_list = charges_list;
	}
	public String getAmt() {
		return amt;
	}
	public void setAmt(String amt) {
		this.amt = amt;
	}
	public String getMsg_hash() {
		return msg_hash;
	}
	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
	}
	public String getResponce_code() {
		return responce_code;
	}
	public void setResponce_code(String responce_code) {
		this.responce_code = responce_code;
	}
	public String getResponse_display_message() {
		return response_display_message;
	}
	public void setResponse_display_message(String response_display_message) {
		this.response_display_message = response_display_message;
	}
	@Override
	public String toString() {
		return "ChargesAATMADTO [name=" + name + ", ver=" + ver + ", msg_ver="
				+ msg_ver + ", MTI=" + MTI + ", stan=" + stan + ", RRN=" + RRN
				+ ", user_id=" + user_id + ", fmt_user_id=" + fmt_user_id
				+ ", user_instn_id=" + user_instn_id + ", device_id="
				+ device_id + ", instn_id=" + instn_id + ", event_id="
				+ event_id + ", calc_src=" + calc_src + ", calc_date="
				+ calc_date + ", charges_list=" + charges_list + ", amt=" + amt
				+ ", msg_hash=" + msg_hash + ", responce_code=" + responce_code
				+ ", response_display_message=" + response_display_message
				+ "]";
	}
	
}
