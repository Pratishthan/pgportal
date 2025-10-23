package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "pg_merchant_property_syn")
public class PG_MPT implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = -4983713339314011332L;
	private String id;
	private String display_name;
	private String image;
	private String css;
	private String payment_types;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	private String apply_conv_fee;
	private String instn_class;
	
	@Id
	@Column(name = "id")
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	@Column(name = "display_name")
	public String getDisplay_name() {
		return display_name;
	}
	public void setDisplay_name(String display_name) {
		this.display_name = display_name;
	}
	@Column(name = "image")
	public String getImage() {
		return image;
	}
	public void setImage(String image) {
		this.image = image;
	}
	@Column(name = "css")
	public String getCss() {
		return css;
	}
	public void setCss(String css) {
		this.css = css;
	}
	@Column(name = "payment_types")
	public String getPayment_types() {
		return payment_types;
	}
	public void setPayment_types(String payment_types) {
		this.payment_types = payment_types;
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
	@Column(name = "apply_conv_fee")
	public String getApply_conv_fee() {
		return apply_conv_fee;
	}
	public void setApply_conv_fee(String apply_conv_fee) {
		this.apply_conv_fee = apply_conv_fee;
	}
	@Column(name = "instn_class")
	public String getInstn_class() {
		return instn_class;
	}
	public void setInstn_class(String instn_class) {
		this.instn_class = instn_class;
	}
	@Override
	public String toString() {
		return "PG_MPT [id=" + id + ", display_name=" + display_name
				+ ", image=" + image + ", css=" + css + ", payment_types="
				+ payment_types + ", created_by=" + created_by
				+ ", created_at=" + created_at + ", last_edited_by="
				+ last_edited_by + ", last_edited_at=" + last_edited_at
				+ ", apply_conv_fee=" + apply_conv_fee + ", instn_class="
				+ instn_class + "]";
	}
	
}