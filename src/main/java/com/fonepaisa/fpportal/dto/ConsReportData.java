package com.fonepaisa.fpportal.dto;

import java.math.BigDecimal;
import java.sql.Date;

public class ConsReportData {
	private String merch_name;
	private String merch_id;
	private Date   payment_date;
	private BigDecimal amount;
	private Character addr_type;
	
	public String getMerch_name() {
		return merch_name;
	}
	public void setMerch_name(String merch_name) {
		this.merch_name = merch_name;
	}
	public String getMerch_id() {
		return merch_id;
	}
	public void setMerch_id(String merch_id) {
		this.merch_id = merch_id;
	}
	public Date getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(Date payment_date) {
		this.payment_date = payment_date;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public Character getAddr_type() {
		return addr_type;
	}
	public void setAddr_type(Character addr_type) {
		this.addr_type = addr_type;
	}
	@Override
	public String toString() {
		return "ConsReportData [merch_name=" + merch_name + ", merch_id="
				+ merch_id + ", payment_date=" + payment_date + ", amount="
				+ amount + ", addr_type=" + addr_type + "]";
	}
	
	
}