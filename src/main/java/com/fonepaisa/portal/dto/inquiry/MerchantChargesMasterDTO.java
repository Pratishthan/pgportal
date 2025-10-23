package com.fonepaisa.portal.dto.inquiry;
import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
public class MerchantChargesMasterDTO  extends BatchProcessRecordDTO{

//	private String merch_id;
	private ArrayList<MerchantChargesList> requests;
	
/*	public String getMerch_id() {
		return merch_id;
	}
	public void setMerch_id(String merch_id) {
		this.merch_id = merch_id;
	} */
	public ArrayList<MerchantChargesList> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<MerchantChargesList> requests) {
		this.requests = requests;
	}
	
}
