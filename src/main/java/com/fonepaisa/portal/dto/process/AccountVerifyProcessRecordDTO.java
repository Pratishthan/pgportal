package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
@Component
public class AccountVerifyProcessRecordDTO extends BatchProcessRecordDTO {
	private String acct_name;
	private String acct_number;
	private BigDecimal fee;
	private String ifsc_code;
	private String request_id;
	private Character status;
	@JsonIgnore
	private String srl_num;
	@JsonIgnore
	private String token;
	public AccountVerifyProcessRecordDTO() {
		super();
		this.acct_number="";
		this.fee=new BigDecimal(0.0);
		this.ifsc_code="";
		this.request_id="";
		this.srl_num="";
		this.token="";
		this.acct_name = "";
		this.status = 'F';
	}
	public String getAcct_name() {
		return acct_name;
	}
	public String getAcct_number() {
		return acct_number;
	}
	public BigDecimal getFee() {
		return fee;
	}
	public String getIfsc_code() {
		return ifsc_code;
	}
	public String getRequest_id() {
		return request_id;
	}
	public void setAcct_name(String acct_name) {
		this.acct_name = acct_name;
	}
	public void setAcct_number(String acct_number) {
		this.acct_number = acct_number;
	}
	public void setFee(BigDecimal fee_amount) {
		this.fee = fee_amount;
	}
	public void setIfsc_code(String ifsc_code) {
		this.ifsc_code = ifsc_code;
	}
	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}

	public String getSrl_num() {
		return srl_num;
	}

	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public Character getStatus() {
		return status;
	}
	public void setStatus(Character status) {
		this.status = status;
	}
	@JsonIgnore
	public Character get_status_flg() {
		return super.get_status_flg();
	}
	public void set_status_flg(Character status_flg) {
		super.set_status_flg(status_flg);
	}
}
