package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("WalletTranInqDTO")
public class WalletTranInqDTO implements HeaderFilterInterface{
	private String ver;
	private String token;
	private String msg_hash;
	private String instn_id;
	private String user_id;
	private String account_id;
	private String start_date;
	private String end_date;
	private int start_list_num;
	private int end_list_num;
	private int total_rec;
	private String device_type;
	private String device_id;
	private ArrayList<?> tran_list;   // regular cases it will be TranDetailDTO else it will be TranInfoVO
	private String resp_code;
	private String resp_msg;
	private String more_exists;
	private String req_type;
	private String req_instn_id;
	private String id;
	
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
	public String getAccount_id() {
		return account_id;
	}
	public void setAccount_id(String account_id) {
		this.account_id = account_id;
	}
	public String getStart_date() {
		return start_date;
	}
	public void setStart_date(String start_date) {
		this.start_date = start_date;
	}
	public String getEnd_date() {
		return end_date;
	}
	public void setEnd_date(String end_date) {
		this.end_date = end_date;
	}
	public int getStart_list_num() {
		return start_list_num;
	}
	public void setStart_list_num(int start_list_num) {
		this.start_list_num = start_list_num;
	}
	public int getEnd_list_num() {
		return end_list_num;
	}
	public void setEnd_list_num(int end_list_num) {
		this.end_list_num = end_list_num;
	}
	public ArrayList<?> getTran_list() {
		return tran_list;
	}
	public void setTran_list(ArrayList<?> tran_list) {
		this.tran_list = tran_list;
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
	public int getTotal_rec() {
		return total_rec;
	}
	public void setTotal_rec(int total_rec) {
		this.total_rec = total_rec;
	}
	public String getMore_exists() {
		return more_exists;
	}
	public void setMore_exists(String more_exists) {
		this.more_exists = more_exists;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getReq_type() {
		return req_type;
	}
	public void setReq_type(String req_type) {
		this.req_type = req_type;
	}
	public String getReq_instn_id() {
		return req_instn_id;
	}
	public void setReq_instn_id(String req_instn_id) {
		this.req_instn_id = req_instn_id;
	}
	@Override
	public String toString() {
		return "WalletTranInqDTO [ver=" + ver + ", token=" + token + ", msg_hash=" + msg_hash + ", instn_id=" + instn_id
				+ ", user_id=" + user_id + ", account_id=" + account_id + ", start_date=" + start_date + ", end_date="
				+ end_date + ", start_list_num=" + start_list_num + ", end_list_num=" + end_list_num + ", total_rec="
				+ total_rec + ", device_type=" + device_type + ", device_id=" + device_id + ", tran_list=" + tran_list
				+ ", resp_code=" + resp_code + ", resp_msg=" + resp_msg + ", more_exists=" + more_exists + ", req_type="
				+ req_type + ", req_instn_id=" + req_instn_id + ", id=" + id + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		WalletTranInqDTO process = (WalletTranInqDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.user_id = cookies[i].getValue();
				break;
			case "instn_id" :
				process.instn_id = cookies[i].getValue();
				break;
			case "token" :
				process.token = cookies[i].getValue();
				break;
			case "fmt_user_id" :
				break;
			default:
				;
			}
		}
		return process;
	}
	
}
