package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("dashboardTxnDTO")
public class DashboardTranDTO implements HeaderFilterInterface {
	private String userId;
	private String instnId;
	private String token;
	private String class_type;
	private ArrayList<ArrayList<DashboardTxnDTO>> trans;
	private ArrayList<TxnData> txn_data;
	private String respCode;
	private String respMsg;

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
	
	public String getClass_type() {
		return class_type;
	}
	public void setClass_type(String class_type) {
		this.class_type = class_type;
	}
	public ArrayList<ArrayList<DashboardTxnDTO>> getTrans() {
		return trans;
	}
	public void setTrans(ArrayList<ArrayList<DashboardTxnDTO>> trans) {
		this.trans = trans;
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
	public ArrayList<TxnData> getTxn_data() {
		return txn_data;
	}
	public void setTxn_data(ArrayList<TxnData> txn_data) {
		this.txn_data = txn_data;
	}
	@Override
	public String toString() {
		return "DashboardTranDTO [userId=" + userId + ", instnId=" + instnId
				+ ", token=" + token + ", class_type=" + class_type
				+ ", trans=" + trans + ", txn_data=" + txn_data + ", respCode="
				+ respCode + ", respMsg=" + respMsg + "]";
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
		DashboardTranDTO process = (DashboardTranDTO)dto;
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