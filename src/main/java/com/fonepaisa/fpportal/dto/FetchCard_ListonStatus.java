package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

public class FetchCard_ListonStatus {
	private String instn_id;
	private String wallet_Status;
	private String req_wallet_list;
	private ArrayList<Wallets_details> walletList ;
	private String response_code;
	private String response_message;
	private String ver;
	private String token;
	private String msg_hash;
	private String user_id;
	private String device_type;
	private String device_id;
	
	
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getWallet_Status() {
		return wallet_Status;
	}
	public void setWallet_Status(String wallet_Status) {
		this.wallet_Status = wallet_Status;
	}
	public String getReq_wallet_list() {
		return req_wallet_list;
	}
	public void setReq_wallet_list(String req_wallet_list) {
		this.req_wallet_list = req_wallet_list;
	}
	public ArrayList<Wallets_details> getWalletList() {
		return walletList;
	}
	public void setWalletList(ArrayList<Wallets_details> walletList) {
		this.walletList = walletList;
	}
	public String getResponse_code() {
		return response_code;
	}
	public void setResponse_code(String response_code) {
		this.response_code = response_code;
	}
	public String getResponse_message() {
		return response_message;
	}
	public void setResponse_message(String response_message) {
		this.response_message = response_message;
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
	public String getMsg_hash() {
		return msg_hash;
	}
	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getDevice_type() {
		return device_type;
	}
	public void setDevice_type(String device_type) {
		this.device_type = device_type;
	}
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
	}
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "FetchCard_ListonStatus [instn_id=" + instn_id
				+ ", wallet_Status=" + wallet_Status + ", req_wallet_list="
				+ req_wallet_list + ", walletList=" + walletList
				+ ", response_code=" + response_code + ", response_message="
				+ response_message + ", ver=" + ver + ", token=" + token
				+ ", msg_hash=" + msg_hash + ", user_id=" + user_id
				+ ", device_type=" + device_type + ", device_id=" + device_id
				+ "]";
	}
	
	

}
