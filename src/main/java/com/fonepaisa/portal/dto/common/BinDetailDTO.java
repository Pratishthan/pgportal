package com.fonepaisa.portal.dto.common;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.FileMaintenanceDTO;

@Component
public class BinDetailDTO extends FileMaintenanceDTO{
	private String bin;
	private String reference;
	private Character type;
	private String card_type;
	private String bank;
	private Character international;
	private String brand;
	private String card_holder_name;
	public String getBin() {
		return bin;
	}
	public void setBin(String bin) {
		this.bin = bin;
	}

	public Character getType() {
		return type;
	}
	public void setType(Character type) {
		this.type = type;
	}
	public String getCard_type() {
		return card_type;
	}
	public void setCard_type(String card_type) {
		this.card_type = card_type;
	}
	public String getBank() {
		return bank;
	}
	public void setBank(String bank) {
		this.bank = bank;
	}
	public Character getInternational() {
		return international;
	}
	public void setInternational(Character international) {
		this.international = international;
	}
	public String getBrand() {
		return brand;
	}
	public void setBrand(String brand) {
		this.brand = brand;
	}
	public String getCard_holder_name() {
		return card_holder_name;
	}

	public void setCard_holder_name(String card_holder_name) {
		this.card_holder_name = card_holder_name;
	}
	
	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
	}
}
