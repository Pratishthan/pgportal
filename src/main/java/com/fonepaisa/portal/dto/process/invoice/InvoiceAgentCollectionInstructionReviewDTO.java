package com.fonepaisa.portal.dto.process.invoice;


import java.math.BigDecimal;
import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.dto.ProcessDTO;

@Component
public class InvoiceAgentCollectionInstructionReviewDTO extends ProcessDTO {
	private String action;
	private String remarks;
	private String coll_ref;
	private BigDecimal cash_appr_amount;
	private ArrayList<CashDenominations> cash_denom;
	
	public InvoiceAgentCollectionInstructionReviewDTO() {
		super();
		coll_ref = "";
		action = "";
		remarks = "";
		cash_appr_amount = CommonUtil.initAmount();
		cash_denom       = new  ArrayList<CashDenominations>();
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getColl_ref() {
		return coll_ref;
	}

	public void setColl_ref(String coll_ref) {
		this.coll_ref = coll_ref;
	}

	public BigDecimal getCash_appr_amount() {
		return cash_appr_amount;
	}

	public void setCash_appr_amount(BigDecimal cash_appr_amount) {
		this.cash_appr_amount = cash_appr_amount;
	}

	public ArrayList<CashDenominations> getCash_denom() {
		return cash_denom;
	}

	public void setCash_denom(ArrayList<CashDenominations> cash_denom) {
		this.cash_denom = cash_denom;
	}

	
}
