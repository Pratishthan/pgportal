package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("BulkTDRCalcDTO")
public class BulkTDRCalcDTO implements HeaderFilterInterface {

	private String instn_id;
	private String id;
	private String user_id;
	private String fmt_user_id;
	private String device_id;
	private String device_type;
	private String token;
	private String fileLoc;
    private String respCode;
	private String respMsg;
    private ArrayList<payout_detail_inq_upload> calc_list;
    private String msg_hash;
    
	
	public String getFileLoc() {
		return fileLoc;
	}
	public void setFileLoc(String fileLoc) {
		this.fileLoc = fileLoc;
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
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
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
	public ArrayList<payout_detail_inq_upload> getCalc_list() {
		return calc_list;
	}
	public void setCalc_list(ArrayList<payout_detail_inq_upload> calc_list) {
		this.calc_list = calc_list;
	}
	public String getMsg_hash() {
		return msg_hash;
	}
	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
	}
	@Override
	public String toString() {
		return "BulkTDRCalcDTO [instn_id=" + instn_id + ", id=" + id
				+ ", user_id=" + user_id + ", fmt_user_id=" + fmt_user_id
				+ ", device_id=" + device_id + ", device_type=" + device_type
				+ ", token=" + token + ", fileLoc=" + fileLoc + ", respCode="
				+ respCode + ", respMsg=" + respMsg + ", calc_list="
				+ calc_list + ", msg_hash=" + msg_hash + "]";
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
			BulkTDRCalcDTO process = (BulkTDRCalcDTO)dto;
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
