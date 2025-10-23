package com.fonepaisa.portal.dto.process.invoice;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.ProcessDTO;

public class BuyerVirtualAddrDTO extends ProcessDTO {
	private String seller_instn_id;
	private String buyer_instn_id;
	
	private ArrayList<VirtualAddressVO> virtual_addr_data;
	private ArrayList<UPIAddressVO> upi_addr_data;
	
	public BuyerVirtualAddrDTO() {
		super();
		
		seller_instn_id = "";
		buyer_instn_id = "";
		virtual_addr_data = new ArrayList<VirtualAddressVO>();
		upi_addr_data = new ArrayList<UPIAddressVO>();
	}

	public String getSeller_instn_id() {
		return seller_instn_id;
	}

	public void setSeller_instn_id(String seller_instn_id) {
		this.seller_instn_id = seller_instn_id;
	}

	public String getBuyer_instn_id() {
		return buyer_instn_id;
	}

	public void setBuyer_instn_id(String buyer_instn_id) {
		this.buyer_instn_id = buyer_instn_id;
	}

	public ArrayList<VirtualAddressVO> getVirtual_addr_data() {
		return virtual_addr_data;
	}

	public void setVirtual_addr_data(ArrayList<VirtualAddressVO> virtual_addr_data) {
		this.virtual_addr_data = virtual_addr_data;
	}
	
	public void addVirtual_addr(VirtualAddressVO virtual_addr) {
		this.virtual_addr_data.add(virtual_addr);
	}

	public ArrayList<UPIAddressVO> getUpi_addr_data() {
		return upi_addr_data;
	}

	public void setUpi_addr_data(ArrayList<UPIAddressVO> upi_addr_data) {
		this.upi_addr_data = upi_addr_data;
	}
	
	public void addUpi_addr(UPIAddressVO upi_addr) {
		this.upi_addr_data.add(upi_addr);
	}
}
