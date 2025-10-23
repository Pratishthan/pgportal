package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.vo.ActivateUserVO;
import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.dto.common.InquirePayList;
import com.fonepaisa.portal.exception.PortalException;

@Service("claimPaymentsDTO")
public class ClaimPaymentsDTO implements HeaderFilterInterface {
	private String deviceType="";
	private String userId="";
	private String instnId="";
	private String token="";
	private ArrayList<ArrayList<String>> successArr; 
	private String respCode="";
	private String respMsg="";
	private ArrayList<InquirePayList> payerList;
	
	public String getDeviceType() {
		return deviceType;
	}
	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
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
	public ArrayList<InquirePayList> getPayerList() {
		return payerList;
	}
	public void setPayerList(ArrayList<InquirePayList> payerList) {
		this.payerList = payerList;
	}
	
	
	public ArrayList<ArrayList<String>> getSuccessArr() {
		return successArr;
	}
	public void setSuccessArr(ArrayList<ArrayList<String>> successArr) {
		this.successArr = successArr;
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
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		ClaimPaymentsDTO process = (ClaimPaymentsDTO)dto;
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