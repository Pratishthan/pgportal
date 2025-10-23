package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class InquireAccountTransfersDTO  extends InquiryRequestDTO {
	 private String aggregator_id;
	 private ArrayList<String> merchant_id_list;
	 private String payout_start_date;//TODO
	 private String payout_end_date;
	 private String urn;
	 //private ArrayList<AccountTransfersDTO>   transaction_list;
	 private ArrayList<? extends Object>   transaction_list;
	 public InquireAccountTransfersDTO(){
		 super();
		 aggregator_id 			= "";
		 merchant_id_list 		= new ArrayList<String>();
		 payout_start_date 		= "";
		 payout_end_date 		= "";
		 urn					= "";
		 transaction_list		= new ArrayList<AccountTransfersDTO>(); 
	 }
	 
	public String getAggregator_id() {
		return aggregator_id;
	}

	public void setAggregator_id(String aggregator_id) {
		this.aggregator_id = aggregator_id;
	}

	public ArrayList<String> getMerchant_id_list() {
		return merchant_id_list;
	}

	public void setMerchant_id_list(ArrayList<String> merchant_id_list) {
		this.merchant_id_list = merchant_id_list;
	}

	public String getPayout_start_date() {
		return payout_start_date;
	}

	public void setPayout_start_date(String payout_start_date) {
		this.payout_start_date = payout_start_date;
	}

	public String getPayout_end_date() {
		return payout_end_date;
	}

	public void setPayout_end_date(String payout_end_date) {
		this.payout_end_date = payout_end_date;
	}

	public String getUrn() {
		return urn;
	}

	public void setUrn(String urn) {
		this.urn = urn;
	}
	
	public ArrayList<? extends Object> getTransaction_list() {
		return transaction_list;
	}

	public void setTransaction_list(ArrayList<? extends Object> transaction_list) {
		this.transaction_list = transaction_list;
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
