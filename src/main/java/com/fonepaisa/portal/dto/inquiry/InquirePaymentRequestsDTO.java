package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.common.InquirePaymentRequest;
@Component

public class InquirePaymentRequestsDTO extends InquiryRequestDTO  {
	private String status;
	private String from_date;
	private String to_date;
	private ArrayList<InquirePaymentRequest> requests;
	private String operator_id;
	private String int_operator_id;
	private String search;
	private String store_id;
	private String merchant_id;
	private String consumer_instn_id;
	private String consumer_id;
	private String int_consumer_id;
	private String int_consumer_instn_id;
	private Double from_amt;
	private Double to_amt;
	private String payment_reference;
	@JsonIgnore
	private String from_date_id;
	@JsonIgnore
	private String to_date_id;

	public InquirePaymentRequestsDTO(){
		super();
		requests =  new ArrayList<InquirePaymentRequest>();
		setStatus("");
		from_date="";
		to_date="";
		operator_id="";
		int_operator_id="";
		search="";
		store_id="";
		merchant_id="";
		consumer_instn_id="";
		consumer_id="";
		int_consumer_id="";
		setFrom_amt(0.0);
		setTo_amt(0.0);
		setMore_exists("");
		payment_reference="";
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	
	public String getOperator_id(){
		return operator_id;
	}
	public void setOperator_id(String operator_id){
		this.operator_id = operator_id;
	}
	
	public String getSearch() {
		return search;
	}
	public void setSearch(String search) {
		this.search = search;
	}
	public String getTo_date(){
		return to_date;
	}
	public void setTo_date(String to_date){
		this.to_date = to_date;
	}
	
	public String getStore_id(){
		return store_id;
	}
	public void setStore_id(String store_id){
		this.store_id = store_id;
	}
	public String getFrom_date(){
		return from_date;
	}
	
	public String getConsumer_instn_id() {
		return consumer_instn_id;
	}
	public void setConsumer_instn_id(String consumer_instn_id) {
		this.consumer_instn_id = consumer_instn_id;
	}
	public String getConsumer_id() {
		return consumer_id;
	}
	public void setConsumer_id(String consumer_id) {
		this.consumer_id = consumer_id;
	}
	public void setFrom_date(String from_date){
		this.from_date = from_date;
	}
	
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	
	public String getInt_operator_id() {
		return int_operator_id;
	}
	public void setInt_operator_id(String int_operator_id) {
		this.int_operator_id = int_operator_id;
	}
	public String getInt_consumer_id() {
		return int_consumer_id;
	}
	public void setInt_consumer_id(String int_consumer_id) {
		this.int_consumer_id = int_consumer_id;
	}
	public String getInt_consumer_instn_id() {
		return int_consumer_instn_id;
	}
	public void setInt_consumer_instn_id(String int_consumer_instn_id) {
		this.int_consumer_instn_id = int_consumer_instn_id;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public Double getFrom_amt() {
		return from_amt;
	}
	public void setFrom_amt(Double from_amt) {
		this.from_amt = from_amt;
	}
	public Double getTo_amt() {
		return to_amt;
	}
	public void setTo_amt(Double to_amt) {
		this.to_amt = to_amt;
	}
	public ArrayList<InquirePaymentRequest> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<InquirePaymentRequest> result) {
		this.requests = result;
	}
	public ArrayList<?> fetchResultSet(){
		return this.requests;
	}
	public String getFrom_date_id() {
		return from_date_id;
	}
	public void setFrom_date_id(String from_date_id) {
		this.from_date_id = from_date_id;
	}
	public String getTo_date_id() {
		return to_date_id;
	}
	public void setTo_date_id(String to_date_id) {
		this.to_date_id = to_date_id;
	}
	
}
