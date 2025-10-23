package com.fonepaisa.portal.dto.process;


import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.ProcessDTO;

@Component
public class BuyerNotifRemindDTO extends ProcessDTO{
	private String buyer_instn_id;
	private String invoice_id;
	public BuyerNotifRemindDTO(){
		super();
		buyer_instn_id = "";
		invoice_id = "";
	}
	public String getBuyer_instn_id() {
		return buyer_instn_id;
	}
	public void setBuyer_instn_id(String buyer_instn_id) {
		this.buyer_instn_id = buyer_instn_id;
	}
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}
	

}
