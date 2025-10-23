package com.fonepaisa.portal.common.invoice;

public class PartyDetailsVO {
	private String party_id;
	private String party_instn_id;
	private String party_name;
	private String ext_id;
	private Integer due_date_offset;
	private String reln_merchant_id;
	
	public String getParty_id() {
		return party_id;
	}
	public void setParty_id(String party_id) {
		this.party_id = party_id;
	}
	public String getParty_instn_id() {
		return party_instn_id;
	}
	public void setParty_instn_id(String party_instn_id) {
		this.party_instn_id = party_instn_id;
	}
	public String getParty_name() {
		return party_name;
	}
	public void setParty_name(String party_name) {
		this.party_name = party_name;
	}
	public String getExt_id() {
		return ext_id;
	}
	public void setExt_id(String ext_id) {
		this.ext_id = ext_id;
	}
	public Integer getDue_date_offset() {
		return due_date_offset;
	}
	public void setDue_date_offset(Integer due_date_offset) {
		this.due_date_offset = due_date_offset;
	}
	public String getReln_merchant_id() {
		return reln_merchant_id;
	}
	public void setReln_merchant_id(String reln_merchant_id) {
		this.reln_merchant_id = reln_merchant_id;
	}
	
}
