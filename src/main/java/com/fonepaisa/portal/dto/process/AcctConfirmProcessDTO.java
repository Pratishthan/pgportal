package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;
import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.ProcessDTO;
@Component
public class AcctConfirmProcessDTO extends ProcessDTO{
	private String merchant_id;
	private String request_id;
	private String acct_number;
	private String ifsc_code;
	private String acct_name;
	private String msg_type;
	private BigDecimal fee;
	public AcctConfirmProcessDTO(){
		super();
		this.merchant_id="";
		this.request_id="";
		this.acct_number="";
		this.fee=new BigDecimal(0.0);
		this.ifsc_code="";
		this.request_id="";
		this.acct_name = "";
		this.msg_type = "O";
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getRequest_id() {
		return request_id;
	}
	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}
	public String getAcct_number() {
		return acct_number;
	}
	public void setAcct_number(String acct_number) {
		this.acct_number = acct_number;
	}
	public String getIfsc_code() {
		return ifsc_code;
	}
	public void setIfsc_code(String ifsc_code) {
		this.ifsc_code = ifsc_code;
	}
	public String getAcct_name() {
		return acct_name;
	}
	public void setAcct_name(String acct_name) {
		this.acct_name = acct_name;
	}
	
	public String getMsg_type() {
		return msg_type;
	}
	public void setMsg_type(String msg_type) {
		this.msg_type = msg_type;
	}
	public BigDecimal getFee() {
		return fee;
	}
	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}
}
