package com.fonepaisa.portal.dto.inquiry;

import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.common.POSDTO;

public class InquirePOSDTO  extends InquiryRequestDTO  {
	private String dev_instn_id;
	private String store_id;
	private String dev_id;
	private POSDTO device_information;
	public String getDev_instn_id() {
		return dev_instn_id;
	}
	public void setDev_instn_id(String dev_instn_id) {
		this.dev_instn_id = dev_instn_id;
	}
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	
	public String getDev_id() {
		return dev_id;
	}
	public void setDev_id(String dev_id) {
		this.dev_id = dev_id;
	}
	public POSDTO getDevice_information() {
		return device_information;
	}
	public void setDevice_information(POSDTO device_information) {
		this.device_information = device_information;
	}
	
}
