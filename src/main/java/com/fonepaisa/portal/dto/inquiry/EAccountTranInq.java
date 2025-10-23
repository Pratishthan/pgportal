package com.fonepaisa.portal.dto.inquiry;

import java.math.BigDecimal;

public class EAccountTranInq {
	private String tran_date;
	private String tran_id;
	private String dr_cr_ind;
	private int part_tran_id;
	private String remarks;
	private Double tran_amt;
	
	public Double getTran_amt() {
		return tran_amt;
	}
	public void setTran_amt(Double tran_amt) {
		this.tran_amt = tran_amt;
	}
	public String getTran_date() {
		return tran_date;
	}
	public void setTran_date(String tran_date) {
		this.tran_date = tran_date;
	}
	public String getTran_id() {
		return tran_id;
	}
	public void setTran_id(String tran_id) {
		this.tran_id = tran_id;
	}
	public String getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(String dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	public int getPart_tran_id() {
		return part_tran_id;
	}
	public void setPart_tran_id(int part_tran_id) {
		this.part_tran_id = part_tran_id;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	
}
