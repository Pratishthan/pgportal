package com.fonepaisa.portal.dto.process;

public class FarmerDataForDW {
	public String registration_no;
	public String name;
	public String district_name;
	public String block_name;
	public String mobile_no;
	public String status;
	public String created_date;
	public FarmerDataForDW() {
		this.mobile_no="";
		this.name="";
		this.district_name="";
		this.block_name="";
		this.mobile_no="";
		this.status="";
		this.created_date="";
	}
	
	public String getRegistration_no() {
		return registration_no;
	}

	public void setRegistration_no(String registration_no) {
		this.registration_no = registration_no;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDistrict_name() {
		return district_name;
	}

	public void setDistrict_name(String district_name) {
		this.district_name = district_name;
	}

	public String getBlock_name() {
		return block_name;
	}

	public void setBlock_name(String block_name) {
		this.block_name = block_name;
	}

	public String getMobile_no() {
		return mobile_no;
	}

	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getCreated_date() {
		return created_date;
	}

	public void setCreated_date(String created_date) {
		this.created_date = created_date;
	}
	
}
