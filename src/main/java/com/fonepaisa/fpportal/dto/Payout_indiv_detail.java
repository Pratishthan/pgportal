package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("pauoutIndivDetailDTO")
public class Payout_indiv_detail implements HeaderFilterInterface {
	private String sign;
	private String id;
	private String payout_start_date;
	private String payout_end_date;
	private String msg_hash;
	private String instn_id;
	private String device_type;
	private String device_id;
	private String fmt_user_id;
	private String user_id;
	private String token;
	private String merchant_id;
	private String utr_num;
	private String response_code;
	private String response_message;
	private ArrayList<String> merchant_list;
	private ArrayList<Payout_indvidualdetail_list> tran_list;
	private ArrayList<Transaction_detail_list> tran_detail_list;
	private char type; 
	public char getType() {
		return type;
	}
	public void setType(char type) {
		this.type = type;
	}
	public ArrayList<Transaction_detail_list> getTran_detail_list() {
		return tran_detail_list;
	}
	public void setTran_detail_list(
			ArrayList<Transaction_detail_list> tran_detail_list) {
		this.tran_detail_list = tran_detail_list;
	}
	
	public ArrayList<String> getMerchant_list() {
		return merchant_list;
	}
	public void setMerchant_list(ArrayList<String> merchant_list) {
		this.merchant_list = merchant_list;
	}
	public String getSign() {
		return sign;
	}
	public void setSign(String sign) {
		this.sign = sign;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	
	public String getPayout_start_date() {
		return payout_start_date;
	}
	public void setPayout_start_date(String payout_start_date) {
		this.payout_start_date = payout_start_date;
	}
	public String getPayout_end_date() {
		return payout_end_date;
	}
	public void setPayout_end_date(String payout_end_date) {
		this.payout_end_date = payout_end_date;
	}
	public String getUtr_num() {
		return utr_num;
	}
	public void setUtr_num(String utr_num) {
		this.utr_num = utr_num;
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
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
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
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public ArrayList<Payout_indvidualdetail_list> getTran_list() {
		return tran_list;
	}
	public void setTran_list(ArrayList<Payout_indvidualdetail_list> tran_list) {
		this.tran_list = tran_list;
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
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		// TODO Auto-generated method stub
		return false;
	}
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	
	@Override
	public String toString() {
		return "Payout_indiv_detail [sign=" + sign + ", id=" + id
				+ ", payout_start_date=" + payout_start_date
				+ ", payout_end_date=" + payout_end_date + ", msg_hash="
				+ msg_hash + ", instn_id=" + instn_id + ", device_type="
				+ device_type + ", device_id=" + device_id + ", fmt_user_id="
				+ fmt_user_id + ", user_id=" + user_id + ", token=" + token
				+ ", merchant_id=" + merchant_id + ", utr_num=" + utr_num
				+ ", tran_list=" + tran_list + ", tran_detail_list="
				+ tran_detail_list + ", response_code=" + response_code
				+ ", response_message=" + response_message + ", merchant_list="
				+ merchant_list + "]";
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		Payout_indiv_detail process = (Payout_indiv_detail)dto;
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
