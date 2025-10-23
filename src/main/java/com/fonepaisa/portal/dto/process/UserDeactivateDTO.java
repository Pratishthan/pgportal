package com.fonepaisa.portal.dto.process;

import java.io.Serializable;

import com.fonepaisa.portal.dto.ProcessDTO;

public class UserDeactivateDTO extends ProcessDTO implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -4447649384466242685L;
	private String req_user_id;
	private String merchant_id;
	
	public UserDeactivateDTO(){
		req_user_id		= "";
		merchant_id = "";
	}

	public String getReq_user_id() {
		return req_user_id;
	}
	public void setReq_user_id(String req_user_id) {
		this.req_user_id = req_user_id;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	
}
