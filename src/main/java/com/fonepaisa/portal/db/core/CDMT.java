package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Blob;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

@Entity
@Table(name = "DEVICE_MANAGEMENT_TABLE")
public class CDMT implements Serializable{ 
	private static final long serialVersionUID = 885L;
	private String dev_owner_instn_id;
	private String dev_id;
	private Character dev_disable_flg;
	private Character dev_type;
	private String dev_pub_key;
	private Date key_expiry_date;
	private String dev_last_pub_key;
	private Date last_key_expiry_date;
	private Character printer_attach_flg;
	private Character scanner_attach_flg;
	private String app_ver_id;
	private String store_id;
	private String device_disable_reason_code;
	private String disable_case_id;
	private Date last_recon_date;
	private String last_recon_id;
	private String android_dev_id;
	private Character deleted_flg;
	private Character hashing_implemented;
	private Character repeat_implemented;
	private Character reversal_implemented;
	private Character device_app_type;
	private Date inactive_from_date;
	private Date active_from_date;
	private Blob preferences;
	private String notification_id;
	private String user_id;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	private Integer mod_count;
	@Id
	@Column(name = "dev_owner_instn_id") 
	public String getDev_owner_instn_id() {
		return dev_owner_instn_id;
	}
	public void setDev_owner_instn_id(String dev_owner_instn_id) {
		this.dev_owner_instn_id = dev_owner_instn_id;
	}
	@Id
	@Column(name = "dev_id") 
	public String getDev_id() {
		return dev_id;
	}
	public void setDev_id(String dev_id) {
		this.dev_id = dev_id;
	}
	@Column(name = "dev_disable_flg") 
	public Character getDev_disable_flg() {
		return dev_disable_flg;
	}
	public void setDev_disable_flg(Character dev_disable_flg) {
		this.dev_disable_flg = dev_disable_flg;
	}
	@Column(name = "dev_type") 
	public Character getDev_type() {
		return dev_type;
	}
	public void setDev_type(Character dev_type) {
		this.dev_type = dev_type;
	}
	@Column(name = "dev_pub_key") 
	public String getDev_pub_key() {
		return dev_pub_key;
	}
	public void setDev_pub_key(String dev_pub_key) {
		this.dev_pub_key = dev_pub_key;
	}
	@Column(name = "key_expiry_date") 
	public Date getKey_expiry_date() {
		return key_expiry_date;
	}
	public void setKey_expiry_date(Date key_expiry_date) {
		this.key_expiry_date = key_expiry_date;
	}
	@Column(name = "dev_last_pub_key") 
	public String getDev_last_pub_key() {
		return dev_last_pub_key;
	}
	public void setDev_last_pub_key(String dev_last_pub_key) {
		this.dev_last_pub_key = dev_last_pub_key;
	}
	@Column(name = "last_key_expiry_date") 
	public Date getLast_key_expiry_date() {
		return last_key_expiry_date;
	}
	public void setLast_key_expiry_date(Date last_key_expiry_date) {
		this.last_key_expiry_date = last_key_expiry_date;
	}
	@Column(name = "printer_attach_flg") 
	public Character getPrinter_attach_flg() {
		return printer_attach_flg;
	}
	public void setPrinter_attach_flg(Character printer_attach_flg) {
		this.printer_attach_flg = printer_attach_flg;
	}
	@Column(name = "scanner_attach_flg") 
	public Character getScanner_attach_flg() {
		return scanner_attach_flg;
	}
	public void setScanner_attach_flg(Character scanner_attach_flg) {
		this.scanner_attach_flg = scanner_attach_flg;
	}
	@Column(name = "app_ver_id") 
	public String getApp_ver_id() {
		return app_ver_id;
	}
	public void setApp_ver_id(String app_ver_id) {
		this.app_ver_id = app_ver_id;
	}
	@Column(name = "store_id") 
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	@Column(name = "device_disable_reason_code") 
	public String getDevice_disable_reason_code() {
		return device_disable_reason_code;
	}
	public void setDevice_disable_reason_code(String device_disable_reason_code) {
		this.device_disable_reason_code = device_disable_reason_code;
	}
	@Column(name = "disable_case_id") 
	public String getDisable_case_id() {
		return disable_case_id;
	}
	public void setDisable_case_id(String disable_case_id) {
		this.disable_case_id = disable_case_id;
	}
	@Column(name = "last_recon_date") 
	public Date getLast_recon_date() {
		return last_recon_date;
	}
	public void setLast_recon_date(Date last_recon_date) {
		this.last_recon_date = last_recon_date;
	}
	@Column(name = "last_recon_id") 
	public String getLast_recon_id() {
		return last_recon_id;
	}
	public void setLast_recon_id(String last_recon_id) {
		this.last_recon_id = last_recon_id;
	}
	@Column(name = "android_dev_id") 
	public String getAndroid_dev_id() {
		return android_dev_id;
	}
	public void setAndroid_dev_id(String android_dev_id) {
		this.android_dev_id = android_dev_id;
	}
	@Column(name = "deleted_flg") 
	public Character getDeleted_flg() {
		return deleted_flg;
	}
	public void setDeleted_flg(Character deleted_flg) {
		this.deleted_flg = deleted_flg;
	}
	@Column(name = "hashing_implemented") 
	public Character getHashing_implemented() {
		return hashing_implemented;
	}
	public void setHashing_implemented(Character hashing_implemented) {
		this.hashing_implemented = hashing_implemented;
	}
	@Column(name = "repeat_implemented") 
	public Character getRepeat_implemented() {
		return repeat_implemented;
	}
	public void setRepeat_implemented(Character repeat_implemented) {
		this.repeat_implemented = repeat_implemented;
	}
	@Column(name = "reversal_implemented") 
	public Character getReversal_implemented() {
		return reversal_implemented;
	}
	public void setReversal_implemented(Character reversal_implemented) {
		this.reversal_implemented = reversal_implemented;
	}
	@Column(name = "device_app_type") 
	public Character getDevice_app_type() {
		return device_app_type;
	}
	public void setDevice_app_type(Character device_app_type) {
		this.device_app_type = device_app_type;
	}
	@Column(name = "inactive_from_date") 
	public Date getInactive_from_date() {
		return inactive_from_date;
	}
	public void setInactive_from_date(Date inactive_from_date) {
		this.inactive_from_date = inactive_from_date;
	}
	@Column(name = "active_from_date") 
	public Date getActive_from_date() {
		return active_from_date;
	}
	public void setActive_from_date(Date active_from_date) {
		this.active_from_date = active_from_date;
	}
	@Column(name = "preferences") 
	public Blob getPreferences() {
		return preferences;
	}
	public void setPreferences(Blob preferences) {
		this.preferences = preferences;
	}
	@Column(name = "notification_id") 
	public String getNotification_id() {
		return notification_id;
	}
	public void setNotification_id(String notification_id) {
		this.notification_id = notification_id;
	}
	@Column(name = "user_id") 
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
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
	@Column(name = "mod_count") 
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	
}
