package com.fonepaisa.portal.dto.process;

import java.io.Serializable;
import java.math.BigDecimal;

import com.fonepaisa.portal.dto.ProcessDTO;

public class AdviceCreditWalletDTO extends ProcessDTO implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -4447649384466242685L;
	private BigDecimal amount;
	private String request_id;
	private String pg_id;
	private String remarks;
	private String merchant_id;
	private String wallet_id;
	
	public AdviceCreditWalletDTO(){
		setAmount(new BigDecimal(0.0));
		request_id="";
		setPg_id("");
		remarks="";
		merchant_id="";
		wallet_id="";
	}

	public String getRequest_id() {
		return request_id;
	}

	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}



	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public String getWallet_id() {
		return wallet_id;
	}

	public void setWallet_id(String wallet_id) {
		this.wallet_id = wallet_id;
	}

	public String getPg_id() {
		return pg_id;
	}

	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	

}
