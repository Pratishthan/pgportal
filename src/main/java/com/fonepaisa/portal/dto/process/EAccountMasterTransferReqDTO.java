package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;

import jakarta.annotation.PostConstruct;


import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.dto.ProcessDTO;
@Component
public class EAccountMasterTransferReqDTO extends ProcessDTO{
	private String merchant_id;
	private String e_account_id;
	private BigDecimal amount;
	private String hold_id;
	private String orig_tran_ref;
	private String remarks;
	public EAccountMasterTransferReqDTO(){
		super();
		this.merchant_id="";
		this.e_account_id = "";
		this.amount = CommonUtil.initAmount();
		this.hold_id = "";
		this.orig_tran_ref = "";
		this.remarks = "";
	}
	public void postConstruct() {
		if(this.merchant_id == null) {
			this.merchant_id="";
		}
		if(this.e_account_id == null) {
			this.e_account_id="";
		}
		if(this.amount == null) {
			this.amount = CommonUtil.initAmount();
		}
		if(this.hold_id == null) {
			this.hold_id = "";
		}
		if(this.orig_tran_ref == null) {
			this.orig_tran_ref = "";
		}
		if(this.remarks == null) {
			this.remarks = "";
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
	public String getHold_id() {
		return hold_id;
	}
	public void setHold_id(String hold_id) {
		this.hold_id = hold_id;
	}
	public String getOrig_tran_ref() {
		return orig_tran_ref;
	}
	public void setOrig_tran_ref(String orig_tran_ref) {
		this.orig_tran_ref = orig_tran_ref;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	
}
