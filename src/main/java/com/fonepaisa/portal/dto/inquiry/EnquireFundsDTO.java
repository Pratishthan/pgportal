package com.fonepaisa.portal.dto.inquiry;

import java.math.BigDecimal;
import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class EnquireFundsDTO extends InquiryRequestDTO{
	private String from_date;
	private String to_date;
	private String event_id;
	private String status;
	private String bpi_status;
	private String incl_status_list;
	private String excl_status_list;
	private String request_id;
	private String acct_num;
	private String batch_id;
	ArrayList<? extends Object> tran_list;
	private String urn;
	private String bank_reference;
	private BigDecimal total_transfer_amount ;
	private String merchant_id;
	
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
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
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getBpi_status() {
		return bpi_status;
	}
	public void setBpi_status(String bpi_status) {
		this.bpi_status = bpi_status;
	}
	public String getIncl_status_list() {
		return incl_status_list;
	}
	public void setIncl_status_list(String incl_status_list) {
		this.incl_status_list = incl_status_list;
	}
	public String getExcl_status_list() {
		return excl_status_list;
	}
	public void setExcl_status_list(String excl_status_list) {
		this.excl_status_list = excl_status_list;
	}
	public String getRequest_id() {
		return request_id;
	}
	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}
	public String getAcct_num() {
		return acct_num;
	}
	public void setAcct_num(String acct_num) {
		this.acct_num = acct_num;
	}
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	public ArrayList<? extends Object> getTran_list() {
		return tran_list;
	}
	public void setTran_list(ArrayList<? extends Object> tran_list) {
		this.tran_list = tran_list;
	}
	public String getUrn() {
		return urn;
	}
	public void setUrn(String urn) {
		this.urn = urn;
	}
	public String getBank_reference() {
		return bank_reference;
	}
	public void setBank_reference(String bank_reference) {
		this.bank_reference = bank_reference;
	}
	public BigDecimal getTotal_transfer_amount() {
		return total_transfer_amount;
	}
	public void setTotal_transfer_amount(BigDecimal total_transfer_amount) {
		this.total_transfer_amount = total_transfer_amount;
	}
	


}
