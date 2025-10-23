package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.db.merchleads.FeeMasterTable;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("FetchSchoolFeeReqDTO")
public class FetchSchoolFeeReqDTO implements HeaderFilterInterface {
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String device_id;
	private String device_type;
	private String token;
	private ArrayList<FeeMasterTable> feeData;
	private ArrayList<FeesComponentTable> feeList;
	private String pay_ref;
	private String img_url;
	private String merch_Name;
	private String merch_address;
    private String  respCode;
	private String  respMsg;
	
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
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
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
	public ArrayList<FeeMasterTable> getFeeData() {
		return feeData;
	}
	public void setFeeData(ArrayList<FeeMasterTable> feeData) {
		this.feeData = feeData;
	}
	public ArrayList<FeesComponentTable> getFeeList() {
		return feeList;
	}
	public void setFeeList(ArrayList<FeesComponentTable> feeList) {
		this.feeList = feeList;
	}
	public String getPay_ref() {
		return pay_ref;
	}
	public void setPay_ref(String pay_ref) {
		this.pay_ref = pay_ref;
	}
	public String getImg_url() {
		return img_url;
	}
	public void setImg_url(String img_url) {
		this.img_url = img_url;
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
	public String getMerch_Name() {
		return merch_Name;
	}
	public void setMerch_Name(String merch_Name) {
		this.merch_Name = merch_Name;
	}
	public String getMerch_address() {
		return merch_address;
	}
	public void setMerch_address(String merch_address) {
		this.merch_address = merch_address;
	}
	@Override
	public String toString() {
		return "FetchSchoolFeeReqDTO [instn_id=" + instn_id + ", user_id="
				+ user_id + ", fmt_user_id=" + fmt_user_id + ", device_id="
				+ device_id + ", device_type=" + device_type + ", token="
				+ token + ", feeData=" + feeData + ", feeList=" + feeList
				+ ", pay_ref=" + pay_ref + ", img_url=" + img_url
				+ ", merch_Name=" + merch_Name + ", merch_address="
				+ merch_address + ", respCode=" + respCode + ", respMsg="
				+ respMsg + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return false;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		FetchSchoolFeeReqDTO process = (FetchSchoolFeeReqDTO)dto;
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
				process.fmt_user_id = cookies[i].getValue();
				break;
			default:
				;
			}
		}
		return process;
	}

	
	
	
}
