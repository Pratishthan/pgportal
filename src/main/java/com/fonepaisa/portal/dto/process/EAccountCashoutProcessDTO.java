package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.dto.ProcessDTO;
@Component
public class EAccountCashoutProcessDTO extends ProcessDTO{
	private String merchant_id;
	private String e_account_id;
	private BigDecimal amount;
	private String orig_tran_ref;
	private String remarks;
	private String cashout_reference;
	private String transfer_type;
	private BigDecimal chrg_amt;
	private BigDecimal chrg_tax_amt;
	private BigDecimal net_settlement_amt;
	private String ifsc_code;
	private String account_number;
	private String account_name;
	public EAccountCashoutProcessDTO(){
		super();
		this.merchant_id="";
		this.e_account_id = "";
		this.amount = CommonUtil.initAmount();
		this.orig_tran_ref = "";
		this.remarks = "";
		this.cashout_reference = "";
		this.transfer_type = "";
		this.chrg_amt = CommonUtil.initAmount();
		this.chrg_tax_amt = CommonUtil.initAmount();
		this.net_settlement_amt = CommonUtil.initAmount();
		this.ifsc_code = "";
		this.account_number = "";
		this.account_name = "";
	}
	public void postConstruct() {
		if(this.merchant_id == null){
			this.merchant_id = "";
		}
		if(this.e_account_id == null){
			this.e_account_id = "";
		}
		if(this.amount == null){
			this.amount = CommonUtil.initAmount();
		}
		if(this.orig_tran_ref == null){
			this.orig_tran_ref = "";
		}
		if(this.remarks == null){
			this.remarks = "";
		}
		if(this.cashout_reference == null){
			this.cashout_reference = "";
		}
		if(this.transfer_type == null){
			this.transfer_type = "";
		}
		if(this.chrg_amt == null){
			this.chrg_amt = CommonUtil.initAmount();
		}
		if(this.chrg_tax_amt == null){
			this.chrg_tax_amt = CommonUtil.initAmount();
		}
		if(this.net_settlement_amt == null){
			this.net_settlement_amt = CommonUtil.initAmount();
		}
		if(this.ifsc_code == null){
			this.ifsc_code = "";
		}
		if(this.account_number == null){
			this.account_number = "";
		}
		if(this.account_name == null){
			this.account_name = "";
		}
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getE_account_id() {
		return e_account_id;
	}
	public void setE_account_id(String e_account_id) {
		this.e_account_id = e_account_id;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public String getOrig_tran_ref() {
		return orig_tran_ref;
	}
	public void setOrig_tran_reference(String orig_tran_reference) {
		this.orig_tran_ref = orig_tran_ref;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getTransfer_type() {
		return transfer_type;
	}
	public void setTransfer_type(String transfer_type) {
		this.transfer_type = transfer_type;
	}
	public String getCashout_reference() {
		return cashout_reference;
	}
	public void setCashout_reference(String cashout_refernce) {
		this.cashout_reference = cashout_refernce;
	}
	public BigDecimal getChrg_amt() {
		return chrg_amt;
	}
	public void setChrg_amt(BigDecimal chrg_amt) {
		this.chrg_amt = chrg_amt;
	}
	public BigDecimal getChrg_tax_amt() {
		return chrg_tax_amt;
	}
	public void setChrg_tax_amt(BigDecimal chrg_tax_amt) {
		this.chrg_tax_amt = chrg_tax_amt;
	}
	public BigDecimal getNet_settlement_amt() {
		return net_settlement_amt;
	}
	public void setNet_settlement_amt(BigDecimal net_settlement_amt) {
		this.net_settlement_amt = net_settlement_amt;
	}
	public String getIfsc_code() {
		return ifsc_code;
	}
	public void setIfsc_code(String ifsc_code) {
		this.ifsc_code = ifsc_code;
	}
	public String getAccount_number() {
		return account_number;
	}
	public void setAccount_number(String account_number) {
		this.account_number = account_number;
	}
	public String getAccount_name() {
		return account_name;
	}
	public void setAccount_name(String account_name) {
		this.account_name = account_name;
	}
	
	
}
