package com.fonepaisa.fpportal.dto;

public class SchoolParamList {
	private String key;
	private String values;
	private String Status;
	public String getKey() {
		return key;
	}
	public String getValues() {
		return values;
	}
	public String getStatus() {
		return Status;
	}
	public void setKey(String key) {
		this.key = key;
	}
	public void setValues(String values) {
		this.values = values;
	}
	public void setStatus(String status) {
		Status = status;
	}
	@Override
	public String toString() {
		return "SchoolParamList [key=" + key + ", values=" + values
				+ ", Status=" + Status + "]";
	}
	
	
	
}
