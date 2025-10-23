package com.fonepaisa.portal.dto.process.invoice;

import java.util.ArrayList;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.dto.ProcessDTO;

public class InvoiceCollectionInstrCreateDTO extends ProcessDTO {

	private ArrayList<String> pmt_instr_list;
	private ArrayList<CashDenominations> cash_denom;
	private String remarks;
	private String force_flag;
	//response
	private String coll_ref;
	public InvoiceCollectionInstrCreateDTO(){
		super();
		pmt_instr_list = new ArrayList<String>();
		cash_denom     = new ArrayList<CashDenominations>();
		remarks        = "";
		force_flag     = Constants.NO;
		coll_ref       = "";
	}


	public ArrayList<String> getPmt_instr_list() {
		return pmt_instr_list;
	}

	public void setPmt_instr_list(ArrayList<String> pmt_instr_list) {
		this.pmt_instr_list = pmt_instr_list;
	}

	public ArrayList<CashDenominations> getCash_denom() {
		return cash_denom;
	}

	public void setCash_denom(ArrayList<CashDenominations> cash_denom) {
		this.cash_denom = cash_denom;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getForce_flag() {
		return force_flag;
	}

	public void setForce_flag(String force_flag) {
		this.force_flag = force_flag;
	}

	public String getColl_ref() {
		return coll_ref;
	}

	public void setColl_ref(String coll_ref) {
		this.coll_ref = coll_ref;
	}

	

}
