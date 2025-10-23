package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;

import org.json.simple.JSONObject;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class BankReferenceDetailsObj extends BatchProcessRecordDTO{

	public String fp_utr_num;
	public String bank_utr_num;
	public BigDecimal tran_amt;
	public String status;
	public String err_code;
	public String err_msg;
	public String final_status;
	public JSONObject bpi_orig_rec;
	public JSONObject epif_orig_rec;
	public String orig_urn;
	public BankReferenceDetailsObj() {
		super();
		this.fp_utr_num="";
		this.tran_amt=new BigDecimal(0.0);
		this.bank_utr_num="";
		this.status="";
		this.err_code="";
		this.err_msg="";
		this.final_status = "";
		this.orig_urn="";
		this.bpi_orig_rec = new JSONObject();
		this.epif_orig_rec = new JSONObject();
	}

	
	public String getFp_utr_num() {
		return fp_utr_num;
	}
	public void setFp_utr_num(String fp_utr_num) {
		this.fp_utr_num = fp_utr_num;
	}
	public String getBank_utr_num() {
		return bank_utr_num;
	}
	public void setBank_utr_num(String bank_utr_num) {
		this.bank_utr_num = bank_utr_num;
	}
	public BigDecimal getTran_amt() {
		return tran_amt;
	}
	public void setTran_amt(BigDecimal tran_amt) {
		this.tran_amt = tran_amt;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getErr_code() {
		return err_code;
	}
	public void setErr_code(String err_code) {
		this.err_code = err_code;
	}
	public String getErr_msg() {
		return err_msg;
	}
	public void setErr_msg(String err_msg) {
		this.err_msg = err_msg;
	}
	public String getFinal_status() {
		return final_status;
	}
	public void setFinal_status(String final_status) {
		this.final_status = final_status;
	}
	public String getOrig_urn() {
		return orig_urn;
	}
	public void setOrig_urn(String orig_urn) {
		this.orig_urn = orig_urn;
	}
	public JSONObject getBpi_orig_rec() {
		return bpi_orig_rec;
	}
	public void setBpi_orig_rec(JSONObject bpi_orig_rec) {
		this.bpi_orig_rec = bpi_orig_rec;
	}
	public JSONObject getEpif_orig_rec() {
		return epif_orig_rec;
	}
	public void setEpif_orig_rec(JSONObject epif_orig_rec) {
		this.epif_orig_rec = epif_orig_rec;
	}
	
	
}
