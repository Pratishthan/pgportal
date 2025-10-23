package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("ProcessOtpDTO")
public class ProcessOtpDTO  implements HeaderFilterInterface {
	private String id;
	private String instn_id;
	private String user_id;
	private String token;
	private String msg_hash;
	private String device_id;
	private String device_type;
	private String fmt_user_id;
	private String msg_ver;
	private String mti;
	private String stan;
	private String rrn;
	private String txn_type;
	private String entity_type;
	private String field_1;
	private String field_2;
	private String field_3;
	private String field_4;
	private String field_5;
	private String template_id;
	private String addnl_notif_data;
	private String otp;
	private String hotp_key;
	private String notif_instn_id;
	private String notif_fmt_user_id;
	private String resp_code;
	private String resp_msg;
	private String validation_ctx;
	private String req_type;
	private Double amount;
	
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
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getMsg_hash() {
		return msg_hash;
	}
	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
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
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getMsg_ver() {
		return msg_ver;
	}
	public void setMsg_ver(String msg_ver) {
		this.msg_ver = msg_ver;
	}
	public String getMti() {
		return mti;
	}
	public void setMti(String mti) {
		this.mti = mti;
	}
	public String getStan() {
		return stan;
	}
	public void setStan(String stan) {
		this.stan = stan;
	}
	public String getRrn() {
		return rrn;
	}
	public void setRrn(String rrn) {
		this.rrn = rrn;
	}
	public String getTxn_type() {
		return txn_type;
	}
	public void setTxn_type(String txn_type) {
		this.txn_type = txn_type;
	}
	public String getEntity_type() {
		return entity_type;
	}
	public void setEntity_type(String entity_type) {
		this.entity_type = entity_type;
	}
	public String getField_1() {
		return field_1;
	}
	public void setField_1(String field_1) {
		this.field_1 = field_1;
	}
	public String getField_2() {
		return field_2;
	}
	public void setField_2(String field_2) {
		this.field_2 = field_2;
	}
	public String getField_3() {
		return field_3;
	}
	public void setField_3(String field_3) {
		this.field_3 = field_3;
	}
	public String getField_4() {
		return field_4;
	}
	public void setField_4(String field_4) {
		this.field_4 = field_4;
	}
	public String getField_5() {
		return field_5;
	}
	public void setField_5(String field_5) {
		this.field_5 = field_5;
	}
	public String getTemplate_id() {
		return template_id;
	}
	public void setTemplate_id(String template_id) {
		this.template_id = template_id;
	}
	public String getAddnl_notif_data() {
		return addnl_notif_data;
	}
	public void setAddnl_notif_data(String addnl_notif_data) {
		this.addnl_notif_data = addnl_notif_data;
	}
	public String getOtp() {
		return otp;
	}
	public void setOtp(String otp) {
		this.otp = otp;
	}
	public String getHotp_key() {
		return hotp_key;
	}
	public void setHotp_key(String hotp_key) {
		this.hotp_key = hotp_key;
	}
	public String getNotif_instn_id() {
		return notif_instn_id;
	}
	public void setNotif_instn_id(String notif_instn_id) {
		this.notif_instn_id = notif_instn_id;
	}
	public String getNotif_fmt_user_id() {
		return notif_fmt_user_id;
	}
	public void setNotif_fmt_user_id(String notif_fmt_user_id) {
		this.notif_fmt_user_id = notif_fmt_user_id;
	}
	public String getResp_code() {
		return resp_code;
	}
	public void setResp_code(String resp_code) {
		this.resp_code = resp_code;
	}
	public String getResp_msg() {
		return resp_msg;
	}
	public void setResp_msg(String resp_msg) {
		this.resp_msg = resp_msg;
	}
	public String getValidation_ctx() {
		return validation_ctx;
	}
	public void setValidation_ctx(String validation_ctx) {
		this.validation_ctx = validation_ctx;
	}
	public String getReq_type() {
		return req_type;
	}
	public void setReq_type(String req_type) {
		this.req_type = req_type;
	}
	public Double getAmount() {
		return amount;
	}
	public void setAmount(Double amount) {
		this.amount = amount;
	}
	@Override
	public String toString() {
		return "ProcessOtpDTO [id=" + id + ", instn_id=" + instn_id + ", user_id=" + user_id + ", token=" + token
				+ ", msg_hash=" + msg_hash + ", device_id=" + device_id + ", device_type=" + device_type
				+ ", fmt_user_id=" + fmt_user_id + ", msg_ver=" + msg_ver + ", mti=" + mti + ", stan=" + stan + ", rrn="
				+ rrn + ", txn_type=" + txn_type + ", entity_type=" + entity_type + ", field_1=" + field_1
				+ ", field_2=" + field_2 + ", field_3=" + field_3 + ", field_4=" + field_4 + ", field_5=" + field_5
				+ ", template_id=" + template_id + ", addnl_notif_data=" + addnl_notif_data + ", otp=" + otp
				+ ", hotp_key=" + hotp_key + ", notif_instn_id=" + notif_instn_id + ", notif_fmt_user_id="
				+ notif_fmt_user_id + ", resp_code=" + resp_code + ", resp_msg=" + resp_msg + "]";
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
			ProcessOtpDTO process = (ProcessOtpDTO)dto;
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
