package com.fonepaisa.fpportal.dto;

import java.io.Serializable;

public class PayoutTranList implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 6983152032403246502L;
	private String tran_date;
	private String tran_id;
	private long part_tran_id;
	private String tran_amt;
	private String remarks;
	private String cr_dr_ind;
	private String urn;
	private String opening_bal;
	private String closing_bal;
	private String msg_mode;
	private String created_at;
	private String event_id;
	private String bank_acct_id;
	private String ben_bank_account_num;
	private String beneficiary_name;
	private String payment_reference;
	private String status_flg;
	private String merchant_id;
	private String payout_for_date;
	private String merchant_name;
	private String opening_bal_dr_cr_ind;
	private String closing_bal_dr_cr_ind;
	public String getMerchant_name() {
		return merchant_name;
	}
	public void setMerchant_name(String merchant_name) {
		this.merchant_name = merchant_name;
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
	public long getPart_tran_id() {
		return part_tran_id;
	}
	public void setPart_tran_id(long part_tran_id) {
		this.part_tran_id = part_tran_id;
	}
	public String getTran_amt() {
		return tran_amt;
	}
	public void setTran_amt(String tran_amt) {
		this.tran_amt = tran_amt;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getCr_dr_ind() {
		return cr_dr_ind;
	}
	public void setCr_dr_ind(String cr_dr_ind) {
		this.cr_dr_ind = cr_dr_ind;
	}
	public String getUrn() {
		return urn;
	}
	public void setUrn(String urn) {
		this.urn = urn;
	}
	public String getOpening_bal() {
		return opening_bal;
	}
	public void setOpening_bal(String opening_bal) {
		this.opening_bal = opening_bal;
	}
	public String getClosing_bal() {
		return closing_bal;
	}
	public void setClosing_bal(String closing_bal) {
		this.closing_bal = closing_bal;
	}
	public String getMsg_mode() {
		return msg_mode;
	}
	public void setMsg_mode(String msg_mode) {
		this.msg_mode = msg_mode;
	}
	public String getCreated_at() {
		return created_at;
	}
	public void setCreated_at(String created_at) {
		this.created_at = created_at;
	}
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}
	public String getBen_bank_account_num() {
		return ben_bank_account_num;
	}
	public void setBen_bank_account_num(String ben_bank_account_num) {
		this.ben_bank_account_num = ben_bank_account_num;
	}
	public String getBeneficiary_name() {
		return beneficiary_name;
	}
	public void setBeneficiary_name(String beneficiary_name) {
		this.beneficiary_name = beneficiary_name;
	}
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(String status_flg) {
		this.status_flg = status_flg;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getPayout_for_date() {
		return payout_for_date;
	}
	public void setPayout_for_date(String payout_for_date) {
		this.payout_for_date = payout_for_date;
	}
	public String getOpening_bal_dr_cr_ind() {
		return opening_bal_dr_cr_ind;
	}
	public void setOpening_bal_dr_cr_ind(String opening_bal_dr_cr_ind) {
		this.opening_bal_dr_cr_ind = opening_bal_dr_cr_ind;
	}
	public String getClosing_bal_dr_cr_ind() {
		return closing_bal_dr_cr_ind;
	}
	public void setClosing_bal_dr_cr_ind(String closing_bal_dr_cr_ind) {
		this.closing_bal_dr_cr_ind = closing_bal_dr_cr_ind;
	}
	
}
