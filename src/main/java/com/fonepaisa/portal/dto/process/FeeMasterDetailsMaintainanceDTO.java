package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.FileMaintenanceDTO;

public class FeeMasterDetailsMaintainanceDTO extends FileMaintenanceDTO{
	private long ser_no;
	private String guardian_name;
	private String guardian_mobile_no;
	private String guardian_email;
	
	public FeeMasterDetailsMaintainanceDTO(){
		super();
		ser_no		 		= 0;
		guardian_name		= "";
		guardian_mobile_no	= "";
		guardian_email		= "";
	}

	public long getSer_no() {
		return ser_no;
	}

	public void setSer_no(long ser_no) {
		this.ser_no = ser_no;
	}

	public String getGuardian_name() {
		return guardian_name;
	}

	public void setGuardian_name(String guardian_name) {
		this.guardian_name = guardian_name;
	}

	public String getGuardian_mobile_no() {
		return guardian_mobile_no;
	}

	public void setGuardian_mobile_no(String guardian_mobile_no) {
		this.guardian_mobile_no = guardian_mobile_no;
	}

	public String getGuardian_email() {
		return guardian_email;
	}

	public void setGuardian_email(String guardian_email) {
		this.guardian_email = guardian_email;
	}

	@Override
	public String toString() {
		return "FeeMasterDetailsMaintainanceDTO [ser_no=" + ser_no + ", guardian_name=" + guardian_name
				+ ", guardian_mobile_no=" + guardian_mobile_no + ", guardian_email=" + guardian_email + "]";
	}

}
