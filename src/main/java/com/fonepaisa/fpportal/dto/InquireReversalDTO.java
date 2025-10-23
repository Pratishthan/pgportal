package com.fonepaisa.fpportal.dto;

import java.sql.Date;
import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.db.core.ReversalRequestLog;
import com.fonepaisa.portal.exception.PortalException;
@Service("InquireReversalDTO")
public class InquireReversalDTO implements HeaderFilterInterface{
	private String ver;
	private String id;
	private String sign;
	private String invoice_id;
	private String rev_pay_ref;
	private String user_id;
	private String fmt_user_id;
	private String instn_id;
	private String token;
	private String status;
	private String resp_code;
	private String resp_msg;
	private String MTI;
	private long stan;
	private String RRN;
	private long start_date;
	private long end_date;
	private String merchant_id;
	private String orig_pay_ref;
	private ArrayList<RevTranDTO> rev_tran_list;
	private ArrayList<ReversalRequestLog> rev_list;
	public String getVer() {
		return ver;
	}

	public void setVer(String ver) {
		this.ver = ver;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getSign() {
		return sign;
	}

	public void setSign(String sign) {
		this.sign = sign;
	}

	public String getInvoice_id() {
		return invoice_id;
	}

	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}

	public String getRev_pay_ref() {
		return rev_pay_ref;
	}

	public void setRev_pay_ref(String rev_pay_ref) {
		this.rev_pay_ref = rev_pay_ref;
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

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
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

	public long getStart_date() {
		return start_date;
	}

	public void setStart_date(long start_date) {
		this.start_date = start_date;
	}

	public long getEnd_date() {
		return end_date;
	}

	public void setEnd_date(long end_date) {
		this.end_date = end_date;
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public String getOrig_pay_ref() {
		return orig_pay_ref;
	}

	public void setOrig_pay_ref(String orig_pay_ref) {
		this.orig_pay_ref = orig_pay_ref;
	}

	public ArrayList<RevTranDTO> getRev_tran_list() {
		return rev_tran_list;
	}

	public void setRev_tran_list(ArrayList<RevTranDTO> rev_tran_list) {
		this.rev_tran_list = rev_tran_list;
	}

	public ArrayList<ReversalRequestLog> getRev_list() {
		return rev_list;
	}

	public void setRev_list(ArrayList<ReversalRequestLog> rev_list) {
		this.rev_list = rev_list;
	}
	
	@Override
	public String toString() {
		return "InquireReversalDTO [ver=" + ver + ", id=" + id + ", sign="
				+ sign + ", invoice_id=" + invoice_id + ", payment_reference="
				+ rev_pay_ref + ", user_id=" + user_id + ", fmt_user_id="
				+ fmt_user_id + ", instn_id=" + instn_id + ", token=" + token
				+ ", status=" + status + ", resp_code=" + resp_code
				+ ", resp_msg=" + resp_msg + ", MTI=" + MTI + ", stan=" + stan
				+ ", RRN=" + RRN + ", start_date=" + start_date + ", end_date="
				+ end_date + ", merchant_id=" + merchant_id + ", orig_pay_ref="
				+ orig_pay_ref + ", rev_tran_list=" + rev_tran_list
				+ ", rev_list=" + rev_list + "]";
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
		InquireReversalDTO process = (InquireReversalDTO)dto;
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
