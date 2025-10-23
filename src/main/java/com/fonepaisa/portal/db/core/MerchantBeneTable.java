package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "MERCHANT_BENE_TABLE")
public class MerchantBeneTable implements Serializable{
	 
	private static final long serialVersionUID = 1L;
	private String bene_id ;
	private String merchant_id ;
	private String bene_name ;
	private String bene_code ;
	private String bank_id ;
	private String account_no ;
	private String ifsc_code ;
	private String bank_rtgs_code ;
	private String account_name ;
	private Character transfer_type ;
	private Character kyc_done ;
	private Character del_flg ;
	private String pin;
	private String gstin;
	private String bene_email;
	private String bene_address1;
	private String bene_address2;
	private String pan_no;
	private String bene_city;
	private String bene_state;
	private String bene_country;
	private int mod_count; 
    private String created_by; 
    private Date created_at;
    private String Last_edited_by; 
    private Date Last_edited_at;
    //TODO new column to be added
    private String bene_mobile_no;
    @Id
	@Column(name = "bene_id") 
	public String getBene_id() {
		return bene_id;
	}
	public void setBene_id(String bene_id) {
		this.bene_id = bene_id;
	}
	@Id
	@Column(name = "merchant_id") 
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	@Column(name = "bene_name") 
	public String getBene_name() {
		return bene_name;
	}
	public void setBene_name(String bene_name) {
		this.bene_name = bene_name;
	}
	@Column(name = "bene_code") 
	public String getBene_code() {
		return bene_code;
	}
	public void setBene_code(String bene_code) {
		this.bene_code = bene_code;
	}
	@Column(name = "bank_id") 
	public String getBank_id() {
		return bank_id;
	}
	public void setBank_id(String bank_id) {
		this.bank_id = bank_id;
	}
	@Column(name = "account_no") 
	public String getAccount_no() {
		return account_no;
	}
	public void setAccount_no(String account_no) {
		this.account_no = account_no;
	}
	@Column(name = "ifsc_code") 
	public String getIfsc_code() {
		return ifsc_code;
	}
	public void setIfsc_code(String ifsc_code) {
		this.ifsc_code = ifsc_code;
	}
	@Column(name = "bank_rtgs_code") 
	public String getBank_rtgs_code() {
		return bank_rtgs_code;
	}
	public void setBank_rtgs_code(String bank_rtgs_code) {
		this.bank_rtgs_code = bank_rtgs_code;
	}
	@Column(name = "account_name") 
	public String getAccount_name() {
		return account_name;
	}
	public void setAccount_name(String account_name) {
		this.account_name = account_name;
	}
	@Column(name = "transfer_type") 
	public Character getTransfer_type() {
		return transfer_type;
	}
	public void setTransfer_type(Character transfer_type) {
		this.transfer_type = transfer_type;
	}
	@Column(name = "kyc_done") 
	public Character getKyc_done() {
		return kyc_done;
	}
	public void setKyc_done(Character kyc_done) {
		this.kyc_done = kyc_done;
	}
	@Column(name = "del_flg") 
	public Character getDel_flg() {
		return del_flg;
	}
	public void setDel_flg(Character del_flg) {
		this.del_flg = del_flg;
	}
	
	@Column(name = "pin") 
	public String getPin() {
		return pin;
	}
	public void setPin(String pin) {
		this.pin = pin;
	}
	@Column(name = "gstin") 
	public String getGstin() {
		return gstin;
	}
	public void setGstin(String gstin) {
		this.gstin = gstin;
	}
	@Column(name = "bene_email") 
	public String getBene_email() {
		return bene_email;
	}
	public void setBene_email(String bene_email) {
		this.bene_email = bene_email;
	}
	@Column(name = "bene_address1") 
	public String getBene_address1() {
		return bene_address1;
	}
	public void setBene_address1(String bene_address1) {
		this.bene_address1 = bene_address1;
	}
	@Column(name = "bene_address2") 
	public String getBene_address2() {
		return bene_address2;
	}
	public void setBene_address2(String bene_address2) {
		this.bene_address2 = bene_address2;
	}
	@Column(name = "pan_no") 
	public String getPan_no() {
		return pan_no;
	}
	public void setPan_no(String pan_no) {
		this.pan_no = pan_no;
	}
	@Column(name = "bene_city") 
	public String getBene_city() {
		return bene_city;
	}
	public void setBene_city(String bene_city) {
		this.bene_city = bene_city;
	}
	@Column(name = "bene_state") 
	public String getBene_state() {
		return bene_state;
	}
	public void setBene_state(String bene_state) {
		this.bene_state = bene_state;
	}
	@Column(name = "bene_country") 
	public String getBene_country() {
		return bene_country;
	}
	public void setBene_country(String bene_country) {
		this.bene_country = bene_country;
	}
	@Column(name = "mod_count") 
	public int getMod_count() {
		return mod_count;
	}
	public void setMod_count(int mod_count) {
		this.mod_count = mod_count;
	}
	@Column(name = "created_by") 
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "created_at") 
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name = "Last_edited_by") 
	public String getLast_edited_by() {
		return Last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		Last_edited_by = last_edited_by;
	}
	@Column(name = "Last_edited_at") 
	public Date getLast_edited_at() {
		return Last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		Last_edited_at = last_edited_at;
	}
	@Column(name = "bene_mobile_no") 
	public String getBene_mobile_no() {
		return bene_mobile_no;
	}
	public void setBene_mobile_no(String bene_mobile_no) {
		this.bene_mobile_no = bene_mobile_no;
	}
	@Override
	public String toString() {
		return "MerchantBeneTable [bene_id=" + bene_id + ", merchant_id="
				+ merchant_id + ", bene_name=" + bene_name + ", bene_code="
				+ bene_code + ", bank_id=" + bank_id + ", account_no="
				+ account_no + ", ifsc_code=" + ifsc_code + ", bank_rtgs_code="
				+ bank_rtgs_code + ", account_name=" + account_name
				+ ", transfer_type=" + transfer_type + ", kyc_done=" + kyc_done
				+ ", del_flg=" + del_flg + ", pin=" + pin + ", gstin=" + gstin
				+ ", bene_email=" + bene_email + ", bene_address1="
				+ bene_address1 + ", bene_address2=" + bene_address2
				+ ", pan_no=" + pan_no + ", bene_city=" + bene_city
				+ ", bene_state=" + bene_state + ", bene_country="
				+ bene_country + ", mod_count=" + mod_count + ", created_by="
				+ created_by + ", created_at=" + created_at
				+ ", Last_edited_by=" + Last_edited_by + ", Last_edited_at="
				+ Last_edited_at + "]";
	}

}