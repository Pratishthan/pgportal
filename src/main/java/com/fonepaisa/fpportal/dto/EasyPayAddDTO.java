package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("easyPayAddDTO")
public class EasyPayAddDTO implements HeaderFilterInterface {
	private String id;
	private String instn_id;
	private String user_id;
	private String device_type;
	private String token;
	private String type;
	private String form_id;
	private String description;
	private String callback_success_url;
	private String callback_failure_url;
	private String referringDomain;
	private String merch_disp_name;
	private String form_elements;
	private String final_url;
	private ArrayList<EasyPayFormListData> Form_list;
	private String	sign_msg;
    private String respCode;
	private String respMsg;
	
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
	public String getDevice_type() {
		return device_type;
	}
	public void setDevice_type(String device_type) {
		this.device_type = device_type;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getForm_id() {
		return form_id;
	}
	public void setForm_id(String form_id) {
		this.form_id = form_id;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getCallback_success_url() {
		return callback_success_url;
	}
	public void setCallback_success_url(String callback_success_url) {
		this.callback_success_url = callback_success_url;
	}
	public String getCallback_failure_url() {
		return callback_failure_url;
	}
	public void setCallback_failure_url(String callback_failure_url) {
		this.callback_failure_url = callback_failure_url;
	}
	public String getReferringDomain() {
		return referringDomain;
	}
	public void setReferringDomain(String referringDomain) {
		this.referringDomain = referringDomain;
	}
	public String getMerch_disp_name() {
		return merch_disp_name;
	}
	public void setMerch_disp_name(String merch_disp_name) {
		this.merch_disp_name = merch_disp_name;
	}
	public String getForm_elements() {
		return form_elements;
	}
	public void setForm_elements(String form_elements) {
		this.form_elements = form_elements;
	}
	public String getFinal_url() {
		return final_url;
	}
	public void setFinal_url(String final_url) {
		this.final_url = final_url;
	}
	public ArrayList<EasyPayFormListData> getForm_list() {
		return Form_list;
	}
	public void setForm_list(ArrayList<EasyPayFormListData> form_list) {
		Form_list = form_list;
	}
	public String getSign_msg() {
		return sign_msg;
	}
	public void setSign_msg(String sign_msg) {
		this.sign_msg = sign_msg;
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
		return "EasyPayAddDTO [instn_id=" + instn_id + ", user_id=" + user_id
				+ ", device_type=" + device_type + ", token=" + token
				+ ", type=" + type + ", form_id=" + form_id + ", description="
				+ description + ", callback_success_url="
				+ callback_success_url + ", callback_failure_url="
				+ callback_failure_url + ", referringDomain=" + referringDomain
				+ ", merch_disp_name=" + merch_disp_name + ", form_elements="
				+ form_elements + ", final_url=" + final_url + ", Form_list="
				+ Form_list + ", sign_msg=" + sign_msg + ", respCode="
				+ respCode + ", respMsg=" + respMsg + "]";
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
		EasyPayAddDTO process = (EasyPayAddDTO)dto;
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
