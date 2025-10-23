package com.fonepaisa.portal.dto.process;

import java.io.Serializable;

import com.fonepaisa.portal.dto.ProcessDTO;

public class MerchantPayoutReleaseDTO extends ProcessDTO implements Serializable{
	private static final long serialVersionUID = -4447649384466242684L;
	private String merchant_id;
	public MerchantPayoutReleaseDTO(){
		merchant_id="";
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	

}
