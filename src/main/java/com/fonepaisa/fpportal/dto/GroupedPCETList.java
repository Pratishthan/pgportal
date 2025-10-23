package com.fonepaisa.fpportal.dto;

import java.math.BigDecimal;

public class GroupedPCETList {
	private Integer count;
	private BigDecimal total_amount;
	private String mbl_num;
	private String email;
	public Integer getCount() {
		return count;
	}
	public void setCount(Integer count) {
		this.count = count;
	}
	public BigDecimal getTotal_amount() {
		return total_amount;
	}
	public void setTotal_amount(BigDecimal total_amount) {
		this.total_amount = total_amount;
	}
	public String getMbl_num() {
		return mbl_num;
	}
	public void setMbl_num(String mbl_num) {
		this.mbl_num = mbl_num;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	@Override
	public String toString() {
		return "GroupedPCETList [count=" + count + ", total_amount="
				+ total_amount + ", mbl_num=" + mbl_num + ", email=" + email
				+ "]";
	}
	
}