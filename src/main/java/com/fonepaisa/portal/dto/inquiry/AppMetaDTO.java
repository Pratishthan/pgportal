package com.fonepaisa.portal.dto.inquiry;

import org.springframework.stereotype.Component;
import com.fonepaisa.portal.dto.QryDTO;

@Component
public class AppMetaDTO extends QryDTO{
	private String merchant_id;
	private String meta_info;

	public AppMetaDTO(){
		this.setMeta_info("");
		this.setMerchant_id("");
	}
	public String getMeta_info() {
		return meta_info;
	}

	public void setMeta_info(String meta_info) {
		this.meta_info = meta_info;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

}
