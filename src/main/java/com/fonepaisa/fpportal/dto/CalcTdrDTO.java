package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("ProcessCalcTDRDTO")
public class CalcTdrDTO  implements HeaderFilterInterface{
	private String msg_ver;
	private String mti;
	private String stan;
	private String rrn;
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String token;
	private String device_id;
	private String hash_input;
	private String msg_hash;
	private String payout_date;
	private String incl_already_calc;
	private String merchant_list;
	private String response_code;
	private String response_message;
	
	public String getStan() {
		return stan;
	}

	public void setStan(String stan) {
		this.stan = stan;
	}

	public String getMsg_ver() {
		return msg_ver;
	}

	public void setMsg_ver(String msg_ver) {
		this.msg_ver = msg_ver;
	}

	public String getMti() {
		return mti;
	}

	public void setMti(String mti) {
		this.mti = mti;
	}

	public String getRrn() {
		return rrn;
	}

	public void setRrn(String rrn) {
		this.rrn = rrn;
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

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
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

	public String getMsg_hash() {
		return msg_hash;
	}

	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
	}

	public String getPayout_date() {
		return payout_date;
	}

	public void setPayout_date(String payout_date) {
		this.payout_date = payout_date;
	}

	public String getIncl_already_calc() {
		return incl_already_calc;
	}

	public void setIncl_already_calc(String incl_already_calc) {
		this.incl_already_calc = incl_already_calc;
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

	@Override
	public String toString() {
		return "CalcTdrDTO [msg_ver=" + msg_ver + ", mti=" + mti + ", rrn="
				+ rrn + ", instn_id=" + instn_id + ", user_id=" + user_id
				+ ", fmt_user_id=" + fmt_user_id + ", token=" + token
				+ ", device_id=" + device_id + ", hash_input=" + hash_input
				+ ", msg_hash=" + msg_hash + ", payout_date=" + payout_date
				+ ", incl_already_calc=" + incl_already_calc
				+ ", incl_merchant_list=" + getMerchant_list()
				+ ", response_code=" + response_code + ", response_message="
				+ response_message + "]";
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
		CalcTdrDTO process = (CalcTdrDTO)dto;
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

	public String getMerchant_list() {
		return merchant_list;
	}

	public void setMerchant_list(String merchant_list) {
		this.merchant_list = merchant_list;
	}
}
