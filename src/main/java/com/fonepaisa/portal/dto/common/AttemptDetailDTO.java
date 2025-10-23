package com.fonepaisa.portal.dto.common;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.common.AttemptData;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("attemptDetailDTO")
public class AttemptDetailDTO extends InquiryRequestDTO {
	private String ver;
	private String msg_ver;
	private String token;
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String reference;
	private String resp_msg;
	private String resp_code;
	private String merchant_id;
	private String merchant_name;
	private String store_id;
	private String store_name;
	private String ruser_id;
	private String txns_status;
	private ArrayList<AttemptData> attempts_data;
	
	public String getTxns_status() {
		return txns_status;
	}
	public void setTxns_status(String txns_status) {
		this.txns_status = txns_status;
	}
	public String getReference() {
		return reference;
	}
	public void setReference(String reference) {
		this.reference = reference;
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
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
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
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getResp_msg() {
		return resp_msg;
	}
	public void setResp_msg(String resp_msg) {
		this.resp_msg = resp_msg;
	}
	public String getResp_code() {
		return resp_code;
	}
	public void setResp_code(String resp_code) {
		this.resp_code = resp_code;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getMerchant_name() {
		return merchant_name;
	}
	public void setMerchant_name(String merchant_name) {
		this.merchant_name = merchant_name;
	}
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	public String getStore_name() {
		return store_name;
	}
	public void setStore_name(String store_name) {
		this.store_name = store_name;
	}
	public String getRuser_id() {
		return ruser_id;
	}
	public void setRuser_id(String ruser_id) {
		this.ruser_id = ruser_id;
	}
	
	public ArrayList<AttemptData> getAttempts_data() {
		return attempts_data;
	}
	public void setAttempts_data(ArrayList<AttemptData> attempts_data) {
		this.attempts_data = attempts_data;
	}

}
