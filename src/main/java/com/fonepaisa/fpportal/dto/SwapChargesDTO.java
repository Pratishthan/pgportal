package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("swapChargesDTO")
public class SwapChargesDTO implements HeaderFilterInterface{

	private String instnId;
	private String token;
	private String userId;
	private String merch_id;
	private String fromTypeCharge;
	private String toTypeCharge;
	private String respCode;
	private String respMsg;
	private String form_id;
	private String convRatioIndicator;
	public String getConvRatioIndicator() {
		return convRatioIndicator;
	}
	public void setConvRatioIndicator(String convRatioIndicator) {
		this.convRatioIndicator = convRatioIndicator;
	}

	public String getForm_id() {
		return form_id;
	}

	public void setForm_id(String form_id) {
		this.form_id = form_id;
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

	public String getFromTypeCharge() {
		return fromTypeCharge;
	}

	public void setFromTypeCharge(String fromTypeCharge) {
		this.fromTypeCharge = fromTypeCharge;
	}

	public String getToTypeCharge() {
		return toTypeCharge;
	}

	public void setToTypeCharge(String toTypeCharge) {
		this.toTypeCharge = toTypeCharge;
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
		return "SwapChargesDTO [instnId=" + instnId + ", token=" + token + ", userId=" + userId + ", merch_id="
				+ merch_id + ", fromTypeCharge=" + fromTypeCharge + ", toTypeCharge=" + toTypeCharge + ", respCode="
				+ respCode + ", respMsg=" + respMsg + ", form_id=" + form_id + ", convRatioIndicator="
				+ convRatioIndicator + "]";
	}

	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		SwapChargesDTO process = (SwapChargesDTO)dto;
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
