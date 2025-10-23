package com.fonepaisa.fpportal.dto;

public class ChkStatusForBPIRecsDTO {
	
	private String bank_ids;
	private String from_date;
	private String to_date;
	private String resp_code;
	private String resp_msg;
	

	public String getBank_ids() {
		return bank_ids;
	}
	public void setBank_ids(String bank_ids) {
		this.bank_ids = bank_ids;
	}
	public String getFrom_date() {
		return from_date;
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
	@Override
	public String toString() {
		return "ChkStatusForBPIRecsDTO [bank_ids=" + bank_ids + ", from_date="
				+ from_date + ", to_date=" + to_date + ", resp_code="
				+ resp_code + ", resp_msg=" + resp_msg + "]";
	}
	
	
}
