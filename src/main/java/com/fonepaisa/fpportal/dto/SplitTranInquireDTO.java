package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("SplitTranInquire")
public class SplitTranInquireDTO implements HeaderFilterInterface {
	private String ver;
	private String msg_ver;
	private String token;
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String payment_reference;
	private String resp_msg;
	private String resp_code;
	private String merchant_id;
	private ArrayList<String> merchant_id_list;
	private String start_date;
	private String end_date;
	private boolean exclude_merchant;
	
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	private ArrayList<SplitTran> tran_list;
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
	public ArrayList<String> getMerchant_id_list() {
		return merchant_id_list;
	}
	public void setMerchant_id_list(ArrayList<String> merchant_id_list) {
		this.merchant_id_list = merchant_id_list;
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
	public ArrayList<SplitTran> getTran_list() {
		return tran_list;
	}
	public void setTran_list(ArrayList<SplitTran> tran_list) {
		this.tran_list = tran_list;
	}
	
	public Boolean getExclude_merchant() {
		return exclude_merchant;
	}
	public void setExclude_merchant(Boolean exclude_merchant) {
		this.exclude_merchant = exclude_merchant;
	}
	@Override
	public String toString() {
		return "SplitTranInquireDTO [ver=" + ver + ", msg_ver=" + msg_ver
				+ ", token=" + token + ", instn_id=" + instn_id + ", user_id="
				+ user_id + ", fmt_user_id=" + fmt_user_id
				+ ", payment_reference=" + payment_reference + ", resp_msg="
				+ resp_msg + ", resp_code=" + resp_code + ", merchant_id="
				+ merchant_id + ", merchant_id_list=" + merchant_id_list
				+ ", start_date=" + start_date + ", end_date=" + end_date
				+ ", tran_list=" + tran_list + "]";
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
		SplitTranInquireDTO process = (SplitTranInquireDTO)dto;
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
