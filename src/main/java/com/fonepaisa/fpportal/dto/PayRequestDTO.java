package com.fonepaisa.fpportal.dto;

public class PayRequestDTO {
	private String ver;
	private String id;
	private String merchant_id;
	private String sign;
	private long valid_for_mins = -9999999990l ;  
	private String consumer_mobile;
	private String consumer_email;
	private float  amount = -9999999990f;
	private String invoice_id;
	private String resp_code;
	private String resp_msg;
	private String user_id;
	private String store_id;
	private String addnl_info;
	private String payment_url;
	private String notify;
	public String getNotify() {
		return notify;
	}
	public void setNotify(String notify) {
		this.notify = notify;
	}
	public String getPayment_url() {
		return payment_url;
	}
	public void setPayment_url(String payment_url) {
		this.payment_url = payment_url;
	}
	public String getConsumer_mobile() {
		return consumer_mobile;
	}
	public void setConsumer_mobile(String consumer_mobile) {
		this.consumer_mobile = consumer_mobile;
	}
	public String getConsumer_email() {
		return consumer_email;
	}
	public void setConsumer_email(String consumer_email) {
		this.consumer_email = consumer_email;
	}
	private String agent_email;
	private String agent_mob;
	private char status;
	private String payment_reference;
	
	public String getAgent_email() {
		return agent_email;
	}
	public void setAgent_email(String agent_email) {
		this.agent_email = agent_email;
	}
	public String getAgent_mob() {
		return agent_mob;
	}
	public void setAgent_mob(String agent_mob) {
		this.agent_mob = agent_mob;
	}
	public long getValid_for_mins() {
		return valid_for_mins;
	}
	public void setValid_for_mins(long valid_for_mins) {
		this.valid_for_mins = valid_for_mins;
	}
	public char getStatus() {
		return status;
	}
	public void setStatus(char status) {
		this.status = status;
	}
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getSign() {
		return sign;
	}
	public void setSign(String sign) {
		this.sign = sign;
	}
	public float getAmount() {
		return amount;
	}
	public void setAmount(float amount) {
		this.amount = amount;
	}
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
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
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	public String getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}
	@Override
	public String toString() {
		return "PayRequestDTO [ver=" + ver + ", id=" + id + ", merchant_id="
				+ merchant_id + ", sign=" + sign + ", valid_for_mins="
				+ valid_for_mins + ", consumer_mobile=" + consumer_mobile
				+ ", consumer_email=" + consumer_email + ", amount=" + amount
				+ ", invoice_id=" + invoice_id + ", resp_code=" + resp_code
				+ ", resp_msg=" + resp_msg + ", user_id=" + user_id
				+ ", store_id=" + store_id + ", addnl_info=" + addnl_info
				+ ", payment_url=" + payment_url + ", notify=" + notify
				+ ", agent_email=" + agent_email + ", agent_mob=" + agent_mob
				+ ", status=" + status + ", payment_reference="
				+ payment_reference + "]";
	}
	
}
