package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;

public class BulkCollectPayDTO extends BatchProcessDTO{
	private String merchant_id;
	private String notify_flg ;
	private ArrayList<CollectPayData> requests;

	public BulkCollectPayDTO(){
		super();
		notify_flg ="Y";
		this.requests=new ArrayList<CollectPayData>();
	}

	
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}


	public String getNotify_flg() {
		return notify_flg;
	}


	public void setNotify_flg(String notify_flg) {
		this.notify_flg = notify_flg;
	}


	public ArrayList<CollectPayData> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<CollectPayData> requests) {
		this.requests = requests;
	}

	
}
