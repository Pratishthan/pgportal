package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class InquireAccountVerifyDTO  extends InquiryRequestDTO {
	private String merchant_id;
	 private String batch_id;
	 private String request_id;
	 private String start_date;
	 private String end_date;
	 private String status;
	 private ArrayList<AccountVerifyInquireDTO>  requests;
	 public InquireAccountVerifyDTO(){
		 super();
		 merchant_id		= "";
		 batch_id			= "";
		 request_id			= "";
		 start_date 		= "";
		 end_date 			= "";
		 status				= "";
		 requests	= new ArrayList<AccountVerifyInquireDTO>(); 
	 }
	 
	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getBatch_id() {
		return batch_id;
	}


	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}


	public String getRequest_id() {
		return request_id;
	}


	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}


	public String getStart_date() {
		return start_date;
	}


	public void setStart_date(String start_date) {
		this.start_date = start_date;
	}


	public String getEnd_date() {
		return end_date;
	}


	public void setEnd_date(String end_date) {
		this.end_date = end_date;
	}


	public String getStatus() {
		return status;
	}


	public void setStatus(String status) {
		this.status = status;
	}


	public ArrayList<AccountVerifyInquireDTO> getRequests() {
		return requests;
	}


	public void setRequests(ArrayList<AccountVerifyInquireDTO> requests) {
		this.requests = requests;
	}



	@Override
	public String toString() {
		ObjectMapper mapper = new ObjectMapper();
		String object_string = null;
		try {
			object_string = mapper.writeValueAsString(this);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return object_string;
	}
}
