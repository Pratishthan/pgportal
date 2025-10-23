package com.fonepaisa.fpportal.dto;

import java.math.BigDecimal;
import java.math.BigInteger;

public class DashboardHeadDTO {
	public String id;
	public BigInteger number;
	public BigDecimal amount;
	public String title;
	public String day;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public BigInteger getNumber() {
		return number;
	}
	public void setNumber(BigInteger number) {
		this.number = number;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getDay() {
		return day;
	}
	public void setDay(String day) {
		this.day = day;
	}
	@Override
	public String toString() {
		return "DashboardHeadDTO [id=" + id + ", number=" + number
				+ ", amount=" + amount + ", title=" + title + ", day=" + day
				+ "]";
	}
	
}