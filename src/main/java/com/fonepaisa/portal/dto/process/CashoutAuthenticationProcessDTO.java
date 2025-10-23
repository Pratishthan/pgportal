package com.fonepaisa.portal.dto.process;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.dto.ProcessDTO;

public class CashoutAuthenticationProcessDTO extends ProcessDTO {

	private String batch_id;
	private String fp_utr_num;
	private String otp;
	@JsonIgnore
	private String debit_done;
	private String process_started;
	public CashoutAuthenticationProcessDTO(){
		super();
		batch_id= "";
		otp = "";
		fp_utr_num = "";
		debit_done = Constants.NO;
		process_started = Constants.NO;
	}

	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	public String getOtp() {
		return otp;
	}
	public void setOtp(String otp) {
		this.otp = otp;
	}
	public String getFp_utr_num() {
		return fp_utr_num;
	}
	public void setFp_utr_num(String fp_utr_num) {
		this.fp_utr_num = fp_utr_num;
	}
	public String getDebit_done() {
		return debit_done;
	}
	public void setDebit_done(String debit_done) {
		this.debit_done = debit_done;
	}
	public String getProcess_started() {
		return process_started;
	}
	public void setProcess_started(String process_started) {
		this.process_started = process_started;
	}

	
}
