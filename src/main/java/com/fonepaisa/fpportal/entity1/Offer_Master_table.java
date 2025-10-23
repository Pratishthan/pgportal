package com.fonepaisa.fpportal.entity1;

import java.io.Serializable;
import java.util.Date;
import java.util.ArrayList;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;



import java.sql.Blob;


@Entity
@Table(name = "OFFER_MASTER")
public class Offer_Master_table implements Serializable {
	
	private String offer_id;
	private String merchant_id;
	private String merchant_name;
	private String offer_desc;
	private Date start_date;
	private Date end_date;
	private String offer_terms;
	private String offer_details;
	private String call_number;
	
	private String offer_category;
	private String share_link;
	private Blob image_s;
	private Blob image_m;
	private Blob image_l;
	private String remarks;
	private String discount;
	private String offer_created_by;
	private String creator_instn;
	private Date offer_created_date;
	private String verified_by;

	private String verifier_instn;
	private Date offer_verified_date;
	private String last_update_by;
	private String last_update_instn;
	private Date last_update_date;
	private String offer_status;
	private int mod_count;
	
	
	
	@Id
	@Column(name="OFFER_ID")
	public String getOffer_id() {
		return offer_id;
	}
	public void setOffer_id(String offer_id) {
		this.offer_id = offer_id;
	}
	
	@Column(name="MERCHANT_ID")
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	
	@Column(name="MERCHANT_NAME")
	public String getMerchant_name() {
		return merchant_name;
	}
	public void setMerchant_name(String merchant_name) {
		this.merchant_name = merchant_name;
	}
	
	@Column(name="OFFER_DESC")
	public String getOffer_desc() {
		return offer_desc;
	}
	public void setOffer_desc(String offer_desc) {
		this.offer_desc = offer_desc;
	}
	
	@Column(name="START_DATE")
	public Date getStart_date() {
		return start_date;
	}
	public void setStart_date(Date start_date) {
		this.start_date = start_date;
	}
	
	@Column(name="END_DATE")
	public Date getEnd_date() {
		return end_date;
	}
	public void setEnd_date(Date end_date) {
		this.end_date = end_date;
	}
	
	@Column(name="OFFER_TERMS")
	public String getOffer_terms() {
		return offer_terms;
	}
	public void setOffer_terms(String offer_terms) {
		this.offer_terms = offer_terms;
	}
	
	@Column(name="OFFER_DETAILS")
	public String getOffer_details() {
		return offer_details;
	}
	public void setOffer_details(String offer_details) {
		this.offer_details = offer_details;
	}
	
	@Column(name="CALL_NUMBER")
	public String getCall_number() {
		return call_number;
	}
	public void setCall_number(String call_number) {
		this.call_number = call_number;
	}
	
	@Column(name="OFFER_CATEGORY")
	public String getOffer_category() {
		return offer_category;
	}
	public void setOffer_category(String offer_category) {
		this.offer_category = offer_category;
	}
	
	@Column(name="SHARE_LINK")
	public String getShare_link() {
		return share_link;
	}
	public void setShare_link(String share_link) {
		this.share_link = share_link;
	}

	@Column(name="IMAGE_S")
	public Blob getImage_s() {
		return image_s;
	}
	public void setImage_s(Blob image_s) {
		this.image_s = image_s;
	}
	
	@Column(name="IMAGE_M")
	public Blob getImage_m() {
		return image_m;
	}
	public void setImage_m(Blob image_m) {
		this.image_m = image_m;
	}
	
	@Column(name="IMAGE_L")
	public Blob getImage_l() {
		return image_l;
	}
	public void setImage_l(Blob image_l) {
		this.image_l = image_l;
	}
	
	@Column(name="REMARKS")
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	
	@Column(name="DISCOUNT")
	public String getDiscount() {
		return discount;
	}
	public void setDiscount(String discount) {
		this.discount = discount;
	}
	
	@Column(name="CREATED_BY")
	public String getOffer_created_by() {
		return offer_created_by;
	}
	public void setOffer_created_by(String offer_created_by) {
		this.offer_created_by = offer_created_by;
	}
	
	@Column(name="CREATOR_INSTN")
	public String getCreator_instn() {
		return creator_instn;
	}
	public void setCreator_instn(String creator_instn) {
		this.creator_instn = creator_instn;
	}
	
	@Column(name="CREATED_DATE")
	public Date getOffer_created_date() {
		return offer_created_date;
	}
	public void setOffer_created_date(Date offer_created_date) {
		this.offer_created_date = offer_created_date;
	}
	
	@Column(name="VERIFIED_BY")
	public String getVerified_by() {
		return verified_by;
	}
	public void setVerified_by(String verified_by) {
		this.verified_by = verified_by;
	}
	
	@Column(name="VERIFIER_INSTN")
	public String getVerifier_instn() {
		return verifier_instn;
	}
	public void setVerifier_instn(String verifier_instn) {
		this.verifier_instn = verifier_instn;
	}
	
	@Column(name="VERIFIED_DATE")
	public Date getOffer_verified_date() {
		return offer_verified_date;
	}
	public void setOffer_verified_date(Date offer_verified_date) {
		this.offer_verified_date = offer_verified_date;
	}
	
	@Column(name="LAST_UPDATE_BY")
	public String getLast_update_by() {
		return last_update_by;
	}
	public void setLast_update_by(String last_update_by) {
		this.last_update_by = last_update_by;
	}
	
	@Column(name="LAST_UPDATE_INSTN")
	public String getLast_update_instn() {
		return last_update_instn;
	}
	public void setLast_update_instn(String last_update_instn) {
		this.last_update_instn = last_update_instn;
	}
	
	@Column(name="LAST_UPDATE_DATE")
	public Date getLast_update_date() {
		return last_update_date;
	}
	public void setLast_update_date(Date last_update_date) {
		this.last_update_date = last_update_date;
	}
	
	@Column(name="OFFER_STATUS")
	public String getOffer_status() {
		return offer_status;
	}
	public void setOffer_status(String offer_status) {
		this.offer_status = offer_status;
	}
	
	@Column(name="MOD_COUNT")
	public int getMod_count() {
		return mod_count;
	}
	public void setMod_count(int mod_count) {
		this.mod_count = mod_count;
	}
	
}
