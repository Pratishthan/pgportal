package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("FetchPendingSchoolReqDTO")
public class FetchPendingSchoolReqDTO implements HeaderFilterInterface {
	private String merchant_id;
	private String user_id;
	private String fmt_user_id;
	private String device_type;
	private String device_id;
	private String token;
	private String sign_msg;
	private ArrayList<PendFeeList> pend_list;
	private String admission_no;
	private String name;
	private String guardian_phone_no;
    private String respCode;
	private String respMsg;
	
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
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
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getSign_msg() {
		return sign_msg;
	}
	public void setSign_msg(String sign_msg) {
		this.sign_msg = sign_msg;
	}
	public ArrayList<PendFeeList> getPend_list() {
		return pend_list;
	}
	public void setPend_list(ArrayList<PendFeeList> pend_list) {
		this.pend_list = pend_list;
	}
	public String getAdmission_no() {
		return admission_no;
	}
	public void setAdmission_no(String admission_no) {
		this.admission_no = admission_no;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getGuardian_phone_no() {
		return guardian_phone_no;
	}
	public void setGuardian_phone_no(String guardian_phone_no) {
		this.guardian_phone_no = guardian_phone_no;
	}
	public String getRespCode() {
		return respCode;
	}
	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}
	public String getRespMsg() {
		return respMsg;
	}
	public void setRespMsg(String respMsg) {
		this.respMsg = respMsg;
	}
	@Override
	public String toString() {
		return "FetchPendingSchoolReqDTO [merchant_id=" + merchant_id
				+ ", user_id=" + user_id + ", fmt_user_id=" + fmt_user_id
				+ ", device_type=" + device_type + ", device_id=" + device_id
				+ ", token=" + token + ", sign_msg=" + sign_msg
				+ ", pend_list=" + pend_list + ", admission_no=" + admission_no
				+ ", name=" + name + ", guardian_phone_no=" + guardian_phone_no
				+ ", respCode=" + respCode + ", respMsg=" + respMsg + "]";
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
		FetchPendingSchoolReqDTO process = (FetchPendingSchoolReqDTO)dto;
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
				process.fmt_user_id = cookies[i].getValue();
				break;
			default:
				;
			}
		}
		return process;
	}
	
}
