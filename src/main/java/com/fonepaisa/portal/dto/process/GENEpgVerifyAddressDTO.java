package com.fonepaisa.portal.dto.process;

public class GENEpgVerifyAddressDTO {
	
	private String virtual_address = "";
	private String name = "";
	private String status = "";
	private String err_code = "";
	private String err_msg = "";
	public String getVirtual_address() {
		return virtual_address;
	}
	public void setVirtual_address(String virtual_address) {
		this.virtual_address = virtual_address;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getErr_code() {
		return err_code;
	}
	public void setErr_code(String err_code) {
		this.err_code = err_code;
	}
	public String getErr_msg() {
		return err_msg;
	}
	public void setErr_msg(String err_msg) {
		this.err_msg = err_msg;
	}
	@Override
	public String toString() {
		return "VerifyAddressDTO [virtual_address=" + virtual_address
				+ ", name=" + name + ", status=" + status + ", err_code="
				+ err_code + ", err_msg=" + err_msg + "]";
	}
	
}
