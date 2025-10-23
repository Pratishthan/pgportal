package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;

import com.fonepaisa.portal.dto.ProcessDTO;

public class PaymentInquireDTO extends ProcessDTO {
	//Request parameters
	private String merchant_id;
	private String reference;
	private String payment_ref;
	
	//Response parameters
	private String resp_code;
	private String resp_msg;
	private BigDecimal total_amt;
	private String pymt_status;
	private String pymt_address;
	private String pymt_address_type;
	
	public PaymentInquireDTO() {
		super();
		merchant_id = "";
		reference = "";
		payment_ref = "";
		clearResponseFields();
	}
	
	public void clearResponseFields() {
		resp_code = "";
		resp_msg = "";
		total_amt = new BigDecimal(0);
		pymt_status = "";
		pymt_address = "";
		pymt_address_type = "";
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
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

	public String getPayment_ref() {
		return payment_ref;
	}

	public void setPayment_ref(String payment_ref) {
		this.payment_ref = payment_ref;
	}

	public BigDecimal getTotal_amt() {
		return total_amt;
	}

	public void setTotal_amt(BigDecimal total_amt) {
		this.total_amt = total_amt;
	}

	public String getPymt_status() {
		return pymt_status;
	}

	public void setPymt_status(String pymt_status) {
		this.pymt_status = pymt_status;
	}

	public String getPymt_address() {
		return pymt_address;
	}

	public void setPymt_address(String pymt_address) {
		this.pymt_address = pymt_address;
	}

	public String getPymt_address_type() {
		return pymt_address_type;
	}

	public void setPymt_address_type(String pymt_address_type) {
		this.pymt_address_type = pymt_address_type;
	}
}
