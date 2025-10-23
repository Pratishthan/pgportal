package com.fonepaisa.portal.dto.inquiry;

import org.springframework.stereotype.Component;
import com.fonepaisa.portal.dto.QryDTO;

@Component
public class FileMetaDTO extends QryDTO{
	private String merchant_id;
	private String file_name;
	private String url;
	private String param_info;
	
	public FileMetaDTO() {
		this.setMerchant_id("");
		this.setFile_name("");
		this.setUrl("");
		this.setParam_info("");
		
	}
	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public String getFile_name() {
		return file_name;
	}

	public void setFile_name(String file_name) {
		this.file_name = file_name;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getParam_info() {
		return param_info;
	}

	public void setParam_info(String param_info) {
		this.param_info = param_info;
	}

	
}
