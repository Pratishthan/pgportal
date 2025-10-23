package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("reversePaymentsDTO")
public class ReversePaymentsDTO implements HeaderFilterInterface {
	private String deviceType="";
	private String userId="";
	private String instnId="";
	private String token="";
	private String supId="";
	private String password="";
	private ArrayList<ArrayList<String>> successArr; 
	private String respCode="";
	private String respMsg="";
	private ArrayList<InquirePayeeListDTO> payeeList;
	private String reversal_type="";
	private double revd_amount;
	private double rev_amount;
	private String auth_type_1 = "";
	private String auth_detail_1="";
	private String auth_type_2_req = "Y";
	private String auth_type_2 = "";
	private String auth_detail_2="";
	private String address_type="";
	private String address="";
	private String payee_dtls_reqd = "Y";
	private String req_instn_id = "";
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
	
	public String getSupId() {
		return supId;
	}
	public void setSupId(String supId) {
		this.supId = supId;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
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
	public ArrayList<InquirePayeeListDTO> getPayeeList() {
		return payeeList;
	}
	public void setPayeeList(ArrayList<InquirePayeeListDTO> payeeList) {
		this.payeeList = payeeList;
	}
	public String getReversal_type() {
		return reversal_type;
	}
	public void setReversal_type(String reversal_type) {
		this.reversal_type = reversal_type;
	}
	public Double getRevd_amount() {
		return revd_amount;
	}
	public void setRevd_amount(Double revd_amount) {
		this.revd_amount = revd_amount;
	}
	
	public double getRev_amount() {
		return rev_amount;
	}
	public void setRev_amount(double rev_amount) {
		this.rev_amount = rev_amount;
	}
	public String getAuth_type_1() {
		return auth_type_1;
	}
	public void setAuth_type_1(String auth_type_1) {
		this.auth_type_1 = auth_type_1;
	}
	public String getAuth_detail_1() {
		return auth_detail_1;
	}
	public void setAuth_detail_1(String auth_detail_1) {
		this.auth_detail_1 = auth_detail_1;
	}
	public String getAuth_type_2_req() {
		return auth_type_2_req;
	}
	public void setAuth_type_2_req(String auth_type_2_req) {
		this.auth_type_2_req = auth_type_2_req;
	}
	public String getAuth_type_2() {
		return auth_type_2;
	}
	public void setAuth_type_2(String auth_type_2) {
		this.auth_type_2 = auth_type_2;
	}
	
	public String getAuth_detail_2() {
		return auth_detail_2;
	}
	public void setAuth_detail_2(String auth_detail_2) {
		this.auth_detail_2 = auth_detail_2;
	}
	public String getAddress_type() {
		return address_type;
	}
	public void setAddress_type(String address_type) {
		this.address_type = address_type;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getPayee_dtls_reqd() {
		return payee_dtls_reqd;
	}
	public void setPayee_dtls_reqd(String payee_dtls_reqd) {
		this.payee_dtls_reqd = payee_dtls_reqd;
	}
	public String getReq_instn_id() {
		return req_instn_id;
	}
	public void setReq_instn_id(String req_instn_id) {
		this.req_instn_id = req_instn_id;
	}
	@Override
	public String toString() {
		return "ReversePaymentsDTO [deviceType=" + deviceType + ", userId=" + userId + ", instnId=" + instnId
				+ ", token=" + token + ", supId=" + supId + ", password=" + password + ", successArr=" + successArr
				+ ", respCode=" + respCode + ", respMsg=" + respMsg + ", payeeList=" + payeeList + ", reversal_type="
				+ reversal_type + ", revd_amount=" + revd_amount + ", rev_amount=" + rev_amount + ", auth_type_1="
				+ auth_type_1 + ", auth_detail_1=" + auth_detail_1 + ", auth_type_2_req=" + auth_type_2_req
				+ ", auth_type_2=" + auth_type_2 + ", auth_detail_2=" + auth_detail_2 + ", address_type=" + address_type
				+ ", address=" + address + ", payee_dtls_reqd=" + payee_dtls_reqd + ", req_instn_id=" + req_instn_id
				+ "]";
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
		ReversePaymentsDTO process = (ReversePaymentsDTO)dto;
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