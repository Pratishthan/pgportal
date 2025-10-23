package com.fonepaisa.portal.dto.process;

import java.io.Serializable;
import java.math.BigDecimal;

import com.fonepaisa.portal.dto.ProcessDTO;

public class MerchantDeactivateDTO extends ProcessDTO implements Serializable{

	private static final long serialVersionUID = -4447649384466242184L;
	private String merchant_id;
	private String merchantFlag;
	public MerchantDeactivateDTO(){
		merchant_id="";
		merchantFlag="";
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public String getMerchantFlag() {
		return merchantFlag;
	}

	public void setMerchantFlag(String merchantFlag) {
		this.merchantFlag = merchantFlag;
	}
	

}
