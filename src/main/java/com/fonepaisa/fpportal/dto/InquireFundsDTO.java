package com.fonepaisa.fpportal.dto;

import java.math.BigDecimal;
import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("InquireFundsDTO")
public class InquireFundsDTO extends CommonDTO implements HeaderFilterInterface {
	private String from_date;
	private String to_date;
	private String event_id;
	private String status;
	private String incl_status_list;
	private String excl_status_list;
	private String request_id;
	private String acct_num;
	private String batch_id;
	ArrayList<? extends Object> tran_list;
	private String last_index;
	private String more_exists;
	private String bpi_status;
	private BigDecimal total_transfer_amount;
	private String client_reference;
	private String bank_reference;
	private String urn;
	
	
	//private ArrayList<CashoutRequest> funds_list;
	//private ArrayList<PRT> tran_list;
	
	public String getUrn() {
		return urn;
	}

	public void setUrn(String urn) {
		this.urn = urn;
	}

	public String getClient_reference() {
		return client_reference;
	}

	public void setClient_reference(String client_reference) {
		this.client_reference = client_reference;
	}

	public String getBank_reference() {
		return bank_reference;
	}

	public void setBank_reference(String bank_reference) {
		this.bank_reference = bank_reference;
	}

	public BigDecimal getTotal_transfer_amount() {
		return total_transfer_amount;
	}

	public void setTotal_transfer_amount(BigDecimal total_transfer_amount) {
		this.total_transfer_amount = total_transfer_amount;
	}

	public String getLast_index() {
		return last_index;
	}

	public void setLast_index(String last_index) {
		this.last_index = last_index;
	}

	public String getMore_exists() {
		return more_exists;
	}

	public void setMore_exists(String more_exists) {
		this.more_exists = more_exists;
	}

	public String getBpi_status() {
		return bpi_status;
	}

	public void setBpi_status(String bpi_status) {
		this.bpi_status = bpi_status;
	}

	public String getFrom_date() {
		return from_date;
	}

	public ArrayList<? extends Object> getTran_list() {
		return tran_list;
	}

	public void setTran_list(ArrayList<? extends Object> tran_list) {
		this.tran_list = tran_list;
	}

	public void setFrom_date(String from_date) {
		this.from_date = from_date;
	}

	public String getTo_date() {
		return to_date;
	}

	public void setTo_date(String to_date) {
		this.to_date = to_date;
	}

	public String getRequest_id() {
		return request_id;
	}

	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}

	public String getAcct_num() {
		return acct_num;
	}

	public void setAcct_num(String acct_num) {
		this.acct_num = acct_num;
	}


	public String getEvent_id() {
		return event_id;
	}

	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	
	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getIncl_status_list() {
		return incl_status_list;
	}

	public void setIncl_status_list(String incl_status_list) {
		this.incl_status_list = incl_status_list;
	}

	public String getExcl_status_list() {
		return excl_status_list;
	}

	public void setExcl_status_list(String excl_status_list) {
		this.excl_status_list = excl_status_list;
	}
	public String getBatch_id() {
		return batch_id;
	}

	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	

	@Override
	public String toString() {
		return super.toString()+"InquireFundsDTO [from_date=" + from_date + ", to_date="
				+ to_date + ", event_id=" + event_id + ", status=" + status
				+ ", incl_status_list=" + incl_status_list
				+ ", excl_status_list=" + excl_status_list + ", request_id="
				+ request_id + ", acct_num=" + acct_num + ", batch_id="
				+ batch_id + ", tran_list=" + tran_list + "]";
	}

	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return false;
	}

	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		InquireFundsDTO process = (InquireFundsDTO)dto;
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

}
