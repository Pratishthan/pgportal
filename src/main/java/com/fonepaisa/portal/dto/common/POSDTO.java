package com.fonepaisa.portal.dto.common;

import com.fonepaisa.portal.common.Constants;

public class POSDTO {
	private String pos_instn_id;
	private String pos_id;
	private String pos_provider;
	private Character tid_type;
	private String pos_serial_number;
	private String terminal_id_number;
	private Character international_card_allowed;
	private String sim_provider;
	private String sim_number;
	private String mobile_number;
	private String addnl_info;
	private String store_id;
	private Character device_type;
	private Character disable_flag;
	
	public POSDTO(){
		pos_instn_id 				= "";
		pos_id 					= "";
		pos_provider				= "";
		tid_type					= Constants.SPACE;
		pos_serial_number		= "";
		terminal_id_number			= "";
		international_card_allowed 	= Constants.SPACE;
		sim_provider				= "";
		sim_number					= "";
		mobile_number				= "";
		addnl_info					= "";
		store_id 					= "";
		device_type					= Constants.SPACE;
		disable_flag			= Constants.SPACE;
	}

	public String getPos_instn_id() {
		return pos_instn_id;
	}

	public void setPos_instn_id(String pos_instn_id) {
		this.pos_instn_id = pos_instn_id;
	}

	public String getPos_id() {
		return pos_id;
	}

	public void setPos_id(String pos_id) {
		this.pos_id = pos_id;
	}

	public String getPos_provider() {
		return pos_provider;
	}

	public void setPos_provider(String pos_provider) {
		this.pos_provider = pos_provider;
	}

	public Character getTid_type() {
		return tid_type;
	}

	public void setTid_type(Character tid_type) {
		this.tid_type = tid_type;
	}

	public String getPos_serial_number() {
		return pos_serial_number;
	}

	public void setPos_serial_number(String pos_serial_number) {
		this.pos_serial_number = pos_serial_number;
	}

	public String getTerminal_id_number() {
		return terminal_id_number;
	}

	public void setTerminal_id_number(String terminal_id_number) {
		this.terminal_id_number = terminal_id_number;
	}

	public Character getInternational_card_allowed() {
		return international_card_allowed;
	}

	public void setInternational_card_allowed(Character international_card_allowed) {
		this.international_card_allowed = international_card_allowed;
	}

	public String getSim_provider() {
		return sim_provider;
	}

	public void setSim_provider(String sim_provider) {
		this.sim_provider = sim_provider;
	}

	public String getSim_number() {
		return sim_number;
	}

	public void setSim_number(String sim_number) {
		this.sim_number = sim_number;
	}

	public String getMobile_number() {
		return mobile_number;
	}

	public void setMobile_number(String mobile_number) {
		this.mobile_number = mobile_number;
	}

	public String getAddnl_info() {
		return addnl_info;
	}

	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}

	public String getStore_id() {
		return store_id;
	}

	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}

	public Character getDevice_type() {
		return device_type;
	}

	public void setDevice_type(Character device_type) {
		this.device_type = device_type;
	}

	public Character getDisable_flag() {
		return disable_flag;
	}

	public void setDisable_flag(Character disable_flag) {
		this.disable_flag = disable_flag;
	}
	
}
