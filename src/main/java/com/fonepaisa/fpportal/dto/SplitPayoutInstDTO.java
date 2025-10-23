package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("SplitPayoutInstDTO")
public class SplitPayoutInstDTO implements HeaderFilterInterface {
	
	private String merchant_id ;
	private String id ;
	private String payment_ref ;
	private String invoice_Id ;
	private ArrayList<SplitInstructionsList> instr_list;
	private String sign_msg ;
	private String token ;
	private String user_id ;
	private String device_id ;
	private String resp_code ;
	private String resp_msg ;
	
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getPayment_ref() {
		return payment_ref;
	}
	public void setPayment_ref(String payment_ref) {
		this.payment_ref = payment_ref;
	}
	public String getInvoice_Id() {
		return invoice_Id;
	}
	public void setInvoice_Id(String invoice_Id) {
		this.invoice_Id = invoice_Id;
	}
	public ArrayList<SplitInstructionsList> getInstr_list() {
		return instr_list;
	}
	public void setInstr_list(ArrayList<SplitInstructionsList> instr_list) {
		this.instr_list = instr_list;
	}
	public String getSign_msg() {
		return sign_msg;
	}
	public void setSign_msg(String sign_msg) {
		this.sign_msg = sign_msg;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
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
		return "SplitPayoutInstDTO [merchant_id=" + merchant_id + ", id=" + id
				+ ", payment_ref=" + payment_ref + ", invoice_Id=" + invoice_Id
				+ ", instr_list=" + instr_list + ", sign_msg=" + sign_msg
				+ ", token=" + token + ", user_id=" + user_id + ", device_id="
				+ device_id + ", resp_code=" + resp_code + ", resp_msg="
				+ resp_msg + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return true;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		SplitPayoutInstDTO process = (SplitPayoutInstDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.user_id = cookies[i].getValue();
				break;
			case "instn_id" :
				process.merchant_id = cookies[i].getValue();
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
