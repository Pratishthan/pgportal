package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
@Component
public class SubsidyCreditRecordDTO extends BatchProcessRecordDTO {
	public String sr_no;
	public String registration_no;
	public String name;
	public String district_name;
	public String block_name;
	public String mobile_no;
	public BigDecimal subsidy_approved;
	private String purpose;
	private String remarks;
	@JsonIgnore
	private String srl_num;
	private String request_id;
	private Character status;
	
	public SubsidyCreditRecordDTO() {
		super();
		this.mobile_no="";
		this.subsidy_approved=new BigDecimal(0.0);
		this.purpose="";
		this.request_id="";
		this.status='\0';
		this.srl_num="";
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


	public String getPurpose() {
		return purpose;
	}

	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getSrl_num() {
		return srl_num;
	}

	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}

	public String getRequest_id() {
		return request_id;
	}

	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}

	public Character getStatus() {
		return status;
	}

	public void setStatus(Character status) {
		this.status = status;
	}
	
}
