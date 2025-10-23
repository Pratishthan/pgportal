package com.fonepaisa.fpportal.dto;

import java.io.Serializable;

import org.springframework.web.multipart.MultipartHttpServletRequest;



public class CollectPayeeDetDTO implements Serializable {

	private static final long serialVersionUID = -2712359833686317521L;
	private String address_type;
	private String address;
	private String amt;
	private String addnl_info;
	
	public String getAddress_type() {
		return address_type;
	}
	public void setAddress_type(String address_type) {
		this.address_type = address_type;
	}
	public String getAmt() {
		return amt;
	}
	public void setAmt(String amt) {
		this.amt = amt;
	}
	public String getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}
	@Override
	public String toString() {
		return "CollectPayeeDetDTO [address_type=" + address_type
				+ ", Address=" + address + ", amt=" + amt + ", addnl_info="
				+ addnl_info + "]";
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	
}
