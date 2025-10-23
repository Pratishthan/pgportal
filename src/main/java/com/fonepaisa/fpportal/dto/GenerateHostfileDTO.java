package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("generateHostFileDTO")
public class GenerateHostfileDTO implements HeaderFilterInterface {
	private String msg_hash;
	private String instn_id;
	private String user_id;
	private String token;
	private String fmt_user_id;
	private String device_id;
	private String hash_input;
	private String event_id;
	private String bank_acct_id;
	private String host_msg_type;
	private String from_date;
	private String to_date;
	private String incl_urn_list;
	private String excl_urn_list;
	private String payment_reference;
	private String response_code;
	private String response_display_message;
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
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
	}
	public String getHash_input() {
		return hash_input;
	}
	public void setHash_input(String hash_input) {
		this.hash_input = hash_input;
	}
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}
	public String getHost_msg_type() {
		return host_msg_type;
	}
	public void setHost_msg_type(String host_msg_type) {
		this.host_msg_type = host_msg_type;
	}
	public String getFrom_date() {
		return from_date;
	}
	public void setFrom_date(String from_date) {
		this.from_date = from_date;
	}
	public String getTo_date() {
		return to_date;
	}
	public void setTo_date(String to_date) {
		this.to_date = to_date;
	}
	public String getIncl_urn_list() {
		return incl_urn_list;
	}
	public void setIncl_urn_list(String incl_urn_list) {
		this.incl_urn_list = incl_urn_list;
	}
	public String getExcl_urn_list() {
		return excl_urn_list;
	}
	public void setExcl_urn_list(String excl_urn_list) {
		this.excl_urn_list = excl_urn_list;
	}
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getResponse_code() {
		return response_code;
	}
	public void setResponse_code(String response_code) {
		this.response_code = response_code;
	}
	public String getResponse_display_message() {
		return response_display_message;
	}
	public void setResponse_display_message(String response_display_message) {
		this.response_display_message = response_display_message;
	}
	@Override
	public String toString() {
		return "GenerateHostfileDTO [msg_hash=" + msg_hash + ", instn_id="
				+ instn_id + ", user_id=" + user_id + ", token=" + token
				+ ", fmt_user_id=" + fmt_user_id + ", device_id=" + device_id
				+ ", hash_input=" + hash_input + ", event_id=" + event_id
				+ ", bank_acct_id=" + bank_acct_id + ", host_msg_type="
				+ host_msg_type + ", from_date=" + from_date + ", to_date="
				+ to_date + ", incl_urn_list=" + incl_urn_list
				+ ", excl_urn_list=" + excl_urn_list + ", payment_reference="
				+ payment_reference + ", response_code=" + response_code
				+ ", response_display_message=" + response_display_message
				+ "]";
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
		GenerateHostfileDTO process = (GenerateHostfileDTO)dto;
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
				process.fmt_user_id = cookies[i].getValue();
				break;
			default:
				;
			}
		}
		return process;
	}
	
}