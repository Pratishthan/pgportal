package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("checkSavedChargesDTO")
public class CheckSavedChargesDTO implements HeaderFilterInterface{

	private String instnId;
	private String token;
	private String userId;
	private String merch_id;
	private String formId;
	private String chargesSavedFlag;
	private String action;
	private String formType;
	private String respCode;
	private String respMsg;
	
    public String getFormId() {
		return formId;
	}
	public void setFormId(String formId) {
		this.formId = formId;
	}
    public String getInstnId() {
		return instnId;
	}

	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getMerch_id() {
		return merch_id;
	}

	public void setMerch_id(String merch_id) {
		this.merch_id = merch_id;
	}

	public String getChargesSavedFlag() {
		return chargesSavedFlag;
	}

	public void setChargesSavedFlag(String chargesSavedFlag) {
		this.chargesSavedFlag = chargesSavedFlag;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public String getFormType() {
		return formType;
	}

	public void setFormType(String formType) {
		this.formType = formType;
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
		return "CheckSavedChargesDTO [formId=" + formId + ",userId=" + userId + ", instnId=" + instnId
				+ ", token=" + token + ",   merch_id=" + merch_id
				+ ", chargesSavedFlag=" + chargesSavedFlag + ",action=" + action + ", formType=" + formType + ",respCode=" +respCode+", respMsg=" + respMsg+"]";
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
		CheckSavedChargesDTO process = (CheckSavedChargesDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.userId = cookies[i].getValue();
				break;
			case "instn_id" :
				process.instnId = cookies[i].getValue();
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
