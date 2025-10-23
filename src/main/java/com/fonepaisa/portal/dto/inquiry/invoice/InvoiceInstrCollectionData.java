package com.fonepaisa.portal.dto.inquiry.invoice;

import java.math.BigDecimal;
import java.util.ArrayList;

import com.fonepaisa.portal.common.CommonUtil;

public class InvoiceInstrCollectionData {

	private String pmt_instr_id; 
	private String pmt_instr_date; 
	private BigDecimal pmt_instr_orig_amt; 
	private BigDecimal pmt_instr_amt; 
	private Character pmt_instr_dr_cr_ind; 
	private String pmt_instr_type; 
	private Character pmt_mode; 
	private String seller_party_id; 
	private String inv_instr_id; 
	private BigDecimal wallet_amt;
	private String addnl_info; 
	private BigDecimal total_inv_instr_amt; 
	private Character total_inv_instr_amt_dr_cr_ind; 
	private String seller_instn_id; 
	private String buyer_party_id; 
	private String buyer_instn_id; 
	private String buyer_ext_id; 
	private String buyer_name; 
	private ArrayList<IndInvoiceCollectionData> inv_data;
	
	public InvoiceInstrCollectionData() {
		pmt_instr_id = ""; 
		pmt_instr_date = ""; 
		pmt_instr_orig_amt = CommonUtil.initAmount(); 
		pmt_instr_amt = CommonUtil.initAmount(); 
		pmt_instr_type = ""; 
		seller_party_id = ""; 
		inv_instr_id = ""; 
		wallet_amt = CommonUtil.initAmount();
		addnl_info = "";
		total_inv_instr_amt = CommonUtil.initAmount(); 
		seller_instn_id = ""; 
		buyer_party_id = ""; 
		buyer_instn_id = ""; 
		buyer_ext_id = ""; 
		buyer_name = "";
		inv_data = new ArrayList<IndInvoiceCollectionData>();
	}

	public String getPmt_instr_id() {
		return pmt_instr_id;
	}

	public void setPmt_instr_id(String pmt_instr_id) {
		this.pmt_instr_id = pmt_instr_id;
	}

	public String getPmt_instr_date() {
		return pmt_instr_date;
	}

	public void setPmt_instr_date(String pmt_instr_date) {
		this.pmt_instr_date = pmt_instr_date;
	}

	public BigDecimal getPmt_instr_orig_amt() {
		return pmt_instr_orig_amt;
	}

	public void setPmt_instr_orig_amt(BigDecimal pmt_instr_orig_amt) {
		this.pmt_instr_orig_amt = pmt_instr_orig_amt;
	}

	public BigDecimal getPmt_instr_amt() {
		return pmt_instr_amt;
	}

	public void setPmt_instr_amt(BigDecimal pmt_instr_amt) {
		this.pmt_instr_amt = pmt_instr_amt;
	}

	public Character getPmt_instr_dr_cr_ind() {
		return pmt_instr_dr_cr_ind;
	}

	public void setPmt_instr_dr_cr_ind(Character pmt_instr_dr_cr_ind) {
		this.pmt_instr_dr_cr_ind = pmt_instr_dr_cr_ind;
	}

	public String getPmt_instr_type() {
		return pmt_instr_type;
	}

	public void setPmt_instr_type(String pmt_instr_type) {
		this.pmt_instr_type = pmt_instr_type;
	}

	public Character getPmt_mode() {
		return pmt_mode;
	}

	public void setPmt_mode(Character pmt_mode) {
		this.pmt_mode = pmt_mode;
	}

	public String getSeller_party_id() {
		return seller_party_id;
	}

	public void setSeller_party_id(String seller_party_id) {
		this.seller_party_id = seller_party_id;
	}

	public String getInv_instr_id() {
		return inv_instr_id;
	}

	public void setInv_instr_id(String inv_instr_id) {
		this.inv_instr_id = inv_instr_id;
	}

	public BigDecimal getWallet_amt() {
		return wallet_amt;
	}

	public void setWallet_amt(BigDecimal wallet_amt) {
		this.wallet_amt = wallet_amt;
	}

	public String getAddnl_info() {
		return addnl_info;
	}

	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}

	public BigDecimal getTotal_inv_instr_amt() {
		return total_inv_instr_amt;
	}

	public void setTotal_inv_instr_amt(BigDecimal total_inv_instr_amt) {
		this.total_inv_instr_amt = total_inv_instr_amt;
	}

	public Character getTotal_inv_instr_amt_dr_cr_ind() {
		return total_inv_instr_amt_dr_cr_ind;
	}

	public void setTotal_inv_instr_amt_dr_cr_ind(Character total_inv_instr_amt_dr_cr_ind) {
		this.total_inv_instr_amt_dr_cr_ind = total_inv_instr_amt_dr_cr_ind;
	}

	public String getSeller_instn_id() {
		return seller_instn_id;
	}

	public void setSeller_instn_id(String seller_instn_id) {
		this.seller_instn_id = seller_instn_id;
	}

	public String getBuyer_party_id() {
		return buyer_party_id;
	}

	public void setBuyer_party_id(String buyer_party_id) {
		this.buyer_party_id = buyer_party_id;
	}

	public String getBuyer_instn_id() {
		return buyer_instn_id;
	}

	public void setBuyer_instn_id(String buyer_instn_id) {
		this.buyer_instn_id = buyer_instn_id;
	}

	public String getBuyer_ext_id() {
		return buyer_ext_id;
	}

	public void setBuyer_ext_id(String buyer_ext_id) {
		this.buyer_ext_id = buyer_ext_id;
	}

	public String getBuyer_name() {
		return buyer_name;
	}

	public void setBuyer_name(String buyer_name) {
		this.buyer_name = buyer_name;
	}

	public ArrayList<IndInvoiceCollectionData> getInv_data() {
		return inv_data;
	}

	public void setInv_data(ArrayList<IndInvoiceCollectionData> inv_data) {
		this.inv_data = inv_data;
	}
	
}
