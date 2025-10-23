package com.fonepaisa.portal.dto.process;

import java.io.Serializable;
import java.math.BigDecimal;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.dto.ProcessDTO;

public class ReplayPaymentDTO extends ProcessDTO implements Serializable{
	private static final long serialVersionUID = 3891275060276436367L;
	private String merchant_id;
	private String pg_id;
	private String consumer_mobile;
	private String consumer_email;
	private String consumer_ref;
	private String auth_reference;
	private String payment_type;
	private String payment_detail_1;
	private String payment_detail_2;
	private String payment_detail_3;
	private String payment_detail_4;
	private String note;
	private String addnl_info;
	private BigDecimal amt;
	private String payment_reference;
	private String tran_date;
	private String settlement_date;
	
	
	public ReplayPaymentDTO() {
		super();
		merchant_id="";
		pg_id="";
		consumer_mobile="";
		consumer_email="";
		consumer_ref="";
		auth_reference="";
		payment_type="";
		payment_detail_1="";
		payment_detail_2="";
		payment_detail_3="";
		payment_detail_4="";
		note="";
		addnl_info="";
		amt=CommonUtil.initAmount();
		payment_reference="";
		tran_date="";
		settlement_date="";
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getPg_id() {
		return pg_id;
	}
	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}
	
	public String getTran_date() {
		return tran_date;
	}
	public void setTran_date(String tran_date) {
		this.tran_date = tran_date;
	}
	public String getPayment_type() {
		return payment_type;
	}
	public void setPayment_type(String payment_type) {
		this.payment_type = payment_type;
	}
	public String getPayment_detail_1() {
		return payment_detail_1;
	}
	public void setPayment_detail_1(String payment_detail_1) {
		this.payment_detail_1 = payment_detail_1;
	}
	public String getPayment_detail_2() {
		return payment_detail_2;
	}
	public void setPayment_detail_2(String payment_detail_2) {
		this.payment_detail_2 = payment_detail_2;
	}
	public String getPayment_detail_3() {
		return payment_detail_3;
	}
	public void setPayment_detail_3(String payment_detail_3) {
		this.payment_detail_3 = payment_detail_3;
	}
	public String getPayment_detail_4() {
		return payment_detail_4;
	}
	public void setPayment_detail_4(String payment_detail_4) {
		this.payment_detail_4 = payment_detail_4;
	}
	public String getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}
	public BigDecimal getAmt() {
		return amt;
	}
	public void setAmt(BigDecimal amt) {
		this.amt = amt;
	}
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getSettlement_date() {
		return settlement_date;
	}
	public void setSettlement_date(String settlement_date) {
		this.settlement_date = settlement_date;
	}
	public String getConsumer_mobile() {
		return consumer_mobile;
	}
	public void setConsumer_mobile(String consumer_mobile) {
		this.consumer_mobile = consumer_mobile;
	}
	public String getConsumer_email() {
		return consumer_email;
	}
	public void setConsumer_email(String consumer_email) {
		this.consumer_email = consumer_email;
	}
	public String getConsumer_ref() {
		return consumer_ref;
	}
	public void setConsumer_ref(String consumer_ref) {
		this.consumer_ref = consumer_ref;
	}
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	public String getAuth_reference() {
		return auth_reference;
	}
	public void setAuth_reference(String auth_reference) {
		this.auth_reference = auth_reference;
	}
}
