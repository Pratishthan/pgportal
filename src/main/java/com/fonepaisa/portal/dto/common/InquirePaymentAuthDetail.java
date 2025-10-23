package com.fonepaisa.portal.dto.common;


public class InquirePaymentAuthDetail {
	private String address_type;
	private String address;
	private String card_holder_name;
	private double amt;
	private String card_number;
	private String card_info;
	
	public InquirePaymentAuthDetail(){
		address_type="";
		address="";
		card_holder_name="";
		setAmt(0.0);
		card_number="";
		card_info="";
	}
	public String getAddress_type() {
		return address_type;
	}
	public void setAddress_type(String address_type) {
		this.address_type = address_type;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getCard_holder_name() {
		return card_holder_name;
	}
	public void setCard_holder_name(String card_holder_name) {
		this.card_holder_name = card_holder_name;
	}
	public double getAmt() {
		return amt;
	}
	public void setAmt(double amt) {
		this.amt = amt;
	}
	
	public String getCard_number() {
		return card_number;
	}
	public void setCard_number(String card_number) {
		this.card_number = card_number;
	}

	
	public String getCard_info() {
		return card_info;
	}
	public void setCard_info(String brand) {
		this.card_info = brand;
	}
	
}
