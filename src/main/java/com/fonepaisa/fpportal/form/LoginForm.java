package com.fonepaisa.fpportal.form;

import org.hibernate.validator.constraints.NotEmpty;

public class LoginForm {
	@NotEmpty(message = "UserId should not be null.")
	private String userId;
	
	@NotEmpty(message = "Password should not be null.")
	private String password;
	
	private String error;
	

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}
	

	
}
