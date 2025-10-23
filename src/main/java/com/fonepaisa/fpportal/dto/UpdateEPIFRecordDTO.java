package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("UpdateEPIFRecordDTO")
public class UpdateEPIFRecordDTO implements HeaderFilterInterface {
	private String merchantId;
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String device_type;
	private String token;
	private ArrayList<EPIFRecordUpdateList> update_data;
	private int total_records=0;
	private int added_records=0;
	private int updated_records=0;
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
	
	public ArrayList<EPIFRecordUpdateList> getUpdate_data() {
		return update_data;
	}
	public void setUpdate_data(ArrayList<EPIFRecordUpdateList> update_data) {
		this.update_data = update_data;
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
	public int getTotal_records() {
		return total_records;
	}
	public void setTotal_records(int total_records) {
		this.total_records = total_records;
	}
	public int getAdded_records() {
		return added_records;
	}
	public void setAdded_records(int added_records) {
		this.added_records = added_records;
	}
	public int getUpdated_records() {
		return updated_records;
	}
	public void setUpdated_records(int updated_records) {
		this.updated_records = updated_records;
	}
	@Override
	public String toString() {
		return "UpdateEPIFRecordDTO [merchantId=" + merchantId + ", instn_id="
				+ instn_id + ", user_id=" + user_id + ", fmt_user_id="
				+ fmt_user_id + ", device_type=" + device_type + ", token="
				+ token + ", update_data=" + update_data + ", total_records="
				+ total_records + ", added_records=" + added_records
				+ ", updated_records=" + updated_records + ", respCode="
				+ respCode + ", respMsg=" + respMsg + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return false;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		UpdateEPIFRecordDTO process = (UpdateEPIFRecordDTO)dto;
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
