package com.fonepaisa.fpportal.dto;

import com.fonepaisa.portal.db.core.BPI;

public class MerchPayoutList extends BPI{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String beneName;
	private String merchId;
	private String merchName;
	public String getBeneName() {
		return beneName;
	}

	public void setBeneName(String beneName) {
		this.beneName = beneName;
	}

	public String getMerchId() {
		return merchId;
	}

	public void setMerchId(String merchId) {
		this.merchId = merchId;
	}

	public String getMerchName() {
		return merchName;
	}

	public void setMerchName(String merchName) {
		this.merchName = merchName;
	}

	@Override
	public String toString() {
		return "MerchPayoutList [beneName=" + beneName + ", merchId=" + merchId
				+ ", merchName=" + merchName + "BPI = "+super.toString() + "]";
	}
	
}
