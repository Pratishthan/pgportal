package com.fonepaisa.portal.dto.process.invoice;

import java.io.Serializable;

import org.springframework.stereotype.Component;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;

@Component
public class MerchMaintainanceDTO extends FileMaintenanceDTO implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7919344239870804774L;
	private String merchant_id;

	public MerchMaintainanceDTO() {
		super();
		merchant_id = "";
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

}
