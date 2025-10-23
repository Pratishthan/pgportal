package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class MerchantData extends BatchProcessRecordDTO{
	public String sr_no;
	public String legal_entity_name;
	public String mcc_code;
	//public String lincense_no;
	//public String license_validity;
	public String mobile;
	public String state;
	public String company_reg_num;
	public String bank_name;
	public String acct_number;
	public String ifsc;	
	public String settlement_freq;
	public String settlement_type;
	public String settlement_offset;
	public String settlement_term;
	public String merch_id;
	public String users;
	//public String aadhaar_no;
   
	
/* 	public String getAadhaar_no() {
		return aadhaar_no;
	}
	public void setAadhaar_no(String aadhaar_no) {
		this.aadhaar_no = aadhaar_no;
	} */
	public String getSr_no() {
		return sr_no;
	}
	public void setSr_no(String sr_no) {
		this.sr_no = sr_no;
	}
	public String getSettlement_term() {
		return settlement_term;
	}
	public void setSettlement_term(String settlement_term) {
		this.settlement_term = settlement_term;
	}
	public String getLegal_entity_name() {
		return legal_entity_name;
	}
	public void setLegal_entity_name(String legal_entity_name) {
		this.legal_entity_name = legal_entity_name;
	}
	public String getMcc_code() {
		return mcc_code;
	}
	public void setMcc_code(String mcc_code) {
		this.mcc_code = mcc_code;
	}
	
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	
	public String getCompany_reg_num() {
		return company_reg_num;
	}
	public void setCompany_reg_num(String company_reg_num) {
		this.company_reg_num = company_reg_num;
	}
	public String getBank_name() {
		return bank_name;
	}
	public void setBank_name(String bank_name) {
		this.bank_name = bank_name;
	}
	public String getAcct_number() {
		return acct_number;
	}
	public void setAcct_number(String acct_number) {
		this.acct_number = acct_number;
	}
	public String getIfsc() {
		return ifsc;
	}
	public void setIfsc(String ifsc) {
		this.ifsc = ifsc;
	}
	public String getSettlement_freq() {
		return settlement_freq;
	}
	public void setSettlement_freq(String settlement_freq) {
		this.settlement_freq = settlement_freq;
	}
	
	public String getSettlement_type() {
		return settlement_type;
	}
	public void setSettlement_type(String settlement_type) {
		this.settlement_type = settlement_type;
	}
	public String getSettlement_offset() {
		return settlement_offset;
	}
	public void setSettlement_offset(String settlement_offset) {
		this.settlement_offset = settlement_offset;
	}
	
	public String getMerch_id() {
		return merch_id;
	}
	public void setMerch_id(String merch_id) {
		this.merch_id = merch_id;
	}
	
	public String getUsers() {
		return users;
	}
	public void setUsers(String users) {
		this.users = users;
	}
/*	public String getLincense_no() {
		return lincense_no;
	}
	public void setLincense_no(String lincense_no) {
		this.lincense_no = lincense_no;
	}
	
	public String getLicense_validity() {
		return license_validity;
	}
	public void setLicense_validity(String license_validity) {
		this.license_validity = license_validity;
	} */
	@Override
	public String toString() {
		return "MerchantData [sr_no=" + sr_no + ", legal_entity_name=" + legal_entity_name + ", mcc_code=" + mcc_code
				+ ", mobile=" + mobile + ", state=" + state + ", company_reg_num=" + company_reg_num + ", bank_name="
				+ bank_name + ", acct_number=" + acct_number + ", ifsc=" + ifsc + ", settlement_freq=" + settlement_freq
				+ ", settlement_type=" + settlement_type + ", settlement_offset=" + settlement_offset
				+ ", settlement_term=" + settlement_term + ", merch_id=" + merch_id + ", users=" + users + "]";
	}
	
}
