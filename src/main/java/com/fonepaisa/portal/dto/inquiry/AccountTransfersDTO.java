package com.fonepaisa.portal.dto.inquiry;


public class AccountTransfersDTO {
	private String tran_date;
	private String tran_id;
	private String part_tran_id;
	private Double tran_amt;
    private String remarks;
    private Character cr_dr_ind;
    private String urn;
    private Double opening_bal;
    private Character opening_bal_dr_cr_ind;
    private Double closing_bal;
    private Character closing_bal_dr_cr_ind;
    private String created_at;
    private String event_id;
    private String bank_acct_id;
    private String ben_bank_account_num;
    private String beneficiary_name;
    private String payment_reference;
    private Character status_flg;
    private String merchant_id;
    private String merchant_name;
    private String payout_for_date;
    private String fp_ref;
    private Double adj_amount = 0.0;
    private Character adj_amount_dr_cr_ind;
    private String bank_utr;
    private Character payout_status;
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
	public String getPart_tran_id() {
		return part_tran_id;
	}
	public void setPart_tran_id(String part_tran_id) {
		this.part_tran_id = part_tran_id;
	}
	public Double getTran_amt() {
		return tran_amt;
	}
	public void setTran_amt(Double tran_amt) {
		this.tran_amt = tran_amt;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public Character getCr_dr_ind() {
		return cr_dr_ind;
	}
	public void setCr_dr_ind(Character cr_dr_ind) {
		this.cr_dr_ind = cr_dr_ind;
	}
	public String getUrn() {
		return urn;
	}
	public void setUrn(String urn) {
		this.urn = urn;
	}
	public Double getOpening_bal() {
		return opening_bal;
	}
	public void setOpening_bal(Double opening_bal) {
		this.opening_bal = opening_bal;
	}
	public Character getOpening_bal_dr_cr_ind() {
		return opening_bal_dr_cr_ind;
	}
	public void setOpening_bal_dr_cr_ind(Character opening_bal_dr_cr_ind) {
		this.opening_bal_dr_cr_ind = opening_bal_dr_cr_ind;
	}
	public Double getClosing_bal() {
		return closing_bal;
	}
	public void setClosing_bal(Double closing_bal) {
		this.closing_bal = closing_bal;
	}
	public Character getClosing_bal_dr_cr_ind() {
		return closing_bal_dr_cr_ind;
	}
	public void setClosing_bal_dr_cr_ind(Character closing_bal_dr_cr_ind) {
		this.closing_bal_dr_cr_ind = closing_bal_dr_cr_ind;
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
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getMerchant_name() {
		return merchant_name;
	}
	public void setMerchant_name(String merchant_name) {
		this.merchant_name = merchant_name;
	}
	public String getPayout_for_date() {
		return payout_for_date;
	}
	public void setPayout_for_date(String payout_for_date) {
		this.payout_for_date = payout_for_date;
	}
	public String getFp_ref() {
		return fp_ref;
	}
	public void setFp_ref(String fp_ref) {
		this.fp_ref = fp_ref;
	}
	public Double getAdj_amount() {
		return adj_amount;
	}
	public void setAdj_amount(Double adj_amount) {
		this.adj_amount = adj_amount;
	}
	public Character getAdj_amount_dr_cr_ind() {
		return adj_amount_dr_cr_ind;
	}
	public void setAdj_amount_dr_cr_ind(Character adj_amount_dr_cr_ind) {
		this.adj_amount_dr_cr_ind = adj_amount_dr_cr_ind;
	}
	public String getBank_utr() {
		return bank_utr;
	}
	public void setBank_utr(String bank_utr) {
		this.bank_utr = bank_utr;
	}
	public Character getPayout_status() {
		return payout_status;
	}
	public void setPayout_status(Character payout_status) {
		this.payout_status = payout_status;
	}
	
	
}
