package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class EAccountTranInquiryDTO extends InquiryRequestDTO{
	private String orig_tran_ref;
	private String from_date;
	private String to_date;
	private ArrayList<EAccountTranInq> tran_list;  
	private String merchant_id;
	private String e_account_id;
	
	public EAccountTranInquiryDTO() {
		super();
		this.orig_tran_ref = "";
		this.from_date = "";
		this.to_date = "";
		this.tran_list = new ArrayList<EAccountTranInq>();
		this.merchant_id = "";
		this.e_account_id = "";
	}
	public void postConstruct() {
		if(this.orig_tran_ref == null){
			this.orig_tran_ref = "";
		}
		if(this.from_date == null){
			this.from_date = "";
		}
		if(this.to_date == null){
			this.to_date = "";
		}
		if(this.tran_list == null){
			this.tran_list =  new ArrayList<EAccountTranInq>();
		}
		if(this.merchant_id == null){
			this.merchant_id = "";
		}
		if(this.e_account_id == null){
			this.e_account_id = "";
		}
	}
	public String getFrom_date() {
		return from_date;
	}
	public void setFrom_date(String from_date) {
		this.from_date = from_date;
	}
	public String getTo_date() {
		return to_date;
	}
	public void setTo_date(String to_date) {
		this.to_date = to_date;
	}
	public ArrayList<EAccountTranInq> getTran_list() {
		return tran_list;
	}
	public void setTran_list(ArrayList<EAccountTranInq> tran_list) {
		this.tran_list = tran_list;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getE_account_id() {
		return e_account_id;
	}
	public void setE_account_id(String e_account_id) {
		this.e_account_id = e_account_id;
	}
	public String getOrig_tran_ref() {
		return orig_tran_ref;
	}
	public void setOrig_tran_ref(String orig_tran_ref) {
		this.orig_tran_ref = orig_tran_ref;
	}
	
}
