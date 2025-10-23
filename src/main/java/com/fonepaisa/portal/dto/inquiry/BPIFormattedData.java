package com.fonepaisa.portal.dto.inquiry;


public class BPIFormattedData {
	private String urn;
	private String bank_acct_id;
	private String ifsc_code;
	private String ben_bank_account_num;
	private String beneficiary_name;
	private Character transfer_type;
	private Character tran_amt_dr_cr_ind;
	private Double tran_amt;
	private Character payment_amt_dr_cr_ind;
	private Double payment_amt;
	private Character adj_amt_dr_cr_ind;
	private Double adj_amt;
	private Double final_payout_amt;
	private String event_id;
	private String instn_id;
	private String instn_name;
	private String user_id;
	private String file_name;
	private Character status_flg;
	private String h2h_generation_ts;
	private String h2h_response_ts;
	private Character msg_mode;
	private Double opening_bal;
	private Character opening_bal_dr_cr_ind;
	private Double closing_bal;
	private Character closing_bal_dr_cr_ind;
	private String bank_consumer_id;
	private String bank_id;
	private String bank_account_number;
	private String bene_code;
	private String remarks;
	private String payout_for_date;
	private String merchant_payout_reference;
	private String bank_reference;
	private String reference_1;
	private String reference_2;
	private String reference_3;
	private String reference_4;
	private String reference_5;
	private String bank_resp_code;
	private String bank_resp_msg;
	private String bank_urn;
	private Integer mod_count;
	private String created_by;
	private String created_at;
	private String last_edited_by;
	private String last_edited_at;
	private String recon_done_flag;
	private String recon_details;
	private String bpih_date;
	private String bpih_file;

	public BPIFormattedData() {
		urn = "";
		bank_acct_id = "";
		ifsc_code = "";
		ben_bank_account_num = "";
		beneficiary_name = "";
		transfer_type = null;
		tran_amt_dr_cr_ind = null;
		tran_amt = 0.0;
		payment_amt_dr_cr_ind = null;
		payment_amt = 0.0;
		adj_amt_dr_cr_ind = null;
		adj_amt = 0.0;
		final_payout_amt = 0.0;
		event_id = "";
		instn_id = "";
		instn_name ="";
		user_id = "";
		file_name = "";
		status_flg = null;
		h2h_generation_ts = "";
		h2h_response_ts = "";
		msg_mode = null;
		opening_bal = 0.0;
		opening_bal_dr_cr_ind = null;
		closing_bal = 0.0;
		closing_bal_dr_cr_ind = null;
		bank_consumer_id = "";
		bank_id = "";
		bank_account_number = "";
		bene_code = "";
		remarks = "";
		payout_for_date = "";
		merchant_payout_reference = "";
		bank_reference = "";
		reference_1 = "";
		reference_2 = "";
		reference_3 = "";
		reference_4 = "";
		reference_5 = "";
		bank_resp_code = "";
		bank_resp_msg = "";
		bank_urn = "";
		mod_count = 0;
		created_by = "";
		created_at = "";
		last_edited_by = "";
		last_edited_at = "";
		recon_done_flag = "";
		recon_details = "";
		bpih_date ="";
		bpih_file ="";
	}
	public String getUrn() {
		return urn;
	}
	public void setUrn(String urn) {
		this.urn = urn;
	}
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}
	public String getIfsc_code() {
		return ifsc_code;
	}
	public void setIfsc_code(String ifsc_code) {
		this.ifsc_code = ifsc_code;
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
	public Character getTransfer_type() {
		return transfer_type;
	}
	public void setTransfer_type(Character transfer_type) {
		this.transfer_type = transfer_type;
	}
	public Character getTran_amt_dr_cr_ind() {
		return tran_amt_dr_cr_ind;
	}
	public void setTran_amt_dr_cr_ind(Character tran_amt_dr_cr_ind) {
		this.tran_amt_dr_cr_ind = tran_amt_dr_cr_ind;
	}
	public Double getTran_amt() {
		return tran_amt;
	}
	public void setTran_amt(Double tran_amt) {
		this.tran_amt = tran_amt;
	}
	public Character getPayment_amt_dr_cr_ind() {
		return payment_amt_dr_cr_ind;
	}
	public void setPayment_amt_dr_cr_ind(Character payment_amt_dr_cr_ind) {
		this.payment_amt_dr_cr_ind = payment_amt_dr_cr_ind;
	}
	public Double getPayment_amt() {
		return payment_amt;
	}
	public void setPayment_amt(Double payment_amt) {
		this.payment_amt = payment_amt;
	}
	public Character getAdj_amt_dr_cr_ind() {
		return adj_amt_dr_cr_ind;
	}
	public void setAdj_amt_dr_cr_ind(Character adj_amt_dr_cr_ind) {
		this.adj_amt_dr_cr_ind = adj_amt_dr_cr_ind;
	}
	public Double getAdj_amt() {
		return adj_amt;
	}
	public void setAdj_amt(Double adj_amt) {
		this.adj_amt = adj_amt;
	}
	public Double getFinal_payout_amt() {
		return final_payout_amt;
	}
	public void setFinal_payout_amt(Double final_payout_amt) {
		this.final_payout_amt = final_payout_amt;
	}
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getInstn_name() {
		return instn_name;
	}
	public void setInstn_name(String instn_name) {
		this.instn_name = instn_name;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getFile_name() {
		return file_name;
	}
	public void setFile_name(String file_name) {
		this.file_name = file_name;
	}
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}
	public String getH2h_generation_ts() {
		return h2h_generation_ts;
	}
	public void setH2h_generation_ts(String h2h_generation_ts) {
		this.h2h_generation_ts = h2h_generation_ts;
	}
	public String getH2h_response_ts() {
		return h2h_response_ts;
	}
	public void setH2h_response_ts(String h2h_response_ts) {
		this.h2h_response_ts = h2h_response_ts;
	}
	public Character getMsg_mode() {
		return msg_mode;
	}
	public void setMsg_mode(Character msg_mode) {
		this.msg_mode = msg_mode;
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
	public String getBank_consumer_id() {
		return bank_consumer_id;
	}
	public void setBank_consumer_id(String bank_consumer_id) {
		this.bank_consumer_id = bank_consumer_id;
	}
	public String getBank_id() {
		return bank_id;
	}
	public void setBank_id(String bank_id) {
		this.bank_id = bank_id;
	}
	public String getBank_account_number() {
		return bank_account_number;
	}
	public void setBank_account_number(String bank_account_number) {
		this.bank_account_number = bank_account_number;
	}
	public String getBene_code() {
		return bene_code;
	}
	public void setBene_code(String bene_code) {
		this.bene_code = bene_code;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getPayout_for_date() {
		return payout_for_date;
	}
	public void setPayout_for_date(String payout_for_date) {
		this.payout_for_date = payout_for_date;
	}
	public String getMerchant_payout_reference() {
		return merchant_payout_reference;
	}
	public void setMerchant_payout_reference(String merchant_payout_reference) {
		this.merchant_payout_reference = merchant_payout_reference;
	}
	public String getBank_reference() {
		return bank_reference;
	}
	public void setBank_reference(String bank_reference) {
		this.bank_reference = bank_reference;
	}
	public String getReference_1() {
		return reference_1;
	}
	public void setReference_1(String reference_1) {
		this.reference_1 = reference_1;
	}
	public String getReference_2() {
		return reference_2;
	}
	public void setReference_2(String reference_2) {
		this.reference_2 = reference_2;
	}
	public String getReference_3() {
		return reference_3;
	}
	public void setReference_3(String reference_3) {
		this.reference_3 = reference_3;
	}
	public String getReference_4() {
		return reference_4;
	}
	public void setReference_4(String reference_4) {
		this.reference_4 = reference_4;
	}
	public String getReference_5() {
		return reference_5;
	}
	public void setReference_5(String reference_5) {
		this.reference_5 = reference_5;
	}
	public String getBank_resp_code() {
		return bank_resp_code;
	}
	public void setBank_resp_code(String bank_resp_code) {
		this.bank_resp_code = bank_resp_code;
	}
	public String getBank_resp_msg() {
		return bank_resp_msg;
	}
	public void setBank_resp_msg(String bank_resp_msg) {
		this.bank_resp_msg = bank_resp_msg;
	}
	public String getBank_urn() {
		return bank_urn;
	}
	public void setBank_urn(String bank_urn) {
		this.bank_urn = bank_urn;
	}
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	public String getCreated_at() {
		return created_at;
	}
	public void setCreated_at(String created_at) {
		this.created_at = created_at;
	}
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	public String getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(String last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	public String getRecon_done_flag() {
		return recon_done_flag;
	}
	public void setRecon_done_flag(String recon_done_flag) {
		this.recon_done_flag = recon_done_flag;
	}
	public String getRecon_details() {
		return recon_details;
	}
	public void setRecon_details(String recon_details) {
		this.recon_details = recon_details;
	}
	public String getBpih_date() {
		return bpih_date;
	}
	public void setBpih_date(String bpih_date) {
		this.bpih_date = bpih_date;
	}
	public String getBpih_file() {
		return bpih_file;
	}
	public void setBpih_file(String bpih_file) {
		this.bpih_file = bpih_file;
	}
	
	


}
