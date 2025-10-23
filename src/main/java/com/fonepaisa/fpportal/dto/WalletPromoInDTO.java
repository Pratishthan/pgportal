package com.fonepaisa.fpportal.dto;

public class WalletPromoInDTO {
	private String resp_code;
	private String resp_msg;
	private String ver;
	private String token;
	private String date;
	private String time;
	private String instn_id;
	private String user_id;
	private double promoin_amt;
	private String ref_num;
	private String initiator;
	
	private String wallet_instn_id;
	private String wallet;
	private String fp_ref_num;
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
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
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
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public double getPromoin_amt() {
		return promoin_amt;
	}
	public void setPromoin_amt(double promoin_amt) {
		this.promoin_amt = promoin_amt;
	}
	
	public String getInitiator() {
		return initiator;
	}
	public void setInitiator(String initiator) {
		this.initiator = initiator;
	}
	public String getRef_num() {
		return ref_num;
	}
	public void setRef_num(String ref_num) {
		this.ref_num = ref_num;
	}
	public String getWallet() {
		return wallet;
	}
	public void setWallet(String wallet) {
		this.wallet = wallet;
	}
	public String getWallet_instn_id() {
		return wallet_instn_id;
	}
	public void setWallet_instn_id(String wallet_instn_id) {
		this.wallet_instn_id = wallet_instn_id;
	}
	public String getFp_ref_num() {
		return fp_ref_num;
	}
	public void setFp_ref_num(String fp_ref_num) {
		this.fp_ref_num = fp_ref_num;
	}
	@Override
	public String toString() {
		return "WalletPromoInDTO [resp_code=" + resp_code + ", resp_msg="
				+ resp_msg + ", ver=" + ver + ", token=" + token + ", date="
				+ date + ", time=" + time + ", instn_id=" + instn_id
				+ ", user_id=" + user_id + ", promoin_amt=" + promoin_amt
				+ ", ref_num=" + ref_num + ", initiator=" + initiator
				+ ", wallet_instn_id=" + wallet_instn_id + ", wallet=" + wallet
				+ ", fp_ref_num=" + fp_ref_num + "]";
	}
	

}
