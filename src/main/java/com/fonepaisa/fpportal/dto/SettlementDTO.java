package com.fonepaisa.fpportal.dto;

import org.springframework.stereotype.Component;

@Component("settlementDTO")
public class SettlementDTO {
	private String frequency; // Frequency of settlement
	private String dow; // Day of week
	private String term; //Settlement Term
	private String offset; //Settlement Offset
	private String conv; 
	private String tdr;

	public String getFrequency() {
		return frequency;
	}
	public void setFrequency(String frequency) {
		this.frequency = frequency;
	}
	public String getDow() {
		return dow;
	}
	public void setDow(String dow) {
		this.dow = dow;
	}
	public String getTerm() {
		return term;
	}
	public void setTerm(String term) {
		this.term = term;
	}
	public String getOffset() {
		return offset;
	}
	public void setOffset(String offset) {
		this.offset = offset;
	}
	public String getConv() {
		return conv;
	}
	public void setConv(String conv) {
		this.conv = conv;
	}
	public String getTdr() {
		return tdr;
	}
	public void setTdr(String tdr) {
		this.tdr = tdr;
	}

}