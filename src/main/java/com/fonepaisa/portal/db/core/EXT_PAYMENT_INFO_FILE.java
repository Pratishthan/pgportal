package com.fonepaisa.portal.db.core;

import java.sql.Date;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Entity
@Table(name="EXT_PAYMENT_INFO_FILE")
public class EXT_PAYMENT_INFO_FILE {
    
    private String urn;
    private String bank_acct_id;
    private String ifsc_code;
    private String ben_bank_account_num;
    private String beneficiary_name;
    private Character transfer_type;
    private Character dr_cr_ind;
    private Double amt;
    private String event_id;
    private String payment_reference;
    private String instn_id;
    private String user_id;
    private String filename;
    private Character status_flg;
    private Date h2h_generation_ts;
    private Date h2h_response_ts;
    private Character msg_mode;
    private Double opening_bal;
    private Character opening_bal_dr_cr_ind;
    private Double closing_bal;
    private Character closing_bal_dr_cr_ind;
    private String bank_consumer_id;
    private String bank_id;
    private String bank_acct_number;
    private String bene_code;
    private String merchant_id;
    private String remarks;
    private Date payout_for_date;
    private Character adj_amt_dr_cr_ind;
    private Double adj_amt;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	private String merchant_name;
	@Id
	@Column(name="urn")
	public String getUrn() {
		return urn;
	}
	public void setUrn(String urn) {
		this.urn = urn;
	}
	
	@Column(name="bank_acct_id")
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}
	
	 @Column(name="ifsc_code")
	public String getIfsc_code() {
		return ifsc_code;
	}
	public void setIfsc_code(String ifsc_code) {
		this.ifsc_code = ifsc_code;
	}
	
	 @Column(name="ben_bank_account_num")
	public String getBen_bank_account_num() {
		return ben_bank_account_num;
	}
	public void setBen_bank_account_num(String ben_bank_account_num) {
		this.ben_bank_account_num = ben_bank_account_num;
	}
	
	 @Column(name="beneficiary_name")
	public String getBeneficiary_name() {
		return beneficiary_name;
	}
	public void setBeneficiary_name(String beneficiary_name) {
		this.beneficiary_name = beneficiary_name;
	}
	
	 @Column(name="transfer_type")
	public Character getTransfer_type() {
		return transfer_type;
	}
	public void setTransfer_type(Character transfer_type) {
		this.transfer_type = transfer_type;
	}
	
	 @Column(name="dr_cr_ind")
	public Character getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(Character dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	
	 @Column(name="amt")
	public Double getAmt() {
		return amt;
	}
	public void setAmt(Double amt) {
		this.amt = amt;
	}
	
	 @Column(name="event_id")
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	
	 @Column(name="payment_reference")
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	
	 @Column(name="instn_id")
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	
	 @Column(name="user_id")
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	
	 @Column(name="filename")
	public String getFilename() {
		return filename;
	}
	public void setFilename(String filename) {
		this.filename = filename;
	}
	
	 @Column(name="status_flg")
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}
	
	 @Column(name="h2h_generation_ts")
	public Date getH2h_generation_ts() {
		return h2h_generation_ts;
	}
	public void setH2h_generation_ts(Date h2h_generation_ts) {
		this.h2h_generation_ts = h2h_generation_ts;
	}
	
	 @Column(name="h2h_response_ts")
	public Date getH2h_response_ts() {
		return h2h_response_ts;
	}
	public void setH2h_response_ts(Date h2h_response_ts) {
		this.h2h_response_ts = h2h_response_ts;
	}
	
	 @Column(name="msg_mode")
	public Character getMsg_mode() {
		return msg_mode;
	}
	public void setMsg_mode(Character msg_mode) {
		this.msg_mode = msg_mode;
	}
	
	 @Column(name="opening_bal")
	public Double getOpening_bal() {
		return opening_bal;
	}
	public void setOpening_bal(Double opening_bal) {
		this.opening_bal = opening_bal;
	}
	
	 @Column(name="opening_bal_dr_cr_ind")
	public Character getOpening_bal_dr_cr_ind() {
		return opening_bal_dr_cr_ind;
	}
	public void setOpening_bal_dr_cr_ind(Character opening_bal_dr_cr_ind) {
		this.opening_bal_dr_cr_ind = opening_bal_dr_cr_ind;
	}
	
	 @Column(name="closing_bal")
	public Double getClosing_bal() {
		return closing_bal;
	}
	public void setClosing_bal(Double closing_bal) {
		this.closing_bal = closing_bal;
	}
	
	 @Column(name="closing_bal_dr_cr_ind")
	public Character getClosing_bal_dr_cr_ind() {
		return closing_bal_dr_cr_ind;
	}
	public void setClosing_bal_dr_cr_ind(Character closing_bal_dr_cr_ind) {
		this.closing_bal_dr_cr_ind = closing_bal_dr_cr_ind;
	}
	
	 @Column(name="bank_consumer_id")
	public String getBank_consumer_id() {
		return bank_consumer_id;
	}
	public void setBank_consumer_id(String bank_consumer_id) {
		this.bank_consumer_id = bank_consumer_id;
	}
	
	 @Column(name="bank_id")
	public String getBank_id() {
		return bank_id;
	}
	public void setBank_id(String bank_id) {
		this.bank_id = bank_id;
	}
	
	 @Column(name="bank_acct_number")
	public String getBank_acct_number() {
		return bank_acct_number;
	}
	public void setBank_acct_number(String bank_acct_number) {
		this.bank_acct_number = bank_acct_number;
	}
	
	 @Column(name="bene_code")
	public String getBene_code() {
		return bene_code;
	}
	public void setBene_code(String bene_code) {
		this.bene_code = bene_code;
	}
	
	 @Column(name="merchant_id")
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	
	 @Column(name="remarks")
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	
	 @Column(name="payout_for_date")
	public Date getPayout_for_date() {
		return payout_for_date;
	}
	public void setPayout_for_date(Date payout_for_date) {
		this.payout_for_date = payout_for_date;
	}
	
	 @Column(name="adj_amt_dr_cr_ind")
	public Character getAdj_amt_dr_cr_ind() {
		return adj_amt_dr_cr_ind;
	}
	public void setAdj_amt_dr_cr_ind(Character adj_amt_dr_cr_ind) {
		this.adj_amt_dr_cr_ind = adj_amt_dr_cr_ind;
	}
	
	 @Column(name="adj_amt")
	public Double getAdj_amt() {
		return adj_amt;
	}
	public void setAdj_amt(Double adj_amt) {
		this.adj_amt = adj_amt;
	}
	
	 @Column(name="mod_count")
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	
	 @Column(name="created_by")
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	
	 @Column(name="created_at")
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	
	 @Column(name="last_edited_by")
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	
	 @Column(name="last_edited_at")
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Transient
	public String getMerchant_name() {
		return merchant_name;
	}
	public void setMerchant_name(String merchant_name) {
		this.merchant_name = merchant_name;
	}
	@Override
	public String toString() {
		ObjectMapper object_mapper = new ObjectMapper();
		try {
			return object_mapper.writeValueAsString(this);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		return null;
	}
}
