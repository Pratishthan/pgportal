package com.fonepaisa.portal.dto.process.invoice;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class PartyVO extends BatchProcessRecordDTO  {
	
	private String name;
	private String mobile_no;
	private String email;
	private String address_line1;
	private String address_line2;
	private String city;
	private String state_code;
	private String pin_code;
	private String country_code;
	private String gst_no;
	private String pan_card;
	private String acct_no;
	private String ifsc_code;
	private String acc_name;
	private String virt_acct_id;
	private String upi_addr;
	private String instn_id;
	private String id;
	private String type;
	private String party_code;
	private String srl_num;
	public PartyVO() {
		name="";
		mobile_no="";
		email="";
		address_line1="";
		address_line2="";
		city="";
		state_code="";
		pin_code="";
		country_code="";
		gst_no="";
		pan_card="";
		acct_no="";
		ifsc_code="";
		acc_name="";
		virt_acct_id="";
		upi_addr="";
		instn_id="";
		id="";
		type="";
		party_code = "";
		srl_num = "";
	}

	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMobile_no() {
		return mobile_no;
	}

	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getAddress_line1() {
		return address_line1;
	}

	public void setAddress_line1(String address_line1) {
		this.address_line1 = address_line1;
	}

	public String getAddress_line2() {
		return address_line2;
	}

	public void setAddress_line2(String address_line2) {
		this.address_line2 = address_line2;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getState_code() {
		return state_code;
	}

	public void setState_code(String state_code) {
		this.state_code = state_code;
	}

	public String getPin_code() {
		return pin_code;
	}

	public void setPin_code(String pin_code) {
		this.pin_code = pin_code;
	}

	public String getCountry_code() {
		return country_code;
	}

	public void setCountry_code(String country_code) {
		this.country_code = country_code;
	}

	public String getGst_no() {
		return gst_no;
	}

	public void setGst_no(String gst_no) {
		this.gst_no = gst_no;
	}

	public String getPan_card() {
		return pan_card;
	}


	public void setPan_card(String pan_card) {
		this.pan_card = pan_card;
	}


	public String getAcct_no() {
		return acct_no;
	}

	public void setAcct_no(String acct_no) {
		this.acct_no = acct_no;
	}

	public String getIfsc_code() {
		return ifsc_code;
	}

	public void setIfsc_code(String ifsc_code) {
		this.ifsc_code = ifsc_code;
	}

	public String getAcc_name() {
		return acc_name;
	}

	public void setAcc_name(String acc_name) {
		this.acc_name = acc_name;
	}

	public String getVirt_acct_id() {
		return virt_acct_id;
	}

	public void setVirt_acct_id(String virt_acct_id) {
		this.virt_acct_id = virt_acct_id;
	}

	public String getUpi_addr() {
		return upi_addr;
	}

	public void setUpi_addr(String upi_addr) {
		this.upi_addr = upi_addr;
	}

	public String getInstn_id() {
		return instn_id;
	}

	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getParty_code() {
		return party_code;
	}

	public void setParty_code(String party_code) {
		this.party_code = party_code;
	}

	public String getSrl_num() {
		return srl_num;
	}

	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	
	
}
