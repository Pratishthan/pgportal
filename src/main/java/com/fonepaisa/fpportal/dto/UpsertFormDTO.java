package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("upsertFormDTO")
public class UpsertFormDTO implements HeaderFilterInterface {
	private String user_id;
	private String instn_id;
	private String token;
	private String created_for;
	private String form_id;
	private String main_object;
	private Long last_edited_at;
	private String created_for_name;
	private String verified_by;
	private String verified_flag;
	private String type;
	private int mod_count;
	private String form_type;
	private String action;
	private Character chk_form_id;
	private Boolean mul_linked_merchant_flag;
	private String respCode;
	private String respMsg;
	public Boolean getMul_linked_merchant_flag() {
		return mul_linked_merchant_flag;
	}
	public void setMul_linked_merchant_flag(Boolean mul_linked_merchant_flag) {
		this.mul_linked_merchant_flag = mul_linked_merchant_flag;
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
	public String getCreated_for() {
		return created_for;
	}
	public void setCreated_for(String created_for) {
		this.created_for = created_for;
	}
	public String getForm_id() {
		return form_id;
	}
	public void setForm_id(String form_id) {
		this.form_id = form_id;
	}
	public String getMain_object() {
		return main_object;
	}
	public void setMain_object(String main_object) {
		this.main_object = main_object;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public Long getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Long last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	public String getCreated_for_name() {
		return created_for_name;
	}
	public void setCreated_for_name(String created_for_name) {
		this.created_for_name = created_for_name;
	}
	public String getVerified_by() {
		return verified_by;
	}
	public void setVerified_by(String verified_by) {
		this.verified_by = verified_by;
	}
	public String getVerified_flag() {
		return verified_flag;
	}
	public void setVerified_flag(String verified_flag) {
		this.verified_flag = verified_flag;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getForm_type() {
		return form_type;
	}
	public void setForm_type(String form_type) {
		this.form_type = form_type;
	}
	public int getMod_count() {
		return mod_count;
	}
	public void setMod_count(int mod_count) {
		this.mod_count = mod_count;
	}
	public String getAction() {
		return action;
	}
	public void setAction(String action) {
		this.action = action;
	}
	public Character getChk_form_id() {
		return chk_form_id;
	}
	public void setChk_form_id(Character chk_form_id) {
		this.chk_form_id = chk_form_id;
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
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		// TODO Auto-generated method stub
		return false;
	}
	
	@Override
	public String toString() {
		return "UpsertFormDTO [user_id=" + user_id + ", instn_id=" + instn_id
				+ ", token=" + token + ", created_for=" + created_for
				+ ", form_id=" + form_id + ", main_object=" + main_object
				+ ", last_edited_at=" + last_edited_at + ", created_for_name="
				+ created_for_name + ", verified_by=" + verified_by
				+ ", verified_flag=" + verified_flag + ", type=" + type
				+ ", mod_count=" + mod_count + ", form_type=" + form_type
				+ ", action=" + action + ", chk_form_id=" + chk_form_id
				+ ", respCode=" + respCode + ", respMsg=" + respMsg + "]";
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		UpsertFormDTO process = (UpsertFormDTO)dto;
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