package com.fonepaisa.portal.dto.process;

public class ConfirmPaymentDetail {

	private String payment_type;
	private String consumer_mobile;
	private String consumer_email;
	private Double payment_amt;
	private String consumer_ref;
	
	public ConfirmPaymentDetail() {
		payment_type = "";
		consumer_mobile = "";
		consumer_email = "";
		payment_amt = 0.0;
		consumer_ref = "";
	}
	public String getPayment_type() {
		return payment_type;
	}
	public void setPayment_type(String payment_type) {
		this.payment_type = payment_type;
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
	public Double getPayment_amt() {
		return payment_amt;
	}
	public void setPayment_amt(Double payment_amt) {
		this.payment_amt = payment_amt;
	}
	public String getConsumer_ref() {
		return consumer_ref;
	}
	public void setConsumer_ref(String consumer_ref) {
		this.consumer_ref = consumer_ref;
	}
	
	
	
}
