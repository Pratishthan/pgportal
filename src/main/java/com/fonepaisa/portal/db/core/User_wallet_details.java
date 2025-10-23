package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;


@Entity
@Table(name = "USER_WALLET_DETAILS")
public class User_wallet_details implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -8354809053544743374L;
	private String user_instn_Id;         
	private String user_Id;
	private String fmt_user_id;
	private String disable_flg;
	private String user_uid;
	private String u_passwd;
	private String passwd_salt;
	private String t_passwd;
	private String primary_dev_id;
	private String last_login_dev_type;
	private String last_login_dev_id;
	private Date last_login_date_time;
	private Long no_of_invalid_attempts;
	private Long no_of_invalid_otp_attempts;
	private Date active_from_date;
	private Date inactive_from_date;
	private Date last_passwd_change_date;
	private String new_user_flag;
	private String force_passwd_change_flag;
	private String old_passwords;
	private String user_first_name;
	private String user_last_name;
	private String user_address1;
	private String user_address2;
	private String user_city;
	private String user_state;
	private String user_country;
	private String user_pincode;
	private String lang_code;
	private String secret_ques;
	private String secret_ans;
	private String mobile_num;
	private String email_id;
	private String last_login_sess_id;
	private String roles;
	private Date enroll_date;
	private String store_id;
	private String tnc_status;
	private String lang;
	private byte[] preferences;
	private String hotp_key;
	private String verified_hotps;
	private String user_category;
	private String user_category_desc;
	private String aadhaar_no;
	private String user_district="";
	private String block_name="";
	private String wallet_acct_id;
	private String bank_acct_id;
	private String wallet_fmt_id;
	private String account_name;
	private Double acct_bal;
	private Character acct_bal_dr_cr_ind;
	private Double cash_back_bal;
	private Double bonus_bal;
	private Double total_credit_amt;
	private Double hold_bal;
	private Date last_tran_date;
	private Date dormant_date;
	private Character dormant_flg;
	private Date acct_open_date;
	private Character acct_status;
	private String additional_dtl;
	private String bill_id;
	private Character cshout_allowed_flg;
	private Double limit_amt;
	private Character limit_amt_dr_cr_ind;
	private Date last_limit_reset_date;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	

	@Id
	@Column(name = "USER_INSTN_ID")
	public String getUser_instn_Id() {
		return user_instn_Id;
	}
	public void setUser_instn_Id(String user_instn_Id) {
		this.user_instn_Id = user_instn_Id;
	}
	@Id
	@Column(name = "USER_ID")
	public String getUser_Id() {
		return user_Id;
	}
	public void setUser_Id(String user_Id) {
		this.user_Id = user_Id;
	}
	@Column(name = "fmt_user_id")
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	@Column(name = "disable_flg")
	public String getDisable_flg() {
		return disable_flg;
	}
	public void setDisable_flg(String disable_flg) {
		this.disable_flg = disable_flg;
	}
	@Column(name = "user_uid")
	public String getUser_uid() {
		return user_uid;
	}
	public void setUser_uid(String user_uid) {
		this.user_uid = user_uid;
	}
	@Column(name = "u_passwd")
	public String getU_passwd() {
		return u_passwd;
	}
	public void setU_passwd(String u_passwd) {
		this.u_passwd = u_passwd;
	}
	@Column(name = "passwd_salt")
	public String getPasswd_salt() {
		return passwd_salt;
	}
	public void setPasswd_salt(String passwd_salt) {
		this.passwd_salt = passwd_salt;
	}
	@Column(name = "t_passwd")
	public String getT_passwd() {
		return t_passwd;
	}
	public void setT_passwd(String t_passwd) {
		this.t_passwd = t_passwd;
	}
	@Column(name = "primary_dev_id")
	public String getPrimary_dev_id() {
		return primary_dev_id;
	}
	public void setPrimary_dev_id(String primary_dev_id) {
		this.primary_dev_id = primary_dev_id;
	}
	@Column(name = "last_login_dev_type")
	public String getLast_login_dev_type() {
		return last_login_dev_type;
	}
	public void setLast_login_dev_type(String last_login_dev_type) {
		this.last_login_dev_type = last_login_dev_type;
	}
	@Column(name = "last_login_dev_id")
	public String getLast_login_dev_id() {
		return last_login_dev_id;
	}
	public void setLast_login_dev_id(String last_login_dev_id) {
		this.last_login_dev_id = last_login_dev_id;
	}
	@Column(name = "last_login_date_time")
	public Date getLast_login_date_time() {
		return last_login_date_time;
	}
	public void setLast_login_date_time(Date last_login_date_time) {
		this.last_login_date_time = last_login_date_time;
	}
	@Column(name = "no_of_invalid_attempts")
	public Long getNo_of_invalid_attempts() {
		return no_of_invalid_attempts;
	}
	public void setNo_of_invalid_attempts(Long no_of_invalid_attempts) {
		this.no_of_invalid_attempts = no_of_invalid_attempts;
	}
	@Column(name = "no_of_invalid_otp_attempts")
	public Long getNo_of_invalid_otp_attempts() {
		return no_of_invalid_otp_attempts;
	}
	public void setNo_of_invalid_otp_attempts(Long no_of_invalid_otp_attempts) {
		this.no_of_invalid_otp_attempts = no_of_invalid_otp_attempts;
	}
	@Column(name = "active_from_date")
	public Date getActive_from_date() {
		return active_from_date;
	}
	public void setActive_from_date(Date active_from_date) {
		this.active_from_date = active_from_date;
	}
	@Column(name = "inactive_from_date")
	public Date getInactive_from_date() {
		return inactive_from_date;
	}
	public void setInactive_from_date(Date inactive_from_date) {
		this.inactive_from_date = inactive_from_date;
	}
	@Column(name = "last_passwd_change_date")
	public Date getLast_passwd_change_date() {
		return last_passwd_change_date;
	}
	public void setLast_passwd_change_date(Date last_passwd_change_date) {
		this.last_passwd_change_date = last_passwd_change_date;
	}
	@Column(name = "new_user_flag")
	public String getNew_user_flag() {
		return new_user_flag;
	}
	public void setNew_user_flag(String new_user_flag) {
		this.new_user_flag = new_user_flag;
	}
	@Column(name = "force_passwd_change_flag")
	public String getForce_passwd_change_flag() {
		return force_passwd_change_flag;
	}
	public void setForce_passwd_change_flag(String force_passwd_change_flag) {
		this.force_passwd_change_flag = force_passwd_change_flag;
	}
	@Column(name = "old_passwords")
	public String getOld_passwords() {
		return old_passwords;
	}
	public void setOld_passwords(String old_passwords) {
		this.old_passwords = old_passwords;
	}
	@Column(name = "user_first_name")
	public String getUser_first_name() {
		return user_first_name;
	}
	public void setUser_first_name(String user_first_name) {
		this.user_first_name = user_first_name;
	}
	@Column(name = "user_last_name")
	public String getUser_last_name() {
		return user_last_name;
	}
	public void setUser_last_name(String user_last_name) {
		this.user_last_name = user_last_name;
	}
	@Column(name = "user_address1")
	public String getUser_address1() {
		return user_address1;
	}
	public void setUser_address1(String user_address1) {
		this.user_address1 = user_address1;
	}
	@Column(name = "user_address2")
	public String getUser_address2() {
		return user_address2;
	}
	public void setUser_address2(String user_address2) {
		this.user_address2 = user_address2;
	}
	@Column(name = "user_city")
	public String getUser_city() {
		return user_city;
	}
	public void setUser_city(String user_city) {
		this.user_city = user_city;
	}
	@Column(name = "user_state")
	public String getUser_state() {
		return user_state;
	}
	public void setUser_state(String user_state) {
		this.user_state = user_state;
	}
	@Column(name = "user_country")
	public String getUser_country() {
		return user_country;
	}
	public void setUser_country(String user_country) {
		this.user_country = user_country;
	}
	@Column(name = "user_pincode")
	public String getUser_pincode() {
		return user_pincode;
	}
	public void setUser_pincode(String user_pincode) {
		this.user_pincode = user_pincode;
	}
	@Column(name = "lang_code")
	public String getLang_code() {
		return lang_code;
	}
	public void setLang_code(String lang_code) {
		this.lang_code = lang_code;
	}
	@Column(name = "secret_ques")
	public String getSecret_ques() {
		return secret_ques;
	}
	public void setSecret_ques(String secret_ques) {
		this.secret_ques = secret_ques;
	}
	@Column(name = "secret_ans")
	public String getSecret_ans() {
		return secret_ans;
	}
	public void setSecret_ans(String secret_ans) {
		this.secret_ans = secret_ans;
	}
	@Column(name = "mobile_num")
	public String getMobile_num() {
		return mobile_num;
	}
	public void setMobile_num(String mobile_num) {
		this.mobile_num = mobile_num;
	}
	@Column(name = "email_id")
	public String getEmail_id() {
		return email_id;
	}
	public void setEmail_id(String email_id) {
		this.email_id = email_id;
	}
	@Column(name = "last_login_sess_id")
	public String getLast_login_sess_id() {
		return last_login_sess_id;
	}
	public void setLast_login_sess_id(String last_login_sess_id) {
		this.last_login_sess_id = last_login_sess_id;
	}
	@Column(name = "roles")
	public String getRoles() {
		return roles;
	}
	public void setRoles(String roles) {
		this.roles = roles;
	}
	@Column(name = "enroll_date")
	public Date getEnroll_date() {
		return enroll_date;
	}
	public void setEnroll_date(Date enroll_date) {
		this.enroll_date = enroll_date;
	}
	@Column(name = "store_id")
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	@Column(name = "tnc_status")
	public String getTnc_status() {
		return tnc_status;
	}
	public void setTnc_status(String tnc_status) {
		this.tnc_status = tnc_status;
	}
	@Column(name = "lang")
	public String getLang() {
		return lang;
	}
	public void setLang(String lang) {
		this.lang = lang;
	}
	@Column(name = "preferences")
	public byte[] getPreferences() {
		return preferences;
	}
	public void setPreferences(byte[] preferences) {
		this.preferences = preferences;
	}
	@Column(name = "hotp_key")
	public String getHotp_key() {
		return hotp_key;
	}
	public void setHotp_key(String hotp_key) {
		this.hotp_key = hotp_key;
	}
	@Column(name = "verified_hotps")
	public String getVerified_hotps() {
		return verified_hotps;
	}
	public void setVerified_hotps(String verified_hotps) {
		this.verified_hotps = verified_hotps;
	}
	@Column(name="user_category")
	public String getUser_category() {
		return user_category;
	}
	public void setUser_category(String user_category) {
		this.user_category = user_category;
	}
	@Column(name="user_category_desc")
	public String getUser_category_desc() {
		return user_category_desc;
	}
	public void setUser_category_desc(String user_category_desc) {
		this.user_category_desc = user_category_desc;
	}
	@Column(name="aadhaar_no")
	public String getAadhaar_no() {
		return aadhaar_no;
	}
	public void setAadhaar_no(String aadhaar_no) {
		this.aadhaar_no = aadhaar_no;
	}
	@Column(name = "user_district")
	public String getUser_district() {
		return user_district;
	}
	public void setUser_district(String user_district) {
		this.user_district = user_district;
	}
	@Column(name = "block_name")
	public String getBlock_name() {
		return block_name;
	}
	public void setBlock_name(String block_name) {
		this.block_name = block_name;
	}
	@Id
	@Column(name = "wallet_acct_id")
	public String getWallet_acct_id() {
		return wallet_acct_id;
	}
	public void setWallet_acct_id(String wallet_acct_id) {
		this.wallet_acct_id = wallet_acct_id;
	}
	@Column(name = "bank_acct_id")
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}
	@Column(name = "wallet_fmt_id")
	public String getWallet_fmt_id() {
		return wallet_fmt_id;
	}
	public void setWallet_fmt_id(String wallet_fmt_id) {
		this.wallet_fmt_id = wallet_fmt_id;
	}
	@Column(name = "account_name")
	public String getAccount_name() {
		return account_name;
	}
	public void setAccount_name(String account_name) {
		this.account_name = account_name;
	}
	@Column(name = "acct_bal")
	public Double getAcct_bal() {
		return acct_bal;
	}
	public void setAcct_bal(Double acct_bal) {
		this.acct_bal = acct_bal;
	}
	@Column(name = "acct_bal_dr_cr_ind")
	public Character getAcct_bal_dr_cr_ind() {
		return acct_bal_dr_cr_ind;
	}
	public void setAcct_bal_dr_cr_ind(Character acct_bal_dr_cr_ind) {
		this.acct_bal_dr_cr_ind = acct_bal_dr_cr_ind;
	}
	@Column(name = "cash_back_bal")
	public Double getCash_back_bal() {
		return cash_back_bal;
	}
	public void setCash_back_bal(Double cash_back_bal) {
		this.cash_back_bal = cash_back_bal;
	}
	@Column(name = "bonus_bal")
	public Double getBonus_bal() {
		return bonus_bal;
	}
	public void setBonus_bal(Double bonus_bal) {
		this.bonus_bal = bonus_bal;
	}
	@Column(name = "total_credit_amt")
	public Double getTotal_credit_amt() {
		return total_credit_amt;
	}
	public void setTotal_credit_amt(Double total_credit_amt) {
		this.total_credit_amt = total_credit_amt;
	}
	@Column(name = "hold_bal")
	public Double getHold_bal() {
		return hold_bal;
	}
	public void setHold_bal(Double hold_bal) {
		this.hold_bal = hold_bal;
	}
	@Column(name = "last_tran_date")
	public Date getLast_tran_date() {
		return last_tran_date;
	}
	public void setLast_tran_date(Date last_tran_date) {
		this.last_tran_date = last_tran_date;
	}
	@Column(name = "dormant_date")
	public Date getDormant_date() {
		return dormant_date;
	}
	public void setDormant_date(Date dormant_date) {
		this.dormant_date = dormant_date;
	}
	@Column(name = "dormant_flg")
	public Character getDormant_flg() {
		return dormant_flg;
	}
	public void setDormant_flg(Character dormant_flg) {
		this.dormant_flg = dormant_flg;
	}
	@Column(name = "acct_open_date")
	public Date getAcct_open_date() {
		return acct_open_date;
	}
	public void setAcct_open_date(Date acct_open_date) {
		this.acct_open_date = acct_open_date;
	}
	@Column(name = "acct_status")
	public Character getAcct_status() {
		return acct_status;
	}
	public void setAcct_status(Character acct_status) {
		this.acct_status = acct_status;
	}
	@Column(name = "additional_dtl")
	public String getAdditional_dtl() {
		return additional_dtl;
	}
	public void setAdditional_dtl(String additional_dtl) {
		this.additional_dtl = additional_dtl;
	}
	@Column(name = "bill_id")
	public String getBill_id() {
		return bill_id;
	}
	public void setBill_id(String bill_id) {
		this.bill_id = bill_id;
	}
	@Column(name = "cshout_allowed_flg")
	public Character getCshout_allowed_flg() {
		return cshout_allowed_flg;
	}
	public void setCshout_allowed_flg(Character cshout_allowed_flg) {
		this.cshout_allowed_flg = cshout_allowed_flg;
	}
	@Column(name = "limit_amt")
	public Double getLimit_amt() {
		return limit_amt;
	}
	public void setLimit_amt(Double limit_amt) {
		this.limit_amt = limit_amt;
	}
	@Column(name = "limit_amt_dr_cr_ind")
	public Character getLimit_amt_dr_cr_ind() {
		return limit_amt_dr_cr_ind;
	}
	public void setLimit_amt_dr_cr_ind(Character limit_amt_dr_cr_ind) {
		this.limit_amt_dr_cr_ind = limit_amt_dr_cr_ind;
	}
	@Column(name = "last_limit_reset_date")
	public Date getLast_limit_reset_date() {
		return last_limit_reset_date;
	}
	public void setLast_limit_reset_date(Date last_limit_reset_date) {
		this.last_limit_reset_date = last_limit_reset_date;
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
	
}
