package com.fonepaisa.portal.dto.process.invoice;

import java.math.BigDecimal;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class InvoiceVO extends BatchProcessRecordDTO {
	private String seller_instn_id;
	private String buyer_instn_id;
	private String seller_code;
	private String buyer_code;
	private String inv_id;
	private String inv_date;
	private BigDecimal inv_amt;
	private BigDecimal tax_amt1;
	private BigDecimal tax_amt2;
	private BigDecimal tds_amt;
	private BigDecimal total_inv_amt;
	private String due_date;
	private String remarks;
	private String inv_item_details;
	
	//TODO: See if charge fields have to be added here..

	public InvoiceVO() {
		seller_instn_id = "";
		buyer_instn_id = "";
		seller_code = "";
		buyer_code = "";
		inv_id = "";
		inv_amt = CommonUtil.initAmount();
		tax_amt1 = CommonUtil.initAmount();
		tax_amt2 = CommonUtil.initAmount();
		tds_amt = CommonUtil.initAmount();
		total_inv_amt = CommonUtil.initAmount();
		inv_date = "";
		due_date = "";
		remarks = "";
		inv_item_details = "";
	}

	public String getSeller_instn_id() {
		return seller_instn_id;
	}

	public void setSeller_instn_id(String seller_instn_id) {
		this.seller_instn_id = seller_instn_id;
	}

	public String getBuyer_instn_id() {
		return buyer_instn_id;
	}

	public void setBuyer_instn_id(String buyer_instn_id) {
		this.buyer_instn_id = buyer_instn_id;
	}

	public String getSeller_code() {
		return seller_code;
	}

	public void setSeller_code(String seller_code) {
		this.seller_code = seller_code;
	}

	public String getBuyer_code() {
		return buyer_code;
	}

	public void setBuyer_code(String buyer_code) {
		this.buyer_code = buyer_code;
	}

	public BigDecimal getInv_amt() {
		return inv_amt;
	}

	public void setInv_amt(BigDecimal inv_amt) {
		this.inv_amt = inv_amt;
	}

	public String getInv_date() {
		return inv_date;
	}

	public void setInv_date(String inv_date) {
		this.inv_date = inv_date;
	}

	public BigDecimal getTax_amt1() {
		return tax_amt1;
	}

	public void setTax_amt1(BigDecimal tax_amt1) {
		this.tax_amt1 = tax_amt1;
	}

	public BigDecimal getTax_amt2() {
		return tax_amt2;
	}

	public void setTax_amt2(BigDecimal tax_amt2) {
		this.tax_amt2 = tax_amt2;
	}

	public BigDecimal getTds_amt() {
		return tds_amt;
	}

	public void setTds_amt(BigDecimal tds_amt) {
		this.tds_amt = tds_amt;
	}

	public String getDue_date() {
		return due_date;
	}

	public void setDue_date(String due_date) {
		this.due_date = due_date;
	}

	public String getInv_id() {
		return inv_id;
	}

	public void setInv_id(String inv_id) {
		this.inv_id = inv_id;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public BigDecimal getTotal_inv_amt() {
		return total_inv_amt;
	}

	public void setTotal_inv_amt(BigDecimal total_inv_amt) {
		this.total_inv_amt = total_inv_amt;
	}

	public String getInv_item_details() {
		return inv_item_details;
	}

	public void setInv_item_details(String inv_item_details) {
		this.inv_item_details = inv_item_details;
	}
}
