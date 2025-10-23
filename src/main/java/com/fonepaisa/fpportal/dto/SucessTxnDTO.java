package com.fonepaisa.fpportal.dto;

import java.math.BigDecimal;
public class SucessTxnDTO {
	private String status;
	private Integer count;
	private BigDecimal sum;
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
	@Override
	public String toString() {
		return "SucessTxnDTO [status=" + status + ", count=" + count + ", sum="
				+ sum + "]";
	}
}
