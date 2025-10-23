package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.FileMaintenanceDTO;

public class KeyEncryptionDTO extends FileMaintenanceDTO {
	private String public_key;
	private String action;
	public KeyEncryptionDTO(){
		super();
		public_key="";
		action="";
	}
	
	public String getPublic_key() {
		return public_key;
	}

	public void setPublic_key(String public_key) {
		this.public_key = public_key;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}
}
