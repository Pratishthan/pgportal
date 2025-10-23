package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.common.POSDTO;
public class InquirePOSListDTO extends InquiryRequestDTO{
	private ArrayList<POSDTO> request_list;
	private String pos_instn_id;
	private String store_id;
	private String pos_id;
	private String pos_serial_number;
	private String pos_provider;
	private String sim_provider;
	private String sim_number;
	private String mobile_number;
	private String terminal_id_number;
		
	public ArrayList<POSDTO> getRequest_list() {
		return request_list;
	}
	public void setRequest_list(ArrayList<POSDTO> request_list) {
		this.request_list = request_list;
	}
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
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
	public String getSim_provider() {
		return sim_provider;
	}
	public void setSim_provider(String sim_provider) {
		this.sim_provider = sim_provider;
	}
	public String getTerminal_id_number() {
		return terminal_id_number;
	}
	public void setTerminal_id_number(String terminal_id_number) {
		this.terminal_id_number = terminal_id_number;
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
	public String getPos_instn_id() {
		return pos_instn_id;
	}
	public void setPos_instn_id(String pos_instn_id) {
		this.pos_instn_id = pos_instn_id;
	}
	public String getPos_serial_number() {
		return pos_serial_number;
	}
	public void setPos_serial_number(String pos_serial_number) {
		this.pos_serial_number = pos_serial_number;
	}
	
}
