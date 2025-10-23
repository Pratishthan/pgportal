package com.fonepaisa.portal.dto.inquiry.invoice;

import java.math.BigDecimal;
import java.math.BigInteger;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fonepaisa.portal.common.CommonUtil;

public class PartyInvDetail {
	
	private String party_id;
	private String party_instn_id;
	private String party_name;
	private String party_code;
	@JsonIgnore
	private String buyer_id; //Just Added for reference  
	@JsonIgnore
	private String seller_id;//Just Added for reference
	private BigDecimal pending_amount;
	private BigInteger pending_count;
	private BigDecimal overdue_amount;
	private BigInteger overdue_count;
	
	public PartyInvDetail() {
		party_id 	    = "";
		party_instn_id  = "";
		party_name  	= "";
		party_code  	= "";
		buyer_id 		= "";
		seller_id 		= "";
		pending_amount 	= CommonUtil.initAmount();
		pending_count 	= new BigInteger("0");
		overdue_amount 	= CommonUtil.initAmount();
		overdue_count 	= new BigInteger("0");
	}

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

	public String getParty_code() {
		return party_code;
	}

	public void setParty_code(String party_code) {
		this.party_code = party_code;
	}

	public String getBuyer_id() {
		return buyer_id;
	}

	public void setBuyer_id(String buyer_id) {
		this.buyer_id = buyer_id;
	}

	public String getSeller_id() {
		return seller_id;
	}

	public void setSeller_id(String seller_id) {
		this.seller_id = seller_id;
	}

	public BigDecimal getPending_amount() {
		return pending_amount;
	}

	public void setPending_amount(BigDecimal pending_amount) {
		this.pending_amount = pending_amount;
	}

	public BigInteger getPending_count() {
		return pending_count;
	}

	public void setPending_count(BigInteger pending_count) {
		this.pending_count = pending_count;
	}

	public BigDecimal getOverdue_amount() {
		return overdue_amount;
	}

	public void setOverdue_amount(BigDecimal overdue_amount) {
		this.overdue_amount = overdue_amount;
	}

	public BigInteger getOverdue_count() {
		return overdue_count;
	}

	public void setOverdue_count(BigInteger overdue_count) {
		this.overdue_count = overdue_count;
	}

	
}
