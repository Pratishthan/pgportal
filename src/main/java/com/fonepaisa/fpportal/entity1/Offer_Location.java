package com.fonepaisa.fpportal.entity1;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="OFFER_LOCATION")
public class Offer_Location {
	
	private String offer_id;
	private String loc_type;
	private String loc_id;
	
	@Column(name="OFFER_ID")
	public String getOffer_id() {
		return offer_id;
	}
	public void setOffer_id(String offer_id) {
		this.offer_id = offer_id;
	}
	
	@Column(name="LOCATION_TYPE")
	public String getLoc_type() {
		return loc_type;
	}
	public void setLoc_type(String loc_type) {
		this.loc_type = loc_type;
	}
	@Id
	@Column(name="LOCATION_ID")
	public String getLoc_id() {
		return loc_id;
	}
	public void setLoc_id(String loc_id) {
		this.loc_id = loc_id;
	}

}
