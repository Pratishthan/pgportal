package com.fonepaisa.portal.dto.process;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.ProcessDTO;

@Component
public class SubsidyStatusDTO extends ProcessDTO{
	private String merchant_id;
	private Double unallocated_subsidy;
	private Double unutilized_subsidy;
	private Double pending_merchant_payout;
	private Double pending_merchant_payout_for_fu;
	private Double total_amt;
	private Double wallet_tot_bal;
	private Double total_paid_out;
	private Double diff;
	private String date_time_of_status;
	private String account_num;
	private String account_ifsc;
	public SubsidyStatusDTO(){
		merchant_id		    = "";
		unallocated_subsidy = 0.0;
		unutilized_subsidy  = 0.0;
		pending_merchant_payout = 0.0;
		pending_merchant_payout_for_fu = 0.0;
		total_amt			 = 0.0;
		wallet_tot_bal      = 0.0;
		total_paid_out      = 0.0;
		diff		        = 0.0;
		date_time_of_status = "";
		account_num         = "";
		account_ifsc        = "";
	}
	
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public Double getUnallocated_subsidy() {
		return unallocated_subsidy;
	}
	public void setUnallocated_subsidy(Double unallocated_subsidy) {
		this.unallocated_subsidy = unallocated_subsidy;
	}
	public Double getUnutilized_subsidy() {
		return unutilized_subsidy;
	}
	public void setUnutilized_subsidy(Double unutilized_subsidy) {
		this.unutilized_subsidy = unutilized_subsidy;
	}
	public Double getPending_merchant_payout() {
		return pending_merchant_payout;
	}
	public void setPending_merchant_payout(Double pending_merchant_payout) {
		this.pending_merchant_payout = pending_merchant_payout;
	}
	public Double getPending_merchant_payout_for_fu() {
		return pending_merchant_payout_for_fu;
	}
	public void setPending_merchant_payout_for_fu(Double pending_merchant_payout_for_fu) {
		this.pending_merchant_payout_for_fu = pending_merchant_payout_for_fu;
	}
	public Double getTotal_amt() {
		return total_amt;
	}
	public void setTotal_amt(Double total_amt) {
		this.total_amt = total_amt;
	}
	public Double getWallet_tot_bal() {
		return wallet_tot_bal;
	}
	public void setWallet_tot_bal(Double wallet_tot_bal) {
		this.wallet_tot_bal = wallet_tot_bal;
	}
	public Double getTotal_paid_out() {
		return total_paid_out;
	}
	public void setTotal_paid_out(Double total_paid_out) {
		this.total_paid_out = total_paid_out;
	}
	public Double getDiff() {
		return diff;
	}
	public void setDiff(Double diff) {
		this.diff = diff;
	}
	public String getDate_time_of_status() {
		return date_time_of_status;
	}
	public void setDate_time_of_status(String date_time_of_status) {
		this.date_time_of_status = date_time_of_status;
	}
	public String getAccount_num() {
		return account_num;
	}
	public void setAccount_num(String account_num) {
		this.account_num = account_num;
	}
	public String getAccount_ifsc() {
		return account_ifsc;
	}
	public void setAccount_ifsc(String account_ifsc) {
		this.account_ifsc = account_ifsc;
	}

}
