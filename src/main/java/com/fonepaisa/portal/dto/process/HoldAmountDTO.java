package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.dto.ProcessDTO;

public class HoldAmountDTO extends ProcessDTO{
	private String merchant_id;
	private String e_account_id;
	private BigDecimal hold_amt;
	private String hold_reason;
	private String hold_id;
	
	public HoldAmountDTO() {
		super();
		this.merchant_id = "";
		this.e_account_id = "";
		this.hold_amt = CommonUtil.initAmount();
		this.hold_reason = "";
		this.hold_id = "";
	}
	public void postConstruct() {
		if(this.merchant_id == null){
			this.merchant_id = "";
		}
		if(this.e_account_id == null){
			this.e_account_id = "";
		}
		if(this.hold_amt == null){
			this.hold_amt = CommonUtil.initAmount();
		}
		if(this.hold_reason == null){
			this.hold_reason = "";
		}
		if(this.hold_id == null){
			this.hold_id = "";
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
	public BigDecimal getHold_amt() {
		return hold_amt;
	}
	public void setHold_amt(BigDecimal hold_amt) {
		this.hold_amt = hold_amt;
	}
	public String getHold_reason() {
		return hold_reason;
	}
	public void setHold_reason(String hold_reason) {
		this.hold_reason = hold_reason;
	}
	public String getHold_id() {
		return hold_id;
	}
	public void setHold_id(String hold_id) {
		this.hold_id = hold_id;
	}
	

}
