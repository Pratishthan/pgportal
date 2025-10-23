package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class AcctsPayableReconObj extends BatchProcessRecordDTO{
	private String urn;
	private String bank_resp_num;
	private String bank_ref;
	private String acc_no;
	private String acc_ifsc;
	private String acc_name;
	private String acc_name_in_bank;
	private String cr_dr;
	private String bank_remarks;
	private String order;
	private String status;
	private String mode;
	private String bank_return_remarks;
	private String remarks;
	private String transaction_date_str;
	private Double transaction_amt;
	private String failure_reason;
	private String addnl_info1;
	private String addnl_info2;
	private String addnl_info3;
	
	public String getUrn() {
		return urn;
	}
	public void setUrn(String urn) {
		this.urn = urn;
	}
	public String getBank_resp_num() {
		return bank_resp_num;
	}
	public void setBank_resp_num(String bank_resp_num) {
		this.bank_resp_num = bank_resp_num;
	}
	public String getBank_ref() {
		return bank_ref;
	}
	public void setBank_ref(String bank_ref) {
		this.bank_ref = bank_ref;
	}
	public String getAcc_no() {
		return acc_no;
	}
	public void setAcc_no(String acc_no) {
		this.acc_no = acc_no;
	}
	public String getAcc_ifsc() {
		return acc_ifsc;
	}
	public void setAcc_ifsc(String acc_ifsc) {
		this.acc_ifsc = acc_ifsc;
	}
	public String getAcc_name() {
		return acc_name;
	}
	public void setAcc_name(String acc_name) {
		this.acc_name = acc_name;
	}
	public String getAcc_name_in_bank() {
		return acc_name_in_bank;
	}
	public void setAcc_name_in_bank(String acc_name_in_bank) {
		this.acc_name_in_bank = acc_name_in_bank;
	}
	public String getCr_dr() {
		return cr_dr;
	}
	public void setCr_dr(String cr_dr) {
		this.cr_dr = cr_dr;
	}
	public String getBank_remarks() {
		return bank_remarks;
	}
	public void setBank_remarks(String bank_remarks) {
		this.bank_remarks = bank_remarks;
	}
	public String getOrder() {
		return order;
	}
	public void setOrder(String order) {
		this.order = order;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getMode() {
		return mode;
	}
	public void setMode(String mode) {
		this.mode = mode;
	}
	public String getBank_return_remarks() {
		return bank_return_remarks;
	}
	public void setBank_return_remarks(String bank_return_remarks) {
		this.bank_return_remarks = bank_return_remarks;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getTransaction_date_str() {
		return transaction_date_str;
	}
	public void setTransaction_date_str(String transaction_date_str) {
		this.transaction_date_str = transaction_date_str;
	}
	public Double getTransaction_amt() {
		return transaction_amt;
	}
	public void setTransaction_amt(Double transaction_amt) {
		this.transaction_amt = transaction_amt;
	}
	public String getFailure_reason() {
		return failure_reason;
	}
	public void setFailure_reason(String failure_reason) {
		this.failure_reason = failure_reason;
	}
	public String getAddnl_info1() {
		return addnl_info1;
	}
	public void setAddnl_info1(String addnl_info1) {
		this.addnl_info1 = addnl_info1;
	}
	public String getAddnl_info2() {
		return addnl_info2;
	}
	public void setAddnl_info2(String addnl_info2) {
		this.addnl_info2 = addnl_info2;
	}
	public String getAddnl_info3() {
		return addnl_info3;
	}
	public void setAddnl_info3(String addnl_info3) {
		this.addnl_info3 = addnl_info3;
	}
	
	@Override
	public String toString() {
		return "AcctsPayableReconObj [urn=" + urn + ", bank_resp_num=" + bank_resp_num + ", bank_ref=" + bank_ref
				+ ", acc_no=" + acc_no + ", acc_ifsc=" + acc_ifsc + ", acc_name=" + acc_name + ", acc_name_in_bank="
				+ acc_name_in_bank + ", cr_dr=" + cr_dr + ", bank_remarks=" + bank_remarks + ", order=" + order
				+ ", status=" + status + ", mode=" + mode + ", bank_return_remarks=" + bank_return_remarks
				+ ", remarks=" + remarks + ", transaction_date_str=" + transaction_date_str + ", transaction_amt="
				+ transaction_amt + ", failure_reason=" + failure_reason + ", addnl_info1=" + addnl_info1
				+ ", addnl_info2=" + addnl_info2 + ", addnl_info3=" + addnl_info3 + "]";
	}
	
	
}
