package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;

import com.fonepaisa.portal.common.PortalSession;

@Entity
@Table(name = "CONSUMER_MASTER_TABLE")
public class Consumer_Master_Table extends TimestampFields implements Serializable{

    private static final long serialVersionUID = 1L;

    private String user_id;
    private String instn_id;
    private String fmt_user_id;
    private String mobile_no;
    private Date dob;
    private Character gender;
    private String email_id;
    private String virtual_addr;
    private Double geo_loc_long;
    private Double geo_loc_lat;
    private String comm_preference;
    private String default_payment_addr_type;
    private String default_payment_address;
    private String cashout_account_no;
    private String cashout_bank_ifsc_code;
    private String cashout_acct_name;
    private String nick_name;
    private Double sms_tran_limit;
    private Double two_fa_floor_limit;
    private Double three_fa_floor_limit;
    private Double daily_limit;
    private String consumer_category;
    private Character geo_fencing_check_enabled;
    private Date geo_fencing_disabled_upto;
    private Character verified_flg;
    private String email_verified;
    private String app_downloaded;
    
    @Id
	@Column(name = "user_id")
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	@Id
	@Column(name = "instn_id")
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Column(name = "fmt_user_id")
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	@Column(name = "mobile_no")
	public String getMobile_no() {
		return mobile_no;
	}
	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}
	@Column(name = "dob")
	public Date getDob() {
		return dob;
	}
	public void setDob(Date dob) {
		this.dob = dob;
	}
	@Column(name = "gender")
	public Character getGender() {
		return gender;
	}
	public void setGender(Character gender) {
		this.gender = gender;
	}
	@Column(name = "email_id")
	public String getEmail_id() {
		return email_id;
	}
	public void setEmail_id(String email_id) {
		this.email_id = email_id;
	}
	@Column(name = "virtual_addr")
	public String getVirtual_addr() {
		return virtual_addr;
	}
	public void setVirtual_addr(String virtual_addr) {
		this.virtual_addr = virtual_addr;
	}
	@Column(name = "geo_loc_long")
	public Double getGeo_loc_long() {
		return geo_loc_long;
	}
	public void setGeo_loc_long(Double geo_loc_long) {
		this.geo_loc_long = geo_loc_long;
	}
	@Column(name = "geo_loc_lat")
	public Double getGeo_loc_lat() {
		return geo_loc_lat;
	}
	public void setGeo_loc_lat(Double geo_loc_lat) {
		this.geo_loc_lat = geo_loc_lat;
	}
	@Column(name = "comm_preference")
	public String getComm_preference() {
		return comm_preference;
	}
	public void setComm_preference(String comm_preference) {
		this.comm_preference = comm_preference;
	}
	@Column(name = "default_payment_addr_type")
	public String getDefault_payment_addr_type() {
		return default_payment_addr_type;
	}
	public void setDefault_payment_addr_type(String default_payment_addr_type) {
		this.default_payment_addr_type = default_payment_addr_type;
	}
	@Column(name = "default_payment_address")
	public String getDefault_payment_address() {
		return default_payment_address;
	}
	public void setDefault_payment_address(String default_payment_address) {
		this.default_payment_address = default_payment_address;
	}
	@Column(name = "cashout_account_no")
	public String getCashout_account_no() {
		return cashout_account_no;
	}
	public void setCashout_account_no(String cashout_account_no) {
		this.cashout_account_no = cashout_account_no;
	}
	@Column(name = "cashout_bank_ifsc_code")
	public String getCashout_bank_ifsc_code() {
		return cashout_bank_ifsc_code;
	}
	public void setCashout_bank_ifsc_code(String cashout_bank_ifsc_code) {
		this.cashout_bank_ifsc_code = cashout_bank_ifsc_code;
	}
	@Column(name = "cashout_acct_name")
	public String getCashout_acct_name() {
		return cashout_acct_name;
	}
	public void setCashout_acct_name(String cashout_acct_name) {
		this.cashout_acct_name = cashout_acct_name;
	}
	@Column(name = "nick_name")
	public String getNick_name() {
		return nick_name;
	}
	public void setNick_name(String nick_name) {
		this.nick_name = nick_name;
	}
	@Column(name = "sms_tran_limit")
	public Double getSms_tran_limit() {
		return sms_tran_limit;
	}
	public void setSms_tran_limit(Double sms_tran_limit) {
		this.sms_tran_limit = sms_tran_limit;
	}
	@Column(name = "two_fa_floor_limit")
	public Double getTwo_fa_floor_limit() {
		return two_fa_floor_limit;
	}
	public void setTwo_fa_floor_limit(Double two_fa_floor_limit) {
		this.two_fa_floor_limit = two_fa_floor_limit;
	}
	@Column(name = "three_fa_floor_limit")
	public Double getThree_fa_floor_limit() {
		return three_fa_floor_limit;
	}
	public void setThree_fa_floor_limit(Double three_fa_floor_limit) {
		this.three_fa_floor_limit = three_fa_floor_limit;
	}
	@Column(name = "daily_limit")
	public Double getDaily_limit() {
		return daily_limit;
	}
	public void setDaily_limit(Double daily_limit) {
		this.daily_limit = daily_limit;
	}
	@Column(name = "consumer_category")
	public String getConsumer_category() {
		return consumer_category;
	}
	public void setConsumer_category(String consumer_category) {
		this.consumer_category = consumer_category;
	}
	@Column(name = "geo_fencing_check_enabled")
	public Character getGeo_fencing_check_enabled() {
		return geo_fencing_check_enabled;
	}
	public void setGeo_fencing_check_enabled(Character geo_fencing_check_enabled) {
		this.geo_fencing_check_enabled = geo_fencing_check_enabled;
	}
	@Column(name = "geo_fencing_disabled_upto")
	public Date getGeo_fencing_disabled_upto() {
		return geo_fencing_disabled_upto;
	}
	public void setGeo_fencing_disabled_upto(Date geo_fencing_disabled_upto) {
		this.geo_fencing_disabled_upto = geo_fencing_disabled_upto;
	}
	@Column(name = "verified_flg")
	public Character getVerified_flg() {
		return verified_flg;
	}
	public void setVerified_flg(Character verified_flg) {
		this.verified_flg = verified_flg;
	}
	@Column(name = "email_verified")
	public String getEmail_verified() {
		return email_verified;
	}
	public void setEmail_verified(String email_verified) {
		this.email_verified = email_verified;
	}
	@Column(name = "app_downloaded")
	public String getApp_downloaded() {
		return app_downloaded;
	}
	public void setApp_downloaded(String app_downloaded) {
		this.app_downloaded = app_downloaded;
	}
    
	
	public static Consumer_Master_Table fetchConsumer(PortalSession portalSession,String instn_id,String user_id) {
		Criteria criteria = portalSession.getCoreSession().createCriteria(Consumer_Master_Table.class);
        criteria.add(Restrictions.eq("user_id",user_id));
        criteria.add(Restrictions.eq("instn_id",instn_id));
        Consumer_Master_Table rec= (Consumer_Master_Table) criteria.uniqueResult();
		return rec;
	}
    
}