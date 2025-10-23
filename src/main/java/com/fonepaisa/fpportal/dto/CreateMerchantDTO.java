package com.fonepaisa.fpportal.dto;

import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("createMerchantDTO")
public class CreateMerchantDTO implements HeaderFilterInterface {
	private String user_id;
	private String instn_id;
	private String token;
	private JSONObject main_object;
	private JSONObject main_object_c;
	private List<String> errors;
	private List<String> success_data;
	private String form_id;
	private String form_id_c;
	private int mod_count;
	private String usersToActivate;
	private String form_type;
	private String operation;
	private String operation_c;
	private String respCode;
	private String respMsg;
	private String notify_flag ="Y";
	private String activate_user_flg="Y";
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public JSONObject getMain_object() {
		return main_object;
	}
	public void setMain_object(JSONObject main_object) {
		this.main_object = main_object;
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
	public List<String> getErrors() {
		return errors;
	}
	public void setErrors(List<String> errors) {
		this.errors = errors;
	}
	public List<String> getSuccess_data() {
		return success_data;
	}
	public void setSuccess_data(List<String> success_data) {
		this.success_data = success_data;
	}
	public String getForm_id() {
		return form_id;
	}
	public void setForm_id(String form_id) {
		this.form_id = form_id;
	}
	public int getMod_count() {
		return mod_count;
	}
	public void setMod_count(int mod_count) {
		this.mod_count = mod_count;
	}
	public String getUsersToActivate() {
		return usersToActivate;
	}
	public void setUsersToActivate(String usersToActivate) {
		this.usersToActivate = usersToActivate;
	}
	public String getForm_type() {
		return form_type;
	}
	public void setForm_type(String form_type) {
		this.form_type = form_type;
	}
	public String getOperation() {
		return operation;
	}
	public void setOperation(String operation) {
		this.operation = operation;
	}
	
	public JSONObject getMain_object_c() {
		return main_object_c;
	}
	public void setMain_object_c(JSONObject main_object_c) {
		this.main_object_c = main_object_c;
	}
	public String getForm_id_c() {
		return form_id_c;
	}
	public void setForm_id_c(String form_id_c) {
		this.form_id_c = form_id_c;
	}
	
	public String getOperation_c() {
		return operation_c;
	}
	public void setOperation_c(String operation_c) {
		this.operation_c = operation_c;
	}
	public String getNotify_flag() {
		return notify_flag;
	}
	public void setNotify_flag(String notify_flag) {
		this.notify_flag = notify_flag;
	}
	public String getActivate_user_flg() {
		return activate_user_flg;
	}
	public void setActivate_user_flg(String activate_user_flg) {
		this.activate_user_flg = activate_user_flg;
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
		CreateMerchantDTO process = (CreateMerchantDTO)dto;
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
