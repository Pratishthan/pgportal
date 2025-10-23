package com.fonepaisa.portal.dto.process;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.dto.ProcessDTO;

@Component
public class VPADetailsFetchDTO extends ProcessDTO{
	private String vpa;
	private String status;
	private String name;
	
	public VPADetailsFetchDTO() {
		super();
		vpa  ="";
		status = Constants.FAILED;
		name  = "";
	}
	public String getVpa() {
		return vpa;
	}
	public void setVpa(String vpa) {
		this.vpa = vpa;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	
	
}
