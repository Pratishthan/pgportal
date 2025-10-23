package com.fonepaisa.fpportal.dto;

import java.io.Serializable;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("WalletTransferDTO")
public class WalletTransferDTO implements Serializable, HeaderFilterInterface {
	/**
	 * 
	 */
	private static final long serialVersionUID = -7974778006503000432L;
	private String ver;
	private String msg_type;
	private String token;
	private String date;
	private String time;
	private String msg_hash;
	private String instn_id;
	private String user_id;
	private String remarks;
	private double total_amt;
	private String device_type;
	private String device_id;
	private List<PayeeDetailDTO> payee_list;
	private List<PayerDetailDTO> payer_list;
	private String ref_num;
	private String fp_ref_num;
	private String resp_code;
	private String resp_msg;
	private String req_instn_id;

	
	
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

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public double getTotal_amt() {
		return total_amt;
	}

	public void setTotal_amt(double total_amt) {
		this.total_amt = total_amt;
	}

	public List<PayeeDetailDTO> getPayee_list() {
		return payee_list;
	}

	public void setPayee_list(List<PayeeDetailDTO> payee_list) {
		this.payee_list = payee_list;
	}

	public List<PayerDetailDTO> getPayer_list() {
		return payer_list;
	}

	public void setPayer_list(List<PayerDetailDTO> payer_list) {
		this.payer_list = payer_list;
	}

	public String getRef_num() {
		return ref_num;
	}

	public void setRef_num(String ref_num) {
		this.ref_num = ref_num;
	}

	public String getFp_ref_num() {
		return fp_ref_num;
	}

	public void setFp_ref_num(String fp_ref_num) {
		this.fp_ref_num = fp_ref_num;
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

	public String getMsg_type() {
		return msg_type;
	}

	public void setMsg_type(String msg_type) {
		this.msg_type = msg_type;
	}

	public String getVer() {
		return ver;
	}

	public void setVer(String ver) {
		this.ver = ver;
	}

	public String getReq_instn_id() {
		return req_instn_id;
	}

	public void setReq_instn_id(String req_instn_id) {
		this.req_instn_id = req_instn_id;
	}

	@Override
	public String toString() {
		return "WalletTransferDTO [ver=" + ver + ", msg_type=" + msg_type
				+ ", token=" + token + ", date=" + date + ", time=" + time
				+ ", msg_hash=" + msg_hash + ", instn_id=" + instn_id
				+ ", user_id=" + user_id + ", remarks=" + remarks
				+ ", total_amt=" + total_amt + ", device_type=" + device_type
				+ ", device_id=" + device_id + ", payee_list=" + payee_list
				+ ", payer_list=" + payer_list + ", ref_num=" + ref_num
				+ ", fp_ref_num=" + fp_ref_num + ", resp_code=" + resp_code
				+ ", resp_msg=" + resp_msg + "]";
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
		WalletTransferDTO process = (WalletTransferDTO)dto;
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
