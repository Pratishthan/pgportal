package com.fonepaisa.portal.dto.process;

import java.io.Serializable;

import com.fonepaisa.portal.dto.ProcessDTO;

public class HostFileDownloadDTO extends ProcessDTO implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -4447649384466242685L;
	private String file_path;
	private String urn;
	
	public HostFileDownloadDTO(){
		super();
		file_path ="";
		urn ="";
	}

	public String getFile_path() {
		return file_path;
	}

	public void setFile_path(String file_path) {
		this.file_path = file_path;
	}

	public String getUrn() {
		return urn;
	}

	public void setUrn(String urn) {
		this.urn = urn;
	}


}
