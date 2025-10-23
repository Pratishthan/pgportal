package com.fonepaisa.portal.dto.process.invoice;


import java.math.BigDecimal;

import org.springframework.stereotype.Component;
import com.fonepaisa.portal.dto.ProcessDTO;

@Component
public class InvoicePaymentInstructionReviewDTO extends ProcessDTO {
	private String buyer_instn_id;
	private String seller_instn_id;
	private String instr_id;
	private String action;
	private BigDecimal instr_amt;
	private String remarks;
	
	public InvoicePaymentInstructionReviewDTO() {
		super();
		buyer_instn_id = "";
		seller_instn_id = "";
		instr_id = "";
		action = "";
		instr_amt = new BigDecimal(0.0);
		remarks = "";
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public String getInstr_id() {
		return instr_id;
	}

	public void setInstr_id(String instr_id) {
		this.instr_id = instr_id;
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

	public BigDecimal getInstr_amt() {
		return instr_amt;
	}

	public void setInstr_amt(BigDecimal instr_amt) {
		this.instr_amt = instr_amt;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
}
