package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("UpdatePendFeeReqdto")
public class UpdatePendFeeReqdto implements HeaderFilterInterface {
	private String merchantId;
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String device_type;
	private String token;
	private String ser_no;
	private Double fees;
	private String exp_date;
	private Character late_Fee_Appl;
	private String over_due_date;
    private String respCode;
	private String respMsg;

	public String getMerchantId() {
		return merchantId;
	}
	public void setMerchantId(String merchantId) {
		this.merchantId = merchantId;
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
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getSer_no() {
		return ser_no;
	}
	public void setSer_no(String ser_no) {
		this.ser_no = ser_no;
	}
	public Double getFees() {
		return fees;
	}
	public void setFees(Double fees) {
		this.fees = fees;
	}
	public String getExp_date() {
		return exp_date;
	}
	public void setExp_date(String exp_date) {
		this.exp_date = exp_date;
	}
	public Character getLate_Fee_Appl() {
		return late_Fee_Appl;
	}
	public void setLate_Fee_Appl(Character late_Fee_Appl) {
		this.late_Fee_Appl = late_Fee_Appl;
	}
	public String getOver_due_date() {
		return over_due_date;
	}
	public void setOver_due_date(String over_due_date) {
		this.over_due_date = over_due_date;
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
		return "UpdatePendFeeReqdto [merchantId=" + merchantId + ", instn_id="
				+ instn_id + ", user_id=" + user_id + ", fmt_user_id="
				+ fmt_user_id + ", device_type=" + device_type + ", token="
				+ token + ", ser_no=" + ser_no + ", fees=" + fees
				+ ", exp_date=" + exp_date + ", late_Fee_Appl=" + late_Fee_Appl
				+ ", over_due_date=" + over_due_date + ", respCode=" + respCode
				+ ", respMsg=" + respMsg + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		// TODO Auto-generated method stub
		return true;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		UpdatePendFeeReqdto process = (UpdatePendFeeReqdto)dto;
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
