package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.ProcessDTO;

public class RetryCashoutDTO extends ProcessDTO{
	private String urn = "";
	private String partner_ref = "";
	private String bank_ref_no = "";
	private String tran_date = "";
	private String bank_err_code = "";
	private String bank_err_msg = "";
	private String status = "";
	
	
	public String getUrn() {
		return urn;
	}
	public void setUrn(String urn) {
		this.urn = urn;
	}
	public String getPartner_ref() {
		return partner_ref;
	}
	public void setPartner_ref(String partner_ref) {
		this.partner_ref = partner_ref;
	}
	public String getBank_ref_no() {
		return bank_ref_no;
	}
	public void setBank_ref_no(String bank_ref_no) {
		this.bank_ref_no = bank_ref_no;
	}
	public String getTran_date() {
		return tran_date;
	}
	public void setTran_date(String tran_date) {
		this.tran_date = tran_date;
	}
	public String getBank_err_code() {
		return bank_err_code;
	}
	public void setBank_err_code(String bank_err_code) {
		this.bank_err_code = bank_err_code;
	}
	public String getBank_err_msg() {
		return bank_err_msg;
	}
	public void setBank_err_msg(String bank_err_msg) {
		this.bank_err_msg = bank_err_msg;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	

}
