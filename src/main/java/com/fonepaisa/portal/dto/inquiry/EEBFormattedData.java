package com.fonepaisa.portal.dto.inquiry;


public class EEBFormattedData {

	private String entity_id;
	private Character entity_type;
	private String date;
	private Double opening_bal;
	private Character opening_bal_dr_cr_ind;
	private Double closing_bal;
	private Character closing_bal_dr_cr_ind;
	private Double tot_cr_amt;
	private Double tot_dr_amt;
	private Double payout_amt;
	private Double payout_rev_amt;
	private Double cr_adv_amt;
	private Double dr_adv_amt;
	private Double adv_diff_amt;
	private Integer mod_count;
	private String created_by;
	private String created_at;
	private String last_edited_by;
	private String last_edited_at;

	public EEBFormattedData() {
		entity_id ="";
		date = "";
		opening_bal = 0.0;
		closing_bal = 0.0;
		tot_cr_amt = 0.0;
		tot_dr_amt = 0.0;
		payout_amt = 0.0;
		payout_rev_amt = 0.0;
		cr_adv_amt = 0.0;
		dr_adv_amt = 0.0;
		adv_diff_amt = 0.0;
	}

	public String getEntity_id() {
		return entity_id;
	}

	public void setEntity_id(String entity_id) {
		this.entity_id = entity_id;
	}

	public Character getEntity_type() {
		return entity_type;
	}

	public void setEntity_type(Character entity_type) {
		this.entity_type = entity_type;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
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

	public Double getTot_cr_amt() {
		return tot_cr_amt;
	}

	public void setTot_cr_amt(Double tot_cr_amt) {
		this.tot_cr_amt = tot_cr_amt;
	}

	public Double getTot_dr_amt() {
		return tot_dr_amt;
	}

	public void setTot_dr_amt(Double tot_dr_amt) {
		this.tot_dr_amt = tot_dr_amt;
	}

	public Double getPayout_amt() {
		return payout_amt;
	}

	public void setPayout_amt(Double payout_amt) {
		this.payout_amt = payout_amt;
	}

	public Double getPayout_rev_amt() {
		return payout_rev_amt;
	}

	public void setPayout_rev_amt(Double payout_rev_amt) {
		this.payout_rev_amt = payout_rev_amt;
	}

	public Double getCr_adv_amt() {
		return cr_adv_amt;
	}

	public void setCr_adv_amt(Double cr_adv_amt) {
		this.cr_adv_amt = cr_adv_amt;
	}

	public Double getDr_adv_amt() {
		return dr_adv_amt;
	}

	public void setDr_adv_amt(Double dr_adv_amt) {
		this.dr_adv_amt = dr_adv_amt;
	}

	public Double getAdv_diff_amt() {
		return adv_diff_amt;
	}

	public void setAdv_diff_amt(Double adv_diff_amt) {
		this.adv_diff_amt = adv_diff_amt;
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

	@Override
	public String toString() {
		return "EEBFormattedData [entity_id=" + entity_id + ", entity_type=" + entity_type + ", date=" + date
				+ ", opening_bal=" + opening_bal + ", opening_bal_dr_cr_ind=" + opening_bal_dr_cr_ind + ", closing_bal="
				+ closing_bal + ", closing_bal_dr_cr_ind=" + closing_bal_dr_cr_ind + ", tot_cr_amt=" + tot_cr_amt
				+ ", tot_dr_amt=" + tot_dr_amt + ", payout_amt=" + payout_amt + ", payout_rev_amt=" + payout_rev_amt
				+ ", cr_adv_amt=" + cr_adv_amt + ", dr_adv_amt=" + dr_adv_amt + ", adv_diff_amt=" + adv_diff_amt
				+ ", mod_count=" + mod_count + ", created_by=" + created_by + ", created_at=" + created_at
				+ ", last_edited_by=" + last_edited_by + ", last_edited_at=" + last_edited_at + "]";
	}

	
}