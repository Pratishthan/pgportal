package com.fonepaisa.portal.db.core;

import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "LEGAL_ENTITY_MASTER_TABLE")
public class LEMT {
	private String legal_entity_id;
	private String appl_num;
	private String type;
	private String name;
	private String regd_address1;
	private String regd_address2;
	private String regd_city;
	private String regd_state;
	private String regd_country;
	private String regd_pincode;
	private String business_contact_first_name;
	private String business_contact_last_name;
	private String business_contact_mobile;
	private String business_contact_landline;
	private String business_contact_email;
	private String dir_1_first_name;
	private String dir_1_last_name;
	private String dir_1_res_address1;
	private String dir_1_res_address2;
	private String dir_1_res_city;
	private String dir_1_res_state;
	private String dir_1_res_country;
	private String dir_1_res_pincode;
	private String dir_1_mobile;
	private String dir_1_landline;
	private String dir_1_email;
	private String dir_1_id_proof;
	private String dir_1_id_proof_no;
	private String dir_2_first_name;
	private String dir_2_last_name;
	private String dir_2_res_address1;
	private String dir_2_res_address2;
	private String dir_2_res_city;
	private String dir_2_res_state;
	private String dir_2_res_country;
	private String dir_2_res_pincode;
	private String dir_2_mobile;
	private String dir_2_landline;
	private String dir_2_email;
	private String dir_2_id_proof;
	private String dir_2_id_proof_no;
	private String tin_bus_no;
	private String it_regn_no;
	private String creg_no;
	private String pan_no;
	private String reg_no;
	private String st_no;
	private String vat_no;
	private String verified_by;
	private Date verified_date;
	private String website;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	private String ownership;
	private String license_no;
	private String aadhaar_no;
	private Date license_validity;
	@Id
	@Column(name = "legal_entity_id")
	public String getLegal_entity_id() {
		return legal_entity_id;
	}
	public void setLegal_entity_id(String legal_entity_id) {
		this.legal_entity_id = legal_entity_id;
	}
	@Column(name = "appl_num")
	public String getAppl_num() {
		return appl_num;
	}
	public void setAppl_num(String appl_num) {
		this.appl_num = appl_num;
	}
	@Column(name = "type")
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	@Column(name = "name")
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	@Column(name = "regd_address1")
	public String getRegd_address1() {
		return regd_address1;
	}
	public void setRegd_address1(String regd_address1) {
		this.regd_address1 = regd_address1;
	}
	@Column(name = "regd_address2")
	public String getRegd_address2() {
		return regd_address2;
	}
	public void setRegd_address2(String regd_address2) {
		this.regd_address2 = regd_address2;
	}
	@Column(name = "regd_city")
	public String getRegd_city() {
		return regd_city;
	}
	public void setRegd_city(String regd_city) {
		this.regd_city = regd_city;
	}
	@Column(name = "regd_state")
	public String getRegd_state() {
		return regd_state;
	}
	public void setRegd_state(String regd_state) {
		this.regd_state = regd_state;
	}
	@Column(name = "regd_country")
	public String getRegd_country() {
		return regd_country;
	}
	public void setRegd_country(String regd_country) {
		this.regd_country = regd_country;
	}
	@Column(name = "regd_pincode")
	public String getRegd_pincode() {
		return regd_pincode;
	}
	public void setRegd_pincode(String regd_pincode) {
		this.regd_pincode = regd_pincode;
	}
	@Column(name = "business_contact_first_name")
	public String getBusiness_contact_first_name() {
		return business_contact_first_name;
	}
	public void setBusiness_contact_first_name(String business_contact_first_name) {
		this.business_contact_first_name = business_contact_first_name;
	}
	@Column(name = "business_contact_last_name")
	public String getBusiness_contact_last_name() {
		return business_contact_last_name;
	}
	public void setBusiness_contact_last_name(String business_contact_last_name) {
		this.business_contact_last_name = business_contact_last_name;
	}
	@Column(name = "business_contact_mobile")
	public String getBusiness_contact_mobile() {
		return business_contact_mobile;
	}
	public void setBusiness_contact_mobile(String business_contact_mobile) {
		this.business_contact_mobile = business_contact_mobile;
	}
	@Column(name = "business_contact_landline")
	public String getBusiness_contact_landline() {
		return business_contact_landline;
	}
	public void setBusiness_contact_landline(String business_contact_landline) {
		this.business_contact_landline = business_contact_landline;
	}
	@Column(name = "business_contact_email")
	public String getBusiness_contact_email() {
		return business_contact_email;
	}
	public void setBusiness_contact_email(String business_contact_email) {
		this.business_contact_email = business_contact_email;
	}
	@Column(name = "dir_1_first_name")
	public String getDir_1_first_name() {
		return dir_1_first_name;
	}
	public void setDir_1_first_name(String dir_1_first_name) {
		this.dir_1_first_name = dir_1_first_name;
	}
	@Column(name = "dir_1_last_name")
	public String getDir_1_last_name() {
		return dir_1_last_name;
	}
	public void setDir_1_last_name(String dir_1_last_name) {
		this.dir_1_last_name = dir_1_last_name;
	}
	@Column(name = "dir_1_res_address1")
	public String getDir_1_res_address1() {
		return dir_1_res_address1;
	}
	public void setDir_1_res_address1(String dir_1_res_address1) {
		this.dir_1_res_address1 = dir_1_res_address1;
	}
	@Column(name = "dir_1_res_address2")
	public String getDir_1_res_address2() {
		return dir_1_res_address2;
	}
	public void setDir_1_res_address2(String dir_1_res_address2) {
		this.dir_1_res_address2 = dir_1_res_address2;
	}
	@Column(name = "dir_1_res_city")
	public String getDir_1_res_city() {
		return dir_1_res_city;
	}
	public void setDir_1_res_city(String dir_1_res_city) {
		this.dir_1_res_city = dir_1_res_city;
	}
	@Column(name = "dir_1_res_state")
	public String getDir_1_res_state() {
		return dir_1_res_state;
	}
	public void setDir_1_res_state(String dir_1_res_state) {
		this.dir_1_res_state = dir_1_res_state;
	}
	@Column(name = "dir_1_res_country")
	public String getDir_1_res_country() {
		return dir_1_res_country;
	}
	public void setDir_1_res_country(String dir_1_res_country) {
		this.dir_1_res_country = dir_1_res_country;
	}
	@Column(name = "dir_1_res_pincode")
	public String getDir_1_res_pincode() {
		return dir_1_res_pincode;
	}
	public void setDir_1_res_pincode(String dir_1_res_pincode) {
		this.dir_1_res_pincode = dir_1_res_pincode;
	}
	@Column(name = "dir_1_mobile")
	public String getDir_1_mobile() {
		return dir_1_mobile;
	}
	public void setDir_1_mobile(String dir_1_mobile) {
		this.dir_1_mobile = dir_1_mobile;
	}
	@Column(name = "dir_1_landline")
	public String getDir_1_landline() {
		return dir_1_landline;
	}
	public void setDir_1_landline(String dir_1_landline) {
		this.dir_1_landline = dir_1_landline;
	}
	@Column(name = "dir_1_email")
	public String getDir_1_email() {
		return dir_1_email;
	}
	public void setDir_1_email(String dir_1_email) {
		this.dir_1_email = dir_1_email;
	}
	@Column(name = "dir_1_id_proof")
	public String getDir_1_id_proof() {
		return dir_1_id_proof;
	}
	public void setDir_1_id_proof(String dir_1_id_proof) {
		this.dir_1_id_proof = dir_1_id_proof;
	}
	@Column(name = "dir_1_id_proof_no")
	public String getDir_1_id_proof_no() {
		return dir_1_id_proof_no;
	}
	public void setDir_1_id_proof_no(String dir_1_id_proof_no) {
		this.dir_1_id_proof_no = dir_1_id_proof_no;
	}
	@Column(name = "dir_2_first_name")
	public String getDir_2_first_name() {
		return dir_2_first_name;
	}
	public void setDir_2_first_name(String dir_2_first_name) {
		this.dir_2_first_name = dir_2_first_name;
	}
	@Column(name = "dir_2_last_name")
	public String getDir_2_last_name() {
		return dir_2_last_name;
	}
	public void setDir_2_last_name(String dir_2_last_name) {
		this.dir_2_last_name = dir_2_last_name;
	}
	@Column(name = "dir_2_res_address1")
	public String getDir_2_res_address1() {
		return dir_2_res_address1;
	}
	public void setDir_2_res_address1(String dir_2_res_address1) {
		this.dir_2_res_address1 = dir_2_res_address1;
	}
	@Column(name = "dir_2_res_address2")
	public String getDir_2_res_address2() {
		return dir_2_res_address2;
	}
	public void setDir_2_res_address2(String dir_2_res_address2) {
		this.dir_2_res_address2 = dir_2_res_address2;
	}
	@Column(name = "dir_2_res_city")
	public String getDir_2_res_city() {
		return dir_2_res_city;
	}
	public void setDir_2_res_city(String dir_2_res_city) {
		this.dir_2_res_city = dir_2_res_city;
	}
	@Column(name = "dir_2_res_state")
	public String getDir_2_res_state() {
		return dir_2_res_state;
	}
	public void setDir_2_res_state(String dir_2_res_state) {
		this.dir_2_res_state = dir_2_res_state;
	}
	@Column(name = "dir_2_res_country")
	public String getDir_2_res_country() {
		return dir_2_res_country;
	}
	public void setDir_2_res_country(String dir_2_res_country) {
		this.dir_2_res_country = dir_2_res_country;
	}
	@Column(name = "dir_2_res_pincode")
	public String getDir_2_res_pincode() {
		return dir_2_res_pincode;
	}
	public void setDir_2_res_pincode(String dir_2_res_pincode) {
		this.dir_2_res_pincode = dir_2_res_pincode;
	}
	@Column(name = "dir_2_mobile")
	public String getDir_2_mobile() {
		return dir_2_mobile;
	}
	public void setDir_2_mobile(String dir_2_mobile) {
		this.dir_2_mobile = dir_2_mobile;
	}
	@Column(name = "dir_2_landline")
	public String getDir_2_landline() {
		return dir_2_landline;
	}
	public void setDir_2_landline(String dir_2_landline) {
		this.dir_2_landline = dir_2_landline;
	}
	@Column(name = "dir_2_email")
	public String getDir_2_email() {
		return dir_2_email;
	}
	public void setDir_2_email(String dir_2_email) {
		this.dir_2_email = dir_2_email;
	}
	@Column(name = "dir_2_id_proof")
	public String getDir_2_id_proof() {
		return dir_2_id_proof;
	}
	public void setDir_2_id_proof(String dir_2_id_proof) {
		this.dir_2_id_proof = dir_2_id_proof;
	}
	@Column(name = "dir_2_id_proof_no")
	public String getDir_2_id_proof_no() {
		return dir_2_id_proof_no;
	}
	public void setDir_2_id_proof_no(String dir_2_id_proof_no) {
		this.dir_2_id_proof_no = dir_2_id_proof_no;
	}
	@Column(name = "tin_bus_no")
	public String getTin_bus_no() {
		return tin_bus_no;
	}
	public void setTin_bus_no(String tin_bus_no) {
		this.tin_bus_no = tin_bus_no;
	}
	@Column(name = "it_regn_no")
	public String getIt_regn_no() {
		return it_regn_no;
	}
	public void setIt_regn_no(String it_regn_no) {
		this.it_regn_no = it_regn_no;
	}
	@Column(name = "creg_no")
	public String getCreg_no() {
		return creg_no;
	}
	public void setCreg_no(String creg_no) {
		this.creg_no = creg_no;
	}
	@Column(name = "pan_no")
	public String getPan_no() {
		return pan_no;
	}
	public void setPan_no(String pan_no) {
		this.pan_no = pan_no;
	}
	@Column(name = "reg_no")
	public String getReg_no() {
		return reg_no;
	}
	public void setReg_no(String reg_no) {
		this.reg_no = reg_no;
	}
	@Column(name = "st_no")
	public String getSt_no() {
		return st_no;
	}
	public void setSt_no(String st_no) {
		this.st_no = st_no;
	}
	@Column(name = "vat_no")
	public String getVat_no() {
		return vat_no;
	}
	public void setVat_no(String vat_no) {
		this.vat_no = vat_no;
	}
	@Column(name = "verified_by")
	public String getVerified_by() {
		return verified_by;
	}
	public void setVerified_by(String verified_by) {
		this.verified_by = verified_by;
	}
	@Column(name = "verified_date")
	public Date getVerified_date() {
		return verified_date;
	}
	public void setVerified_date(Date verified_date) {
		this.verified_date = verified_date;
	}
	@Column(name = "website")
	public String getWebsite() {
		return website;
	}
	public void setWebsite(String website) {
		this.website = website;
	}
	@Column(name = "mod_count")
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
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
	@Column(name = "last_edited_by")
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Column(name = "last_edited_at")
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Column(name = "ownership")
	public String getOwnership() {
		return ownership;
	}
	public void setOwnership(String ownership) {
		this.ownership = ownership;
	}
	@Column(name = "aadhaar_no")
	public String getAadhaar_no() {
		return aadhaar_no;
	}
	public String getLicense_no() {
		return license_no;
	}
	@Column(name = "license_no")
	public void setLicense_no(String license_no) {
		this.license_no = license_no;
	}
	public void setAadhaar_no(String aadhaar_no) {
		this.aadhaar_no = aadhaar_no;
	}
	@Column(name = "license_validity")
	public Date getLicense_validity() {
		return license_validity;
	}
	public void setLicense_validity(Date license_validity) {
		this.license_validity = license_validity;
	}
}