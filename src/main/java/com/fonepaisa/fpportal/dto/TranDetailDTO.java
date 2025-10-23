package com.fonepaisa.fpportal.dto;

public class TranDetailDTO {
	private String tran_ref;
	private String tran_date;
	private double tran_amount;
	private String dr_cr_ind;
	private String tran_remark;
	public String getTran_ref() {
		return tran_ref;
	}
	public void setTran_ref(String tran_ref) {
		this.tran_ref = tran_ref;
	}
	public String getTran_date() {
		return tran_date;
	}
	public void setTran_date(String tran_date) {
		this.tran_date = tran_date;
	}
	public double getTran_amount() {
		return tran_amount;
	}
	public void setTran_amount(double tran_amount) {
		this.tran_amount = tran_amount;
	}
	public String getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(String dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	public String getTran_remark() {
		return tran_remark;
	}
	public void setTran_remark(String tran_remark) {
		this.tran_remark = tran_remark;
	}
	
}
