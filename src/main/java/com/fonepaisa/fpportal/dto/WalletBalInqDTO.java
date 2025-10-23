package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("WalletBalInqDTO")
public class WalletBalInqDTO implements HeaderFilterInterface {
	private String id;
	private String ver;
	private String token;
	private String msg_hash;
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String account_id;
	private String wallet_fmt_id;
	private double acct_bal;
	private double hold_bal;
	private String bal_ind;
	private String hold_id;
	private String dormant_flg;
	private String acct_status;
	private String additional_dtl;
	private String last_tran_date;
	private String bank_acct_id;
	private String device_id;
	private String device_type;
	private String req_type;
	private String resp_code;
	private String resp_msg;
	private String req_instn_id;
	
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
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
	public String getAccount_id() {
		return account_id;
	}
	public void setAccount_id(String account_id) {
		this.account_id = account_id;
	}
	public String getWallet_fmt_id() {
		return wallet_fmt_id;
	}
	public void setWallet_fmt_id(String wallet_fmt_id) {
		this.wallet_fmt_id = wallet_fmt_id;
	}
	public double getAcct_bal() {
		return acct_bal;
	}
	public void setAcct_bal(double acct_bal) {
		this.acct_bal = acct_bal;
	}
	public double getHold_bal() {
		return hold_bal;
	}
	public void setHold_bal(double hold_bal) {
		this.hold_bal = hold_bal;
	}
	public String getBal_ind() {
		return bal_ind;
	}
	public void setBal_ind(String bal_ind) {
		this.bal_ind = bal_ind;
	}
	public String getHold_id() {
		return hold_id;
	}
	public void setHold_id(String hold_id) {
		this.hold_id = hold_id;
	}
	public String getDormant_flg() {
		return dormant_flg;
	}
	public void setDormant_flg(String dormant_flg) {
		this.dormant_flg = dormant_flg;
	}
	public String getAcct_status() {
		return acct_status;
	}
	public void setAcct_status(String acct_status) {
		this.acct_status = acct_status;
	}
	public String getAdditional_dtl() {
		return additional_dtl;
	}
	public void setAdditional_dtl(String additional_dtl) {
		this.additional_dtl = additional_dtl;
	}
	public String getLast_tran_date() {
		return last_tran_date;
	}
	public void setLast_tran_date(String last_tran_date) {
		this.last_tran_date = last_tran_date;
	}
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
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
	public String getReq_type() {
		return req_type;
	}
	public void setReq_type(String req_type) {
		this.req_type = req_type;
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
	public String getReq_instn_id() {
		return req_instn_id;
	}
	public void setReq_instn_id(String req_instn_id) {
		this.req_instn_id = req_instn_id;
	}
	@Override
	public String toString() {
		return "WalletBalInqDTO [id=" + id + ", ver=" + ver + ", token="
				+ token + ", msg_hash=" + msg_hash + ", instn_id=" + instn_id
				+ ", user_id=" + user_id + ", fmt_user_id=" + fmt_user_id
				+ ", account_id=" + account_id + ", wallet_fmt_id="
				+ wallet_fmt_id + ", acct_bal=" + acct_bal + ", hold_bal="
				+ hold_bal + ", bal_ind=" + bal_ind + ", hold_id=" + hold_id
				+ ", dormant_flg=" + dormant_flg + ", acct_status="
				+ acct_status + ", additional_dtl=" + additional_dtl
				+ ", last_tran_date=" + last_tran_date + ", bank_acct_id="
				+ bank_acct_id + ", device_id=" + device_id + ", device_type="
				+ device_type + ", resp_code=" + resp_code + ", resp_msg="
				+ resp_msg + "]";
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
		WalletBalInqDTO process = (WalletBalInqDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				if(process.user_id == null || process.user_id.trim().isEmpty() ){
					process.user_id = cookies[i].getValue();
				}
				break;
			case "instn_id" :
				if(process.instn_id == null || process.instn_id.trim().isEmpty() ){
					process.instn_id = cookies[i].getValue();
				}
				break;
			case "token" :
				if(process.token == null || process.token.trim().isEmpty() ){
					process.token = cookies[i].getValue();
				}
				break;
			case "fmt_user_id" :
				if(process.fmt_user_id == null || process.fmt_user_id.trim().isEmpty() ){
					process.fmt_user_id = cookies[i].getValue();
				}
				if(process.account_id == null || process.account_id.trim().isEmpty()){
					process.account_id = cookies[i].getValue();
				}
				break;
			default:
				;
			}
		}
		return process;
	}
	
}
