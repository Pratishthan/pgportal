package com.fonepaisa.fpportal.dto;

import org.springframework.stereotype.Component;

@Component("bankDetailDTO")
public class BankDetailDTO {

	private String name;
	private String ifsc;
	private String account;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getIfsc() {
		return ifsc;
	}
	public void setIfsc(String ifsc) {
		this.ifsc = ifsc;
	}
	public String getAccount() {
		return account;
	}
	public void setAccount(String account) {
		this.account = account;
	}
	
	
	
	
}
