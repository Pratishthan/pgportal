package com.fonepaisa.fpportal.dto;

import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.entity.Mof;
import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("loadFormIdDTO")
public class LoadFormIdDTO implements HeaderFilterInterface {
	private String user_id;
	private String instn_id;
	private String token;
	private String form_id;
	private List<Mof> ids;
	private String main_object;
	private String formStatus;
	private int mod_count;
	private String form_type;;
	private String respCode;
	private String respMsg;
	private String type;
	private String incl_type_list;
	private String excl_type_list;
	private String operation;//insert or update
	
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
	public String getForm_id() {
		return form_id;
	}
	public void setForm_id(String form_id) {
		this.form_id = form_id;
	}
	public List<Mof> getIds() {
		return ids;
	}
	public void setIds(List<Mof> ids) {
		this.ids = ids;
	}
	public String getMain_object() {
		return main_object;
	}
	public void setMain_object(String main_object) {
		this.main_object = main_object;
	}
	public String getFormStatus() {
		return formStatus;
	}
	public void setFormStatus(String formStatus) {
		this.formStatus = formStatus;
	}
	public int getMod_count() {
		return mod_count;
	}
	public void setMod_count(int mod_count) {
		this.mod_count = mod_count;
	}
	/*@Column(name = "form_type")*/
	public String getForm_type() {
		return form_type;
	}
	public void setForm_type(String form_type) {
		this.form_type = form_type;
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
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getIncl_type_list() {
		return incl_type_list;
	}
	public void setIncl_type_list(String incl_type_list) {
		this.incl_type_list = incl_type_list;
	}
	public String getExcl_type_list() {
		return excl_type_list;
	}
	public void setExcl_type_list(String excl_type_list) {
		this.excl_type_list = excl_type_list;
	}
	public String getOperation() {
		return operation;
	}
	public void setOperation(String operation) {
		this.operation = operation;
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
		LoadFormIdDTO process = (LoadFormIdDTO)dto;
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