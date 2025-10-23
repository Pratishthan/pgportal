package com.fonepaisa.fpportal.aatma.vo;

public class TranInfoVO {
		private String tran_date;
		private String tran_id;
		private int part_tran_id;
		private double tran_amt;
		private String cr_dr_ind;
		private String remarks;
		
		private double opening_bal;
		private double closing_bal;
		private String opening_bal_dr_cr_ind;
		private String closing_bal_dr_cr_ind;
		private String created_at;
		private String event_id;
		private String bank_acct_id;
		private String ben_bank_acct_num;
		private String beneficiary_name;
		private String payment_reference;
		private String merchant_id;
		private String merchant_name;
		private String payout_for_date;
		private Character status_flg;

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
		public int getPart_tran_id() {
			return part_tran_id;
		}
		public void setPart_tran_id(int part_tran_id) {
			this.part_tran_id = part_tran_id;
		}
		public double getTran_amt() {
			return tran_amt;
		}
		public void setTran_amt(double tran_amt) {
			this.tran_amt = tran_amt;
		}
		public String getCr_dr_ind() {
			return cr_dr_ind;
		}
		public void setCr_dr_ind(String cr_dr_ind) {
			this.cr_dr_ind = cr_dr_ind;
		}
		public String getRemarks() {
			return remarks;
		}
		public void setRemarks(String remarks) {
			this.remarks = remarks;
		}
		public double getOpening_bal() {
			return opening_bal;
		}
		public void setOpening_bal(double opening_bal) {
			this.opening_bal = opening_bal;
		}
		public double getClosing_bal() {
			return closing_bal;
		}
		public void setClosing_bal(double closing_bal) {
			this.closing_bal = closing_bal;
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
		public String getBen_bank_acct_num() {
			return ben_bank_acct_num;
		}
		public void setBen_bank_acct_num(String ben_bank_acct_num) {
			this.ben_bank_acct_num = ben_bank_acct_num;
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
		public Character getStatus_flg() {
			return status_flg;
		}
		public void setStatus_flg(Character status_flg) {
			this.status_flg = status_flg;
		}
		@Override
		public String toString() {
			return "TranInfoVO [tran_date=" + tran_date + ", tran_id="
					+ tran_id + ", part_tran_id=" + part_tran_id
					+ ", tran_amt=" + tran_amt + ", cr_dr_ind=" + cr_dr_ind
					+ ", remarks=" + remarks + ", opening_bal=" + opening_bal
					+ ", closing_bal=" + closing_bal
					+ ", opening_bal_dr_cr_ind=" + opening_bal_dr_cr_ind
					+ ", closing_bal_dr_cr_ind=" + closing_bal_dr_cr_ind
					+ ", created_at=" + created_at + ", event_id=" + event_id
					+ ", bank_acct_id=" + bank_acct_id + ", ben_bank_acct_num="
					+ ben_bank_acct_num + ", beneficiary_name="
					+ beneficiary_name + ", payment_reference="
					+ payment_reference + ", merchant_id=" + merchant_id
					+ ", merchant_name=" + merchant_name + ", payout_for_date="
					+ payout_for_date + ", status_flg=" + status_flg + "]";
		}
		
}
