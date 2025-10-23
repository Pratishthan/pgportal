package com.fonepaisa.portal.dto.inquiry;

import java.math.BigDecimal;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.dto.QryDTO;

public class EAccountBalanceDTO extends QryDTO{
	BigDecimal avail_balance;
	String merchant_id;
	String e_account_id;
	BigDecimal acct_balance;
	BigDecimal hold_balance;
	
	public EAccountBalanceDTO() {
		super();
		this.avail_balance = CommonUtil.initAmount();
		this.merchant_id = "";
		this.e_account_id = "";
		this.acct_balance = CommonUtil.initAmount();
		this.hold_balance = CommonUtil.initAmount();
	}
	public void postConstruct() {
		if(this.avail_balance == null){
			this.avail_balance = CommonUtil.initAmount();
		}
		if(this.merchant_id == null){
			this.merchant_id = "";
		}
		if(this.e_account_id == null){
			this.e_account_id = "";
		}
		if(this.acct_balance == null){
			this.acct_balance = CommonUtil.initAmount();
		}
		if(this.hold_balance == null){
			this.hold_balance = CommonUtil.initAmount();
		}

	}
	public BigDecimal getAvail_balance() {
		return avail_balance;
	}
	public void setAvail_balance(BigDecimal avail_balance) {
		this.avail_balance = avail_balance;
	}
	public BigDecimal getAcct_balance() {
		return acct_balance;
	}
	public void setAcct_balance(BigDecimal acct_balance) {
		this.acct_balance = acct_balance;
	}
	public BigDecimal getHold_balance() {
		return hold_balance;
	}
	public void setHold_balance(BigDecimal hold_balance) {
		this.hold_balance = hold_balance;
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
	
}
