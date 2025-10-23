package com.fonepaisa.fpportal.dto;

public class BulkProcessCSV {
	private String name;
	private String mobile;
	private String dueDateLL;
	private String dueDateUL;
	private String emailId;
	private double amountLL;
	private double amountUL;
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getDueDateLL() {
		return dueDateLL;
	}

	public void setDueDateLL(String dueDateLL) {
		this.dueDateLL = dueDateLL;
	}

	public String getDueDateUL() {
		return dueDateUL;
	}

	public void setDueDateUL(String dueDateUL) {
		this.dueDateUL = dueDateUL;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public double getAmountLL() {
		return amountLL;
	}

	public void setAmountLL(double amountLL) {
		this.amountLL = amountLL;
	}

	public double getAmountUL() {
		return amountUL;
	}

	public void setAmountUL(double amountUL) {
		this.amountUL = amountUL;
	}

	@Override
	public String toString() {
		return "BulkProcessCSV [name=" + name + ", mobile=" + mobile
				+ ", dueDateLL=" + dueDateLL + ", dueDateUL=" + dueDateUL
				+ ", emailId=" + emailId + ", amountLL=" + amountLL
				+ ", amountUL=" + amountUL + "]";
	}
}