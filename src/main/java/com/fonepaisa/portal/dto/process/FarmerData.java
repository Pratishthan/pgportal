package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class FarmerData extends BatchProcessRecordDTO{
	public String sr_no;
	public String registration_no;
	public String name;
	public String district_name;
	public String block_name;
	public String mobile_no;
	public BigDecimal subsidy_approved;
	
	public FarmerData() {
		super();
		this.sr_no="";
		this.mobile_no="";
		this.name="";
		this.district_name="";
		this.block_name="";
		this.mobile_no="";
		this.subsidy_approved=new BigDecimal(-1.0);
	}
	
	public String getSr_no() {
		return sr_no;
	}


	public void setSr_no(String sr_no) {
		this.sr_no = sr_no;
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

	public BigDecimal getSubsidy_approved() {
		return subsidy_approved;
	}

	public void setSubsidy_approved(BigDecimal subsidy_approved) {
		this.subsidy_approved = subsidy_approved;
	}
	
	
}
