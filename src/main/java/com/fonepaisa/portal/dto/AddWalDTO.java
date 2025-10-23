package com.fonepaisa.portal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.portal.dto.AddWalDTO;
import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("AddWalDTO")
public class AddWalDTO implements HeaderFilterInterface {
	private String id;
	private String instn_id;
	private String user_id;
	private String token;
	private String msg_hash;
	private String device_id;
	private String device_type;
	private String fmt_user_id;
	private String wallet_inst_id;
	private String wallet_fmt_id;
	private String resp_code;
	private String resp_msg;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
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
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
	}
	public String getDevice_type() {
		return device_type;
	}
	public void setDevice_type(String device_type) {
		this.device_type = device_type;
	}
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getWallet_inst_id() {
		return wallet_inst_id;
	}
	public void setWallet_inst_id(String wallet_inst_id) {
		this.wallet_inst_id = wallet_inst_id;
	}
	public String getWallet_fmt_id() {
		return wallet_fmt_id;
	}
	public void setWallet_fmt_id(String wallet_fmt_id) {
		this.wallet_fmt_id = wallet_fmt_id;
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
		return "AddWalDTO [id=" + id + ", instn_id=" + instn_id
				+ ", user_id=" + user_id + ", token=" + token + ", msg_hash="
				+ msg_hash + ", device_id=" + device_id + ", device_type="
				+ device_type + ", fmt_user_id=" + fmt_user_id
				+ ", wallet_inst_id=" + wallet_inst_id + ", wallet_fmt_id="
				+ wallet_fmt_id + ", resp_code=" + resp_code + ", resp_msg="
				+ resp_msg + "]";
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
			AddWalDTO process = (AddWalDTO)dto;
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
