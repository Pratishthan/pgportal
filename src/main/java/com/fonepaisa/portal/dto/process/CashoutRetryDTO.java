
package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.ProcessDTO;

public class CashoutRetryDTO extends ProcessDTO{
	private String urn;
	private String orig_request_id;
	private String new_request_id;
	private String new_urn;
	private String merchant_id;
	private CashoutGroupedRecordDTO grouped_req;
	
	public CashoutRetryDTO() {
		super();
		urn = "";
		orig_request_id = "";
		new_request_id = "";
		new_urn = "";
		merchant_id = "";
		grouped_req = new CashoutGroupedRecordDTO();
	}
	public String getUrn() {
		return urn;
	}
	public void setUrn(String urn) {
		this.urn = urn;
	}
	
	public String getOrig_request_id() {
		return orig_request_id;
	}
	public void setOrig_request_id(String orig_request_id) {
		this.orig_request_id = orig_request_id;
	}
	public String getNew_request_id() {
		return new_request_id;
	}
	public void setNew_request_id(String new_request_id) {
		this.new_request_id = new_request_id;
	}
	public String getNew_urn() {
		return new_urn;
	}
	public void setNew_urn(String new_urn) {
		this.new_urn = new_urn;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public CashoutGroupedRecordDTO getGrouped_req() {
		return grouped_req;
	}
	public void setGrouped_req(CashoutGroupedRecordDTO grouped_req) {
		this.grouped_req = grouped_req;
	}
	
	
}
