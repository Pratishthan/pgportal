package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.common.InvoiceTableData;

public class InvoiceListDTO extends InquiryRequestDTO{
	private ArrayList<InvoiceTableData> requests;
	private String inv_from_date;
	private String inv_end_date;
	private String buyer_instn_id;
	private String seller_instn_id;
	private String agent_id;
	private String inv_state;
	private String inv_id;
	private String inv_ref;
	private Character ack_flag;
	
	public InvoiceListDTO(){
		requests = new ArrayList<InvoiceTableData>();
		inv_from_date = "";
		inv_end_date = "";
		buyer_instn_id = "";
		seller_instn_id = "";
		agent_id = "";
		inv_state = "";
		inv_id = "";
		inv_ref = "";
	}

	public ArrayList<InvoiceTableData> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<InvoiceTableData> requests) {
		this.requests = requests;
	}

	public String getInv_from_date() {
		return inv_from_date;
	}

	public void setInv_from_date(String inv_from_date) {
		this.inv_from_date = inv_from_date;
	}

	public String getInv_end_date() {
		return inv_end_date;
	}

	public void setInv_end_date(String inv_end_date) {
		this.inv_end_date = inv_end_date;
	}

	public String getBuyer_instn_id() {
		return buyer_instn_id;
	}

	public void setBuyer_instn_id(String buyer_instn_id) {
		this.buyer_instn_id = buyer_instn_id;
	}

	public String getSeller_instn_id() {
		return seller_instn_id;
	}

	public void setSeller_instn_id(String seller_instn_id) {
		this.seller_instn_id = seller_instn_id;
	}
	
	public String getAgent_id() {
		return agent_id;
	}

	public void setAgent_id(String agent_id) {
		this.agent_id = agent_id;
	}

	public String getInv_state() {
		return inv_state;
	}

	public void setInv_state(String inv_state) {
		this.inv_state = inv_state;
	}

	public String getInv_id() {
		return inv_id;
	}

	public void setInv_id(String inv_id) {
		this.inv_id = inv_id;
	}

	public String getInv_ref() {
		return inv_ref;
	}

	public void setInv_ref(String inv_ref) {
		this.inv_ref = inv_ref;
	}

	public Character getAck_flag() {
		return ack_flag;
	}

	public void setAck_flag(Character ack_flag) {
		this.ack_flag = ack_flag;
	}

	

	
}
