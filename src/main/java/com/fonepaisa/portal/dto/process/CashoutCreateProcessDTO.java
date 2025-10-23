package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.ProcessDTO;

public class CashoutCreateProcessDTO extends ProcessDTO {

	private String merchant_id;
	private CashoutProcessRecordDTO request;
	private String batch_id;
	private String otp_req_reqd;
	
	public CashoutCreateProcessDTO(){
		super();
		merchant_id ="";
		request = new CashoutProcessRecordDTO();
		batch_id= "";
		otp_req_reqd = "";
	}


	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public CashoutProcessRecordDTO getRequest() {
		return request;
	}
	public void setRequest(CashoutProcessRecordDTO request) {
		this.request = request;
	}
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	public String getOtp_req_reqd() {
		return otp_req_reqd;
	}
	public void setOtp_req_reqd(String otp_req_reqd) {
		this.otp_req_reqd = otp_req_reqd;
	}
}
