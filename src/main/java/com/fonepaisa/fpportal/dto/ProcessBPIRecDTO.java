package com.fonepaisa.fpportal.dto;


import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("ProcessBPIRecDTO")
public class ProcessBPIRecDTO extends CommonDTO implements HeaderFilterInterface {
	private String urn;
	private Character req_type;
	private Double amount;
	private Character cr_dr;
	private Double adj_amount;
	private String bank_acct_id;
	private Character tran_type;
	private String remarks;
	private String merch_name;
	private MerchPayoutList bpiRecAdded;
	private String bene_name;
	private String bene_no;
	private String bene_ifsc;
	private String bene_code;
	
	public String getUrn() {
		return urn;
	}

	public void setUrn(String urn) {
		this.urn = urn;
	}

	public Character getReq_type() {
		return req_type;
	}

	public void setReq_type(Character req_type) {
		this.req_type = req_type;
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public Character getCr_dr() {
		return cr_dr;
	}

	public void setCr_dr(Character cr_dr) {
		this.cr_dr = cr_dr;
	}

	public Double getAdj_amount() {
		return adj_amount;
	}

	public void setAdj_amount(Double adj_amount) {
		this.adj_amount = adj_amount;
	}

	public String getBank_acct_id() {
		return bank_acct_id;
	}

	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}

	public Character getTran_type() {
		return tran_type;
	}

	public void setTran_type(Character tran_type) {
		this.tran_type = tran_type;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getMerch_name() {
		return merch_name;
	}

	public void setMerch_name(String merch_name) {
		this.merch_name = merch_name;
	}

	public MerchPayoutList getBpiRecAdded() {
		return bpiRecAdded;
	}

	public void setBpiRecAdded(MerchPayoutList bpiRecAdded) {
		this.bpiRecAdded = bpiRecAdded;
	}

	public String getBene_name() {
		return bene_name;
	}

	public void setBene_name(String bene_name) {
		this.bene_name = bene_name;
	}

	public String getBene_no() {
		return bene_no;
	}

	public void setBene_no(String bene_no) {
		this.bene_no = bene_no;
	}

	public String getBene_ifsc() {
		return bene_ifsc;
	}

	public void setBene_ifsc(String bene_ifsc) {
		this.bene_ifsc = bene_ifsc;
	}

	public String getBene_code() {
		return bene_code;
	}

	public void setBene_code(String bene_code) {
		this.bene_code = bene_code;
	}

	@Override
	public String toString() {
		return "ProcessBPIRecDTO ["+super.toString()+"urn=" + urn + ", req_type=" + req_type + ", amount=" + amount + ", cr_dr=" + cr_dr
				+ ", adj_amount=" + adj_amount + ", bank_acct_id=" + bank_acct_id + ", tran_type=" + tran_type
				+ ", remarks=" + remarks + ", merch_name=" + merch_name + ", bpiRecAdded=" + bpiRecAdded
				+ ", bene_name=" + bene_name + ", bene_no=" + bene_no + ", bene_ifsc=" + bene_ifsc + ", bene_code="
				+ bene_code + "]";
	}

	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		ProcessBPIRecDTO process = (ProcessBPIRecDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			switch(cookies[i].getName()) {
			case "user_id" :
				process.setUser_id(cookies[i].getValue());
				break;
			case "instn_id" :
				process.setInstn_id(cookies[i].getValue());
				break;
			case "token" :
				process.setToken(cookies[i].getValue());
				break;
			case "fmt_user_id" :
				process.setFmt_user_id(cookies[i].getValue());
				break;
			default:
				;
			}
		}
		return process;
	}

	@Override
	public boolean validateHeader(HttpServletRequest request) throws PortalException {
		// TODO Auto-generated method stub
		return false;
	}

}
