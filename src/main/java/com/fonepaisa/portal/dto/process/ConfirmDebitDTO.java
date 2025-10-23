
package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.ProcessDTO;

public class ConfirmDebitDTO extends ProcessDTO{
	private static final long serialVersionUID = 11212122;
	private String req_id;
	private String app_id;
	private String purpose_id;
	private String debit_acc_no;
	private String cust_id;
	private String bene_code;
	private String bene_name;
	private String bene_acc_no;
	private String bene_ifsc;
	private String bene_address1;
	private String bene_address2;
	private String bene_address3;
	private String bene_postal_code;
	private String bene_city;
	private String bene_state;
	private String bene_country;
	private String bene_mbl_num;
	private String bene_email;
	private String bene_mmid;
	private String bene_aadhar_no;
	private String tran_type;
	private Double tran_amt;
	private String remarks;
	private String cur_code;
	private String request_type;
	private String resp_num;
	private String bank_ref_no;
	private String bene_ref_no;
	private int attempt_no;
	private String low_bal_alert;
	private String name_in_ben_bank_acc;
	private String bene_bank;
	private String status;
	private String err_code;
	private String err_msg;
	private String event_id;
	private String bank_id;
	private String derived_status;
	public String getReq_id() {
		return req_id;
	}
	public void setReq_id(String req_id) {
		this.req_id = req_id;
	}
	public String getApp_id() {
		return app_id;
	}
	public void setApp_id(String app_id) {
		this.app_id = app_id;
	}
	public String getPurpose_id() {
		return purpose_id;
	}
	public void setPurpose_id(String purpose_id) {
		this.purpose_id = purpose_id;
	}
	public String getDebit_acc_no() {
		return debit_acc_no;
	}
	public void setDebit_acc_no(String debit_acc_no) {
		this.debit_acc_no = debit_acc_no;
	}
	public String getCust_id() {
		return cust_id;
	}
	public void setCust_id(String cust_id) {
		this.cust_id = cust_id;
	}
	public String getBene_code() {
		return bene_code;
	}
	public void setBene_code(String bene_code) {
		this.bene_code = bene_code;
	}
	public String getBene_name() {
		return bene_name;
	}
	public void setBene_name(String bene_name) {
		this.bene_name = bene_name;
	}
	public String getBene_acc_no() {
		return bene_acc_no;
	}
	public void setBene_acc_no(String bene_acc_no) {
		this.bene_acc_no = bene_acc_no;
	}
	public String getBene_ifsc() {
		return bene_ifsc;
	}
	public void setBene_ifsc(String bene_ifsc) {
		this.bene_ifsc = bene_ifsc;
	}
	public String getBene_address1() {
		return bene_address1;
	}
	public void setBene_address1(String bene_address1) {
		this.bene_address1 = bene_address1;
	}
	public String getBene_address2() {
		return bene_address2;
	}
	public void setBene_address2(String bene_address2) {
		this.bene_address2 = bene_address2;
	}
	public String getBene_address3() {
		return bene_address3;
	}
	public void setBene_address3(String bene_address3) {
		this.bene_address3 = bene_address3;
	}
	public String getBene_postal_code() {
		return bene_postal_code;
	}
	public void setBene_postal_code(String bene_postal_code) {
		this.bene_postal_code = bene_postal_code;
	}
	public String getBene_city() {
		return bene_city;
	}
	public void setBene_city(String bene_city) {
		this.bene_city = bene_city;
	}
	public String getBene_state() {
		return bene_state;
	}
	public void setBene_state(String bene_state) {
		this.bene_state = bene_state;
	}
	public String getBene_country() {
		return bene_country;
	}
	public void setBene_country(String bene_country) {
		this.bene_country = bene_country;
	}
	public String getBene_mbl_num() {
		return bene_mbl_num;
	}
	public void setBene_mbl_num(String bene_mbl_num) {
		this.bene_mbl_num = bene_mbl_num;
	}
	public String getBene_email() {
		return bene_email;
	}
	public void setBene_email(String bene_email) {
		this.bene_email = bene_email;
	}
	public String getBene_mmid() {
		return bene_mmid;
	}
	public void setBene_mmid(String bene_mmid) {
		this.bene_mmid = bene_mmid;
	}
	public String getBene_aadhar_no() {
		return bene_aadhar_no;
	}
	public void setBene_aadhar_no(String bene_aadhar_no) {
		this.bene_aadhar_no = bene_aadhar_no;
	}
	public String getTran_type() {
		return tran_type;
	}
	public void setTran_type(String tran_type) {
		this.tran_type = tran_type;
	}
	public Double getTran_amt() {
		return tran_amt;
	}
	public void setTran_amt(Double tran_amt) {
		this.tran_amt = tran_amt;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getCur_code() {
		return cur_code;
	}
	public void setCur_code(String cur_code) {
		this.cur_code = cur_code;
	}
	public String getRequest_type() {
		return request_type;
	}
	public void setRequest_type(String request_type) {
		this.request_type = request_type;
	}
	public String getResp_num() {
		return resp_num;
	}
	public void setResp_num(String resp_num) {
		this.resp_num = resp_num;
	}
	public String getBank_ref_no() {
		return bank_ref_no;
	}
	public void setBank_ref_no(String bank_ref_no) {
		this.bank_ref_no = bank_ref_no;
	}
	public String getBene_ref_no() {
		return bene_ref_no;
	}
	public void setBene_ref_no(String bene_ref_no) {
		this.bene_ref_no = bene_ref_no;
	}
	public int getAttempt_no() {
		return attempt_no;
	}
	public void setAttempt_no(int attempt_no) {
		this.attempt_no = attempt_no;
	}
	public String getLow_bal_alert() {
		return low_bal_alert;
	}
	public void setLow_bal_alert(String low_bal_alert) {
		this.low_bal_alert = low_bal_alert;
	}
	public String getName_in_ben_bank_acc() {
		return name_in_ben_bank_acc;
	}
	public void setName_in_ben_bank_acc(String name_in_ben_bank_acc) {
		this.name_in_ben_bank_acc = name_in_ben_bank_acc;
	}
	public String getBene_bank() {
		return bene_bank;
	}
	public void setBene_bank(String bene_bank) {
		this.bene_bank = bene_bank;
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
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	public String getBank_id() {
		return bank_id;
	}
	public void setBank_id(String bank_id) {
		this.bank_id = bank_id;
	}
	public String getDerived_status() {
		return derived_status;
	}
	public void setDerived_status(String derived_status) {
		this.derived_status = derived_status;
	}
	
}
