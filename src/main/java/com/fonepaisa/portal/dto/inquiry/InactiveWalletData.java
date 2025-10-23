package com.fonepaisa.portal.dto.inquiry;

import java.math.BigDecimal;

import com.fonepaisa.portal.common.CommonUtil;

public class InactiveWalletData {
	private Integer sr_no;
	private String wallet_fmt_id;
	private String wallet_acct_id;
	private BigDecimal current_acct_bal;
	private String wallet_user_id;
	private String wallet_instn_id;
	private Character wallet_acct_status;
	private Character wallet_cshout_allowed;
	private BigDecimal wallet_limit_amt;
	private String fmt_user_id;
	private String user_first_name;
	private String user_last_name;
	private String user_address1;
	private String user_address2;
	private String user_city;
	private String user_district;
	private String user_state;
	private String user_country;
	private String user_pincode;
	private String mobile_num;
	private String email_id;
	private String enroll_date;
	private String user_category;
	private String user_category_desc;
	private String aadhaar_no;
	private String block_name;
	private String active_from_date;
	private String inactive_from_date;
	private String user_status;
	private String created_at;
	private String created_by;
	private String last_edited_at;
	private String last_edited_by;
	private Integer mod_count;
	
	public InactiveWalletData(){
		sr_no=0;
		wallet_fmt_id="";
		wallet_acct_id="";
		current_acct_bal=CommonUtil.initAmount();
		wallet_user_id="";
		wallet_instn_id="";
		wallet_limit_amt=CommonUtil.initAmount();
		fmt_user_id="";
		user_first_name="";
		user_last_name="";
		user_address1="";
		user_address2="";
		user_city="";
		user_district="";
		user_state="";
		user_country="";
		user_pincode="";
		mobile_num="";
		email_id="";
		enroll_date="";
		user_category="";
		user_category_desc="";
		aadhaar_no="";
		block_name="";
		active_from_date="";
		inactive_from_date="";
		user_status="";
		created_at="";
		created_by="";
		last_edited_at="";
		last_edited_by="";
		mod_count=0;
	}
	public Integer getSr_no() {
		return sr_no;
	}
	public void setSr_no(Integer sr_no) {
		this.sr_no = sr_no;
	}
	public String getWallet_fmt_id() {
		return wallet_fmt_id;
	}
	public void setWallet_fmt_id(String wallet_fmt_id) {
		this.wallet_fmt_id = wallet_fmt_id;
	}
	public String getWallet_acct_id() {
		return wallet_acct_id;
	}
	public void setWallet_acct_id(String wallet_acct_id) {
		this.wallet_acct_id = wallet_acct_id;
	}
	public BigDecimal getCurrent_acct_bal() {
		return current_acct_bal;
	}
	public void setCurrent_acct_bal(BigDecimal current_acct_bal) {
		this.current_acct_bal = current_acct_bal;
	}
	public String getWallet_user_id() {
		return wallet_user_id;
	}
	public void setWallet_user_id(String wallet_user_id) {
		this.wallet_user_id = wallet_user_id;
	}
	public String getWallet_instn_id() {
		return wallet_instn_id;
	}
	public void setWallet_instn_id(String wallet_instn_id) {
		this.wallet_instn_id = wallet_instn_id;
	}
	public Character getWallet_acct_status() {
		return wallet_acct_status;
	}
	public void setWallet_acct_status(Character wallet_acct_status) {
		this.wallet_acct_status = wallet_acct_status;
	}
	public Character getWallet_cshout_allowed() {
		return wallet_cshout_allowed;
	}
	public void setWallet_cshout_allowed(Character wallet_cshout_allowed) {
		this.wallet_cshout_allowed = wallet_cshout_allowed;
	}
	public BigDecimal getWallet_limit_amt() {
		return wallet_limit_amt;
	}
	public void setWallet_limit_amt(BigDecimal wallet_limit_amt) {
		this.wallet_limit_amt = wallet_limit_amt;
	}
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getUser_first_name() {
		return user_first_name;
	}
	public void setUser_first_name(String user_first_name) {
		this.user_first_name = user_first_name;
	}
	public String getUser_last_name() {
		return user_last_name;
	}
	public void setUser_last_name(String user_last_name) {
		this.user_last_name = user_last_name;
	}
	public String getUser_address1() {
		return user_address1;
	}
	public void setUser_address1(String user_address1) {
		this.user_address1 = user_address1;
	}
	public String getUser_address2() {
		return user_address2;
	}
	public void setUser_address2(String user_address2) {
		this.user_address2 = user_address2;
	}
	public String getUser_city() {
		return user_city;
	}
	public void setUser_city(String user_city) {
		this.user_city = user_city;
	}
	public String getUser_district() {
		return user_district;
	}
	public void setUser_district(String user_district) {
		this.user_district = user_district;
	}
	public String getUser_state() {
		return user_state;
	}
	public void setUser_state(String user_state) {
		this.user_state = user_state;
	}
	public String getUser_country() {
		return user_country;
	}
	public void setUser_country(String user_country) {
		this.user_country = user_country;
	}
	public String getUser_pincode() {
		return user_pincode;
	}
	public void setUser_pincode(String user_pincode) {
		this.user_pincode = user_pincode;
	}
	public String getMobile_num() {
		return mobile_num;
	}
	public void setMobile_num(String mobile_num) {
		this.mobile_num = mobile_num;
	}
	public String getEmail_id() {
		return email_id;
	}
	public void setEmail_id(String email_id) {
		this.email_id = email_id;
	}
	public String getEnroll_date() {
		return enroll_date;
	}
	public void setEnroll_date(String enroll_date) {
		this.enroll_date = enroll_date;
	}
	public String getUser_category() {
		return user_category;
	}
	public void setUser_category(String user_category) {
		this.user_category = user_category;
	}
	public String getUser_category_desc() {
		return user_category_desc;
	}
	public void setUser_category_desc(String user_category_desc) {
		this.user_category_desc = user_category_desc;
	}
	public String getAadhaar_no() {
		return aadhaar_no;
	}
	public void setAadhaar_no(String aadhaar_no) {
		this.aadhaar_no = aadhaar_no;
	}
	public String getBlock_name() {
		return block_name;
	}
	public void setBlock_name(String block_name) {
		this.block_name = block_name;
	}
	public String getActive_from_date() {
		return active_from_date;
	}
	public void setActive_from_date(String active_from_date) {
		this.active_from_date = active_from_date;
	}
	public String getInactive_from_date() {
		return inactive_from_date;
	}
	public void setInactive_from_date(String inactive_from_date) {
		this.inactive_from_date = inactive_from_date;
	}
	public String getUser_status() {
		return user_status;
	}
	public void setUser_status(String user_status) {
		this.user_status = user_status;
	}
	public String getCreated_at() {
		return created_at;
	}
	public void setCreated_at(String created_at) {
		this.created_at = created_at;
	}
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	public String getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(String last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	
		
}
