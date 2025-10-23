package com.fonepaisa.fpportal.dto;

import java.math.BigDecimal;
import java.math.BigInteger;

public class DashboardTxnDTO {
	private String status;
	private Integer count;
	private BigDecimal sum;
	private BigInteger timeFilter;
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public Integer getCount() {
		return count;
	}
	public void setCount(Integer count) {
		this.count = count;
	}
	public BigDecimal getSum() {
		return sum;
	}
	public void setSum(BigDecimal sum) {
		this.sum = sum;
	}
	public BigInteger getTimeFilter() {
		return timeFilter;
	}
	public void setTimeFilter(BigInteger timeFilter) {
		this.timeFilter = timeFilter;
	}
	
}