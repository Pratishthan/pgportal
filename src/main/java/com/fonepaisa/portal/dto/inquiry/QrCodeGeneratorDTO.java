package com.fonepaisa.portal.dto.inquiry;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fonepaisa.portal.dto.ProcessDTO;

public class QrCodeGeneratorDTO extends ProcessDTO{
	
	@JsonIgnore
	private int qr_type;
	private String store_id;
	private String consumer_ref;
	private String attempt_ref;
	private Double amount;
	private String merchant_id;
	private String uri;
	private String encoded_str;
	
	private String fgColor;
	private String bgColor;
	
	public QrCodeGeneratorDTO(){
		 super();
		 qr_type 			= 0;
		 store_id 			= "";
		 consumer_ref 		= "";
		 attempt_ref 		= "";
		 amount				= 0.0;
		 merchant_id		= "";
		 uri				= "";
		 encoded_str		= "";
		 fgColor		    = "";
		 bgColor		    = "";
	}
	public int getQr_type() {
		return qr_type;
	}
	public void setQr_type(int qr_type) {
		this.qr_type = qr_type;
	}
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	public String getConsumer_ref() {
		return consumer_ref;
	}
	public void setConsumer_ref(String consumer_ref) {
		this.consumer_ref = consumer_ref;
	}
	public String getAttempt_ref() {
		return attempt_ref;
	}
	public void setAttempt_ref(String attempt_ref) {
		this.attempt_ref = attempt_ref;
	}
	public Double getAmount() {
		return amount;
	}
	public void setAmount(Double amount) {
		this.amount = amount;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getUri() {
		return uri;
	}
	public void setUri(String uri) {
		this.uri = uri;
	}
	public String getEncoded_str() {
		return encoded_str;
	}
	public void setEncoded_str(String encoded_str) {
		this.encoded_str = encoded_str;
	}
	public String getFgColor() {
		return fgColor;
	}
	public void setFgColor(String fgColor) {
		this.fgColor = fgColor;
	}
	public String getBgColor() {
		return bgColor;
	}
	public void setBgColor(String bgColor) {
		this.bgColor = bgColor;
	}
	

	
}
