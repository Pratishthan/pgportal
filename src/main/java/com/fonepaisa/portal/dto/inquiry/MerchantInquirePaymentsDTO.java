package com.fonepaisa.portal.dto.inquiry;

import java.math.BigDecimal;
import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.common.InquirePayList;
@Component

public class MerchantInquirePaymentsDTO extends InquiryRequestDTO  {
	private String status;
	private String from_date;
	private String to_date;
	private ArrayList<InquirePayList> pay_list;
	private String operator_id;
	private String int_operator_id;
	private String device_type;
	private String search;
	private String store_id;
	private String merchant_id;
	private String consumer_instn_id;
	private String consumer_id;
	private String int_consumer_id;
	private BigDecimal from_amt;
	private BigDecimal to_amt;
	private String more_exists;
	private Integer start_num;
	private Integer end_num;
	private String txn_list_ref;
	private String payment_reference;
	public MerchantInquirePaymentsDTO(){
		setStatus("");
		from_date="";
		to_date="";
		operator_id="";
		int_operator_id="";
		device_type="";
		search="";
		store_id="";
		merchant_id="";
		consumer_instn_id="";
		consumer_id="";
		int_consumer_id="";
		setFrom_amt(new BigDecimal("0.0"));
		setTo_amt(new BigDecimal("0.0"));
		more_exists="";
		setStart_num(0);
		setEnd_num(0);
		txn_list_ref="";
		payment_reference="";
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	
	
	public String getDevice_type() {
		return device_type;
	}
	public void setDevice_type(String device_type) {
		this.device_type = device_type;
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
	
	
	public ArrayList<InquirePayList> getPay_list() {
		return pay_list;
	}
	public void setPay_list(ArrayList<InquirePayList> pay_list) {
		this.pay_list = pay_list;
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
	public String getMore_exists() {
		return more_exists;
	}
	public void setMore_exists(String more_exists) {
		this.more_exists = more_exists;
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
	
	public String getTxn_list_ref() {
		return txn_list_ref;
	}
	public void setTxn_list_ref(String txn_list_ref) {
		this.txn_list_ref = txn_list_ref;
	}
	
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public BigDecimal getFrom_amt() {
		return from_amt;
	}
	public void setFrom_amt(BigDecimal from_amt) {
		this.from_amt = from_amt;
	}
	public BigDecimal getTo_amt() {
		return to_amt;
	}
	public void setTo_amt(BigDecimal to_amt) {
		this.to_amt = to_amt;
	}
	public Integer getStart_num() {
		return start_num;
	}
	public void setStart_num(Integer start_num) {
		this.start_num = start_num;
	}
	public Integer getEnd_num() {
		return end_num;
	}
	public void setEnd_num(Integer end_num) {
		this.end_num = end_num;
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
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	
}
