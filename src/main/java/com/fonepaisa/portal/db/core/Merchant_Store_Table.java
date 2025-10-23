package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;
import java.util.Iterator;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.Query;

import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.exception.PortalException;

@Entity
@Table(name = "MERCHANT_STORE_TABLE")
public class Merchant_Store_Table implements Serializable{

    /**
	 * 
	 */
	private static final long serialVersionUID = -5568503027661815298L;
	private String store_id;
    private String merc_id;
    private String store_name;
    private String store_addr_line1;
    private String store_addr_line2;
    private String store_phone;
    private String store_mobile;
    private String store_email;
    private String store_contact_name;
    private String store_operation_hours;
    private String store_weekly_off;
    private String store_city;
    private String store_state;
    private String store_country;
    private String store_pin;
    private String secondary_contact_name;
    private String secondary_contact_mobile;
    private String tlic_no;
    private String sea_no;
    private String merc_reporting_group_code_1;
    private String merc_reporting_group_code_2;
    private String msa_logistics_store_flg;
    private String preferred_courier_id;
    private String allow_pickup_flg;
    private Long max_pickup_weight_gram;
    private String hds_flg;
    private Long no_of_mobile_pos;
    private String sfs_store_flg;
    private Long num_of_active_pos;
    private String instore_website_url_tmpl;
    private String instore_device_id;
    private String disable_flg;
    private Date active_from_date;
    private Date inactive_from_date;
    private String associated_logistics_store_flg;
    private String sp_courier_ac_code;
    private String delivery_boys_carry_pos_flg;
    private Date start_date_penalty_calc;
    private Double penalty_pending_collection;
    private String allow_delivery_to_hub_only;
    private String allow_digital_goods_ordering;
    private String latitude;
    private String longitude;
    private Date start_date_incentive_calc;
    private Integer mod_count;
    private String created_by;
    private Date created_at;
    private String last_edited_by;
    private Date last_edited_at;
    private String short_code;
    private String store_vpa;
    private String state_code;
    private String country_code;
    private String gstin;
    
    @Id
    @Column(name = "merc_id")
    public String getMerc_id() {
        return merc_id;
    }
    public void setMerc_id(String merc_id) {
        this.merc_id = merc_id;
    }
    @Id
    @Column(name = "store_id") 
    public String getStore_id() {
        return store_id;
    }
    public void setStore_id(String store_id) {
        this.store_id = store_id;
    }
    @Column(name = "store_name") 
    public String getStore_name() {
        return store_name;
    }
    public void setStore_name(String store_name) {
        this.store_name = store_name;
    }
    @Column(name = "store_mobile") 
    public String getStore_mobile() {
        return store_mobile;
    }
    public void setStore_mobile(String store_mobile) {
        this.store_mobile = store_mobile;
    }
	@Column(name = "store_addr_line1")
	public String getStore_addr_line1() {
		return store_addr_line1;
	}
	public void setStore_addr_line1(String store_addr_line1) {
		this.store_addr_line1 = store_addr_line1;
	}
	@Column(name = "store_addr_line2")
	public String getStore_addr_line2() {
		return store_addr_line2;
	}
	public void setStore_addr_line2(String store_addr_line2) {
		this.store_addr_line2 = store_addr_line2;
	}
	@Column(name = "store_phone")
	public String getStore_phone() {
		return store_phone;
	}
	public void setStore_phone(String store_phone) {
		this.store_phone = store_phone;
	}
	@Column(name = "store_email")
	public String getStore_email() {
		return store_email;
	}
	public void setStore_email(String store_email) {
		this.store_email = store_email;
	}
	@Column(name = "store_contact_name")
	public String getStore_contact_name() {
		return store_contact_name;
	}
	public void setStore_contact_name(String store_contact_name) {
		this.store_contact_name = store_contact_name;
	}
	@Column(name = "store_operation_hours")
	public String getStore_operation_hours() {
		return store_operation_hours;
	}
	public void setStore_operation_hours(String store_operation_hours) {
		this.store_operation_hours = store_operation_hours;
	}
	@Column(name = "store_weekly_off")
	public String getStore_weekly_off() {
		return store_weekly_off;
	}
	public void setStore_weekly_off(String store_weekly_off) {
		this.store_weekly_off = store_weekly_off;
	}
	@Column(name = "store_city")
	public String getStore_city() {
		return store_city;
	}
	public void setStore_city(String store_city) {
		this.store_city = store_city;
	}
	@Column(name = "store_state")
	public String getStore_state() {
		return store_state;
	}
	public void setStore_state(String store_state) {
		this.store_state = store_state;
	}
	@Column(name = "store_country")
	public String getStore_country() {
		return store_country;
	}
	public void setStore_country(String store_country) {
		this.store_country = store_country;
	}
	@Column(name = "store_pin")
	public String getStore_pin() {
		return store_pin;
	}
	public void setStore_pin(String store_pin) {
		this.store_pin = store_pin;
	}
	@Column(name = "secondary_contact_name")
	public String getSecondary_contact_name() {
		return secondary_contact_name;
	}
	public void setSecondary_contact_name(String secondary_contact_name) {
		this.secondary_contact_name = secondary_contact_name;
	}
	@Column(name = "secondary_contact_mobile")
	public String getSecondary_contact_mobile() {
		return secondary_contact_mobile;
	}
	public void setSecondary_contact_mobile(String secondary_contact_mobile) {
		this.secondary_contact_mobile = secondary_contact_mobile;
	}
	@Column(name = "tlic_no")
	public String getTlic_no() {
		return tlic_no;
	}
	public void setTlic_no(String tlic_no) {
		this.tlic_no = tlic_no;
	}
	@Column(name = "sea_no")
	public String getSea_no() {
		return sea_no;
	}
	public void setSea_no(String sea_no) {
		this.sea_no = sea_no;
	}
	@Column(name = "merc_reporting_group_code_1")
	public String getMerc_reporting_group_code_1() {
		return merc_reporting_group_code_1;
	}
	public void setMerc_reporting_group_code_1(String merc_reporting_group_code_1) {
		this.merc_reporting_group_code_1 = merc_reporting_group_code_1;
	}
	@Column(name = "merc_reporting_group_code_2")
	public String getMerc_reporting_group_code_2() {
		return merc_reporting_group_code_2;
	}
	public void setMerc_reporting_group_code_2(String merc_reporting_group_code_2) {
		this.merc_reporting_group_code_2 = merc_reporting_group_code_2;
	}
	@Column(name = "msa_logistics_store_flg")
	public String getMsa_logistics_store_flg() {
		return msa_logistics_store_flg;
	}
	public void setMsa_logistics_store_flg(String msa_logistics_store_flg) {
		this.msa_logistics_store_flg = msa_logistics_store_flg;
	}
	@Column(name = "preferred_courier_id")
	public String getPreferred_courier_id() {
		return preferred_courier_id;
	}
	public void setPreferred_courier_id(String preferred_courier_id) {
		this.preferred_courier_id = preferred_courier_id;
	}
	@Column(name = "allow_pickup_flg")
	public String getAllow_pickup_flg() {
		return allow_pickup_flg;
	}
	public void setAllow_pickup_flg(String allow_pickup_flg) {
		this.allow_pickup_flg = allow_pickup_flg;
	}
	@Column(name = "max_pickup_weight_gram")
	public Long getMax_pickup_weight_gram() {
		return max_pickup_weight_gram;
	}
	public void setMax_pickup_weight_gram(Long max_pickup_weight_gram) {
		this.max_pickup_weight_gram = max_pickup_weight_gram;
	}
	@Column(name = "hds_flg")
	public String getHds_flg() {
		return hds_flg;
	}
	public void setHds_flg(String hds_flg) {
		this.hds_flg = hds_flg;
	}
	@Column(name = "no_of_mobile_pos")
	public Long getNo_of_mobile_pos() {
		return no_of_mobile_pos;
	}
	public void setNo_of_mobile_pos(Long no_of_mobile_pos) {
		this.no_of_mobile_pos = no_of_mobile_pos;
	}
	@Column(name = "sfs_store_flg")
	public String getSfs_store_flg() {
		return sfs_store_flg;
	}
	public void setSfs_store_flg(String sfs_store_flg) {
		this.sfs_store_flg = sfs_store_flg;
	}
	@Column(name = "num_of_active_pos")
	public Long getNum_of_active_pos() {
		return num_of_active_pos;
	}
	public void setNum_of_active_pos(Long num_of_active_pos) {
		this.num_of_active_pos = num_of_active_pos;
	}
	@Column(name = "instore_website_url_tmpl")
	public String getInstore_website_url_tmpl() {
		return instore_website_url_tmpl;
	}
	public void setInstore_website_url_tmpl(String instore_website_url_tmpl) {
		this.instore_website_url_tmpl = instore_website_url_tmpl;
	}
	@Column(name = "instore_device_id")
	public String getInstore_device_id() {
		return instore_device_id;
	}
	public void setInstore_device_id(String instore_device_id) {
		this.instore_device_id = instore_device_id;
	}
	@Column(name = "disable_flg")
	public String getDisable_flg() {
		return disable_flg;
	}
	public void setDisable_flg(String disable_flg) {
		this.disable_flg = disable_flg;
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
	@Column(name = "associated_logistics_store_flg")
	public String getAssociated_logistics_store_flg() {
		return associated_logistics_store_flg;
	}
	public void setAssociated_logistics_store_flg(
			String associated_logistics_store_flg) {
		this.associated_logistics_store_flg = associated_logistics_store_flg;
	}
	@Column(name = "sp_courier_ac_code")
	public String getSp_courier_ac_code() {
		return sp_courier_ac_code;
	}
	public void setSp_courier_ac_code(String sp_courier_ac_code) {
		this.sp_courier_ac_code = sp_courier_ac_code;
	}
	@Column(name = "delivery_boys_carry_pos_flg")
	public String getDelivery_boys_carry_pos_flg() {
		return delivery_boys_carry_pos_flg;
	}
	public void setDelivery_boys_carry_pos_flg(String delivery_boys_carry_pos_flg) {
		this.delivery_boys_carry_pos_flg = delivery_boys_carry_pos_flg;
	}
	@Column(name = "start_date_penalty_calc")
	public Date getStart_date_penalty_calc() {
		return start_date_penalty_calc;
	}
	public void setStart_date_penalty_calc(Date start_date_penalty_calc) {
		this.start_date_penalty_calc = start_date_penalty_calc;
	}
	@Column(name = "penalty_pending_collection")
	public Double getPenalty_pending_collection() {
		return penalty_pending_collection;
	}
	public void setPenalty_pending_collection(Double penalty_pending_collection) {
		this.penalty_pending_collection = penalty_pending_collection;
	}
	@Column(name = "allow_delivery_to_hub_only")
	public String getAllow_delivery_to_hub_only() {
		return allow_delivery_to_hub_only;
	}
	public void setAllow_delivery_to_hub_only(String allow_delivery_to_hub_only) {
		this.allow_delivery_to_hub_only = allow_delivery_to_hub_only;
	}
	@Column(name = "allow_digital_goods_ordering")
	public String getAllow_digital_goods_ordering() {
		return allow_digital_goods_ordering;
	}
	public void setAllow_digital_goods_ordering(String allow_digital_goods_ordering) {
		this.allow_digital_goods_ordering = allow_digital_goods_ordering;
	}
	@Column(name = "latitude")
	public String getLatitude() {
		return latitude;
	}
	public void setLatitude(String latitude) {
		this.latitude = latitude;
	}
	@Column(name = "longitude")
	public String getLongitude() {
		return longitude;
	}
	public void setLongitude(String longitude) {
		this.longitude = longitude;
	}
	@Column(name = "start_date_incentive_calc")
	public Date getStart_date_incentive_calc() {
		return start_date_incentive_calc;
	}
	public void setStart_date_incentive_calc(Date start_date_incentive_calc) {
		this.start_date_incentive_calc = start_date_incentive_calc;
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
	@Column(name = "short_code")
	public String getShort_code() {
		return short_code;
	}
	public void setShort_code(String short_code) {
		this.short_code = short_code;
	}
	@Column(name = "store_vpa")
	public String getStore_vpa() {
		return store_vpa;
	}
	public void setStore_vpa(String store_vpa) {
		this.store_vpa = store_vpa;
	}
	
	
	@Column(name ="state_code")
	public String getState_code() {
		return state_code;
	}
	public void setState_code(String store_state_code) {
		this.state_code = store_state_code;
	}
	
	@Column(name ="country_code")
	
	public String getCountry_code() {
		return country_code;
	}
	public void setCountry_code(String store_country_code) {
		this.country_code = store_country_code;
	}
	
	
	@Column(name ="GSTIN")
	public String getGstin() {
		return gstin;
	}
	public void setGstin(String gstin) {
		this.gstin = gstin;
	}
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Merchant_Store_Table [store_id=" + store_id + ", merc_id=" + merc_id + ", store_name=" + store_name
				+ ", store_addr_line1=" + store_addr_line1 + ", store_addr_line2=" + store_addr_line2 + ", store_phone="
				+ store_phone + ", store_mobile=" + store_mobile + ", store_email=" + store_email
				+ ", store_contact_name=" + store_contact_name + ", store_operation_hours=" + store_operation_hours
				+ ", store_weekly_off=" + store_weekly_off + ", store_city=" + store_city + ", store_state="
				+ store_state + ", store_country=" + store_country + ", store_pin=" + store_pin
				+ ", secondary_contact_name=" + secondary_contact_name + ", secondary_contact_mobile="
				+ secondary_contact_mobile + ", tlic_no=" + tlic_no + ", sea_no=" + sea_no
				+ ", merc_reporting_group_code_1=" + merc_reporting_group_code_1 + ", merc_reporting_group_code_2="
				+ merc_reporting_group_code_2 + ", msa_logistics_store_flg=" + msa_logistics_store_flg
				+ ", preferred_courier_id=" + preferred_courier_id + ", allow_pickup_flg=" + allow_pickup_flg
				+ ", max_pickup_weight_gram=" + max_pickup_weight_gram + ", hds_flg=" + hds_flg + ", no_of_mobile_pos="
				+ no_of_mobile_pos + ", sfs_store_flg=" + sfs_store_flg + ", num_of_active_pos=" + num_of_active_pos
				+ ", instore_website_url_tmpl=" + instore_website_url_tmpl + ", instore_device_id=" + instore_device_id
				+ ", disable_flg=" + disable_flg + ", active_from_date=" + active_from_date + ", inactive_from_date="
				+ inactive_from_date + ", associated_logistics_store_flg=" + associated_logistics_store_flg
				+ ", sp_courier_ac_code=" + sp_courier_ac_code + ", delivery_boys_carry_pos_flg="
				+ delivery_boys_carry_pos_flg + ", start_date_penalty_calc=" + start_date_penalty_calc
				+ ", penalty_pending_collection=" + penalty_pending_collection + ", allow_delivery_to_hub_only="
				+ allow_delivery_to_hub_only + ", allow_digital_goods_ordering=" + allow_digital_goods_ordering
				+ ", latitude=" + latitude + ", longitude=" + longitude + ", start_date_incentive_calc="
				+ start_date_incentive_calc + ", mod_count=" + mod_count + ", created_by=" + created_by
				+ ", created_at=" + created_at + ", last_edited_by=" + last_edited_by + ", last_edited_at="
				+ last_edited_at + ", short_code=" + short_code + ", store_vpa=" + store_vpa + ", store_state_code="
				+ state_code + ", store_country_code=" + country_code + ", gistn=" + gstin + "]";
	}

}
