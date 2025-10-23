package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("mercahntDetailsDTO")
public class MerchantDetailsDTO implements HeaderFilterInterface {
	private String msgVer="";
	private String msgOriginator="";
	private String msgType="";
	private String date="";
	private String time="";
	private String stan="";
	private String rrn="";
	private String deviceId="";
	private String fmtUserId="";
	private String userId="";
	private String instnId="";
	private String token="";
	private String txnType="";
	private String merchantName="";
	private ArrayList<MerchantStoreList> storeList;
	private String address1;
	private String address2;
	private String city;
	private String country;
	private String state;
	private String pinCode;
	private String respCode="";
	private String respMsg="";
	private String convFee;
	private String subVent;
	private Character split_instr_enabled;
	private Character confirm_id_reqd;
	private Boolean disabled =false;
	
	public Character getSplit_instr_enabled() {
		return split_instr_enabled;
	}
	public void setSplit_instr_enabled(Character split_instr_enabled) {
		this.split_instr_enabled = split_instr_enabled;
	}
	public String getConvFee() {
		return convFee;
	}
	public void setConvFee(String convFee) {
		this.convFee = convFee;
	}
	public String getSubVent() {
		return subVent;
	}
	public void setSubVent(String subVent) {
		this.subVent = subVent;
	}
	public String getMsgVer() {
		return msgVer;
	}
	public void setMsgVer(String msgVer) {
		this.msgVer = msgVer;
	}
	public String getMsgOriginator() {
		return msgOriginator;
	}
	public void setMsgOriginator(String msgOriginator) {
		this.msgOriginator = msgOriginator;
	}
	public String getMsgType() {
		return msgType;
	}
	public void setMsgType(String msgType) {
		this.msgType = msgType;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public String getTime() {
		return time;
	}
	public void setTime(String time) {
		this.time = time;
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
	public String getDeviceId() {
		return deviceId;
	}
	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}
	public String getFmtUserId() {
		return fmtUserId;
	}
	public void setFmtUserId(String fmtUserId) {
		this.fmtUserId = fmtUserId;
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
	public String getTxnType() {
		return txnType;
	}
	public void setTxnType(String txnType) {
		this.txnType = txnType;
	}
	public String getMerchantName() {
		return merchantName;
	}
	public void setMerchantName(String merchantName) {
		this.merchantName = merchantName;
	}
	public ArrayList<MerchantStoreList> getStoreList() {
		return storeList;
	}
	public void setStoreList(ArrayList<MerchantStoreList> storeList) {
		this.storeList = storeList;
	}
	public String getAddress1() {
		return address1;
	}
	public void setAddress1(String address1) {
		this.address1 = address1;
	}
	public String getAddress2() {
		return address2;
	}
	public void setAddress2(String address2) {
		this.address2 = address2;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public String getPinCode() {
		return pinCode;
	}
	public void setPinCode(String pinCode) {
		this.pinCode = pinCode;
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
	
	public Character getConfirm_id_reqd() {
		return confirm_id_reqd;
	}
	public void setConfirm_id_reqd(Character confirm_id_reqd) {
		this.confirm_id_reqd = confirm_id_reqd;
	}
	public Boolean getDisabled() {
		return disabled;
	}
	public void setDisabled(Boolean disabled) {
		this.disabled = disabled;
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
		MerchantDetailsDTO process = (MerchantDetailsDTO)dto;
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
				process.fmtUserId = cookies[i].getValue();
				break;
			default:
				;
			}
		}
		return process;
	}
}