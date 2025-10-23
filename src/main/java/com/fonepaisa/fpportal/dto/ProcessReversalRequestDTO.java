package com.fonepaisa.fpportal.dto;
import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.dto.process.ReversalList;
import com.fonepaisa.portal.exception.PortalException;

@Service("ProcessReversalRequestDTO")
public class ProcessReversalRequestDTO implements HeaderFilterInterface{
	private String ver;
	private String user_id;
	private String fmt_user_id;
	private String instn_id;
	private String token;
	private String resp_code;
	private String resp_msg;
	private String MTI;
	private long stan;
	private String RRN;
	private String merchant_id;
	private String action;
	private String rev_pay_ref;
	private ArrayList<ReversalList> rev_pro_list;
	public ArrayList<ReversalList> getRev_pro_list() {
		return rev_pro_list;
	}

	public void setRev_pro_list(ArrayList<ReversalList> rev_pro_list) {
		this.rev_pro_list = rev_pro_list;
	}

	public String getVer() {
		return ver;
	}

	public void setVer(String ver) {
		this.ver = ver;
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

	public String getInstn_id() {
		return instn_id;
	}

	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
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

	public String getMTI() {
		return MTI;
	}

	public void setMTI(String mTI) {
		MTI = mTI;
	}

	public long getStan() {
		return stan;
	}

	public void setStan(long stan) {
		this.stan = stan;
	}

	public String getRRN() {
		return RRN;
	}

	public void setRRN(String rRN) {
		RRN = rRN;
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public String getRev_pay_ref() {
		return rev_pay_ref;
	}

	public void setRev_pay_ref(String rev_pay_ref) {
		this.rev_pay_ref = rev_pay_ref;
	}

	

	@Override
	public String toString() {
		return "ProcessReversalRequestDTO [ver=" + ver + ", user_id=" + user_id
				+ ", fmt_user_id=" + fmt_user_id + ", instn_id=" + instn_id
				+ ", token=" + token + ", resp_code=" + resp_code
				+ ", resp_msg=" + resp_msg + ", MTI=" + MTI + ", stan=" + stan
				+ ", RRN=" + RRN + ", merchant_id=" + merchant_id + ", action="
				+ action + ", rev_pay_ref=" + rev_pay_ref + ", rev_pro_list="
				+ rev_pro_list + "]";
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
		ProcessReversalRequestDTO process = (ProcessReversalRequestDTO)dto;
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
