package com.fonepaisa.portal.dto.process;


import com.fonepaisa.portal.dto.FileMaintenanceDTO;

public class MerchantStoreMaintainanceDTO extends FileMaintenanceDTO{
	private String store_id;
    private String merchant_id;
    
    private String store_name;
    private String store_addr_line1;
    private String store_addr_line2;
    private String store_phone;
    private String store_mobile;
    private String store_email;
    private String store_contact_name;
    private String store_city;
    private String store_state_name;
    private String store_country_name;
    private String state_code;
    private String country_code;
    private String store_pin;
    private String secondary_contact_name;
    private String secondary_contact_mobile;
    private String gstin;
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getStore_name() {
		return store_name;
	}
	public void setStore_name(String store_name) {
		this.store_name = store_name;
	}
	public String getStore_addr_line1() {
		return store_addr_line1;
	}
	public void setStore_addr_line1(String store_addr_line1) {
		this.store_addr_line1 = store_addr_line1;
	}
	public String getStore_addr_line2() {
		return store_addr_line2;
	}
	public void setStore_addr_line2(String store_addr_line2) {
		this.store_addr_line2 = store_addr_line2;
	}
	public String getStore_phone() {
		return store_phone;
	}
	public void setStore_phone(String store_phone) {
		this.store_phone = store_phone;
	}
	public String getStore_mobile() {
		return store_mobile;
	}
	public void setStore_mobile(String store_mobile) {
		this.store_mobile = store_mobile;
	}
	public String getStore_email() {
		return store_email;
	}
	public void setStore_email(String store_email) {
		this.store_email = store_email;
	}
	public String getStore_contact_name() {
		return store_contact_name;
	}
	public void setStore_contact_name(String store_contact_name) {
		this.store_contact_name = store_contact_name;
	}
	public String getStore_city() {
		return store_city;
	}
	public void setStore_city(String store_city) {
		this.store_city = store_city;
	}
	public String getStore_state_name() {
		return store_state_name;
	}
	public void setStore_state_name(String store_state) {
		this.store_state_name = store_state;
	}
	public String getStore_country_name() {
		return store_country_name;
	}
	public void setStore_country_name(String store_country) {
		this.store_country_name = store_country;
	}
	
	public String getState_code() {
		return state_code;
	}
	public void setState_code(String store_state_code) {
		this.state_code = store_state_code;
	}
	public String getCountry_code() {
		return country_code;
	}
	public void setCountry_code(String store_country_code) {
		this.country_code = store_country_code;
	}
	public String getStore_pin() {
		return store_pin;
	}
	public void setStore_pin(String store_pin) {
		this.store_pin = store_pin;
	}
	public String getSecondary_contact_name() {
		return secondary_contact_name;
	}
	public void setSecondary_contact_name(String secondary_contact_name) {
		this.secondary_contact_name = secondary_contact_name;
	}
	public String getSecondary_contact_mobile() {
		return secondary_contact_mobile;
	}
	public void setSecondary_contact_mobile(String secondary_contact_mobile) {
		this.secondary_contact_mobile = secondary_contact_mobile;
	}
	public String getGstin() {
		return gstin;
	}
	public void setGstin(String gstin) {
		this.gstin = gstin;
	}
    
}
