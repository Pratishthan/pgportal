package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.ProcessDTO;

public class ProcessOtpDTO  extends ProcessDTO {
	private String txn_type;
	private String entity_type;
	private String field_1;
	private String field_2;
	private String field_3;
	private String field_4;
	private String field_5;
	private String template_id;
	private String addnl_notif_data;
	private String otp;
	private String hotp_key;
	private String request_type;
	private String batch_id;
	public ProcessOtpDTO() {
		super();
		this.txn_type = "";
		this.entity_type = "";
		this.field_1 = "";
		this.field_2 = "";
		this.field_3 = "";
		this.field_4 = "";
		this.field_5 = "";
		this.template_id = "";
		this.addnl_notif_data = "";
		this.otp = "";
		this.hotp_key = "";
		this.request_type = "";
		this.batch_id = "";
	}
	public String getTxn_type() {
		return txn_type;
	}
	public void setTxn_type(String txn_type) {
		this.txn_type = txn_type;
	}
	public String getEntity_type() {
		return entity_type;
	}
	public void setEntity_type(String entity_type) {
		this.entity_type = entity_type;
	}
	public String getField_1() {
		return field_1;
	}
	public void setField_1(String field_1) {
		this.field_1 = field_1;
	}
	public String getField_2() {
		return field_2;
	}
	public void setField_2(String field_2) {
		this.field_2 = field_2;
	}
	public String getField_3() {
		return field_3;
	}
	public void setField_3(String field_3) {
		this.field_3 = field_3;
	}
	public String getField_4() {
		return field_4;
	}
	public void setField_4(String field_4) {
		this.field_4 = field_4;
	}
	public String getField_5() {
		return field_5;
	}
	public void setField_5(String field_5) {
		this.field_5 = field_5;
	}
	public String getTemplate_id() {
		return template_id;
	}
	public void setTemplate_id(String template_id) {
		this.template_id = template_id;
	}
	public String getAddnl_notif_data() {
		return addnl_notif_data;
	}
	public void setAddnl_notif_data(String addnl_notif_data) {
		this.addnl_notif_data = addnl_notif_data;
	}
	public String getOtp() {
		return otp;
	}
	public void setOtp(String otp) {
		this.otp = otp;
	}
	public String getHotp_key() {
		return hotp_key;
	}
	public void setHotp_key(String hotp_key) {
		this.hotp_key = hotp_key;
	}
	public String getRequest_type() {
		return request_type;
	}
	public void setRequest_type(String request_type) {
		this.request_type = request_type;
	}
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	
	
	

}
