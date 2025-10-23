package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class ReplayPosPaymentRecordDTO  extends BatchProcessRecordDTO{
	private String srl_num;
	private String merchant_id;
	private String store_id;
	private String pos_id;
	private String terminal_id;
	private String tran_date;
	private BigDecimal amt;
	private String reference;
	private String card_type;
	private String network;
	private String brand;
	private String card_no;
	private String card_info;
	private String payment_addnl_info;
	private String payee_addnl_info;
	private String payer_addnl_info;

	public ReplayPosPaymentRecordDTO(){
		merchant_id="";
		store_id="";
		pos_id="";
		terminal_id="";
		tran_date="";
		amt=new BigDecimal(0.0);
		reference="";
		payment_addnl_info="";
		payee_addnl_info="";
		payer_addnl_info="";
		card_no="";
		card_type="";
		network="";
		brand="";
		card_info="";
	}
	public String getCard_type() {
		return card_type;
	}
	public void setCard_type(String card_type) {
		this.card_type = card_type;
	}
	public String getNetwork() {
		return network;
	}
	public void setNetwork(String network) {
		this.network = network;
	}
	public String getBrand() {
		return brand;
	}
	public void setBrand(String brand) {
		this.brand = brand;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	public String getPos_id() {
		return pos_id;
	}
	public void setPos_id(String pos_id) {
		this.pos_id = pos_id;
	}
	public String getTran_date() {
		return tran_date;
	}
	public void setTran_date(String tran_date) {
		this.tran_date = tran_date;
	}
	public BigDecimal getAmt() {
		return amt;
	}
	public void setAmt(BigDecimal amt) {
		this.amt = amt;
	}
	public String getReference() {
		return reference;
	}
	public void setReference(String reference) {
		this.reference = reference;
	}
	public String getPayment_addnl_info() {
		return payment_addnl_info;
	}
	public void setPayment_addnl_info(String payment_addnl_info) {
		this.payment_addnl_info = payment_addnl_info;
	}
	public String getPayee_addnl_info() {
		return payee_addnl_info;
	}
	public void setPayee_addnl_info(String payee_addnl_info) {
		this.payee_addnl_info = payee_addnl_info;
	}
	public String getPayer_addnl_info() {
		return payer_addnl_info;
	}
	public void setPayer_addnl_info(String payer_addnl_info) {
		this.payer_addnl_info = payer_addnl_info;
	}
	public String getTerminal_id() {
		return terminal_id;
	}
	public void setTerminal_id(String terminal_id) {
		this.terminal_id = terminal_id;
	}
	public String getCard_no() {
		return card_no;
	}
	public void setCard_no(String card_no) {
		this.card_no = card_no;
	}
	public String getCard_info() {
		return card_info;
	}
	public void setCard_info(String card_info) {
		this.card_info = card_info;
	}
	public String getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	
}
