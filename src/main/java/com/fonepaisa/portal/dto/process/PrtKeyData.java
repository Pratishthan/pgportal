package com.fonepaisa.portal.dto.process;

public class PrtKeyData {

	private String batch_id;
	private String srl_num;
	private String payment_reference;
	private String payment_short_code;
	private String response_code;
	private String response_msg; 
	private Character status;
	public PrtKeyData() {
		batch_id = "";
		srl_num = "";
		payment_reference = "";
		payment_short_code = "";
		response_code = "";
		response_msg = "";
	}
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	public String getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getResponse_code() {
		return response_code;
	}
	public void setResponse_code(String response_code) {
		this.response_code = response_code;
	}
	public String getPayment_short_code() {
		return payment_short_code;
	}
	public void setPayment_short_code(String payment_short_code) {
		this.payment_short_code = payment_short_code;
	}
	public String getResponse_msg() {
		return response_msg;
	}
	public void setResponse_msg(String response_msg) {
		this.response_msg = response_msg;
	}
	public Character getStatus() {
		return status;
	}
	public void setStatus(Character status) {
		this.status = status;
	}
	@Override
	public String toString() {
		return "PrtKeyData [batch_id=" + batch_id + ", srl_num=" + srl_num + ", payment_reference=" + payment_reference
				+ ", response_code=" + response_code + ", payment_short_code=" + payment_short_code + ", response_msg="
				+ response_msg + ", status=" + status + "]";
	}
	
	
	
}
