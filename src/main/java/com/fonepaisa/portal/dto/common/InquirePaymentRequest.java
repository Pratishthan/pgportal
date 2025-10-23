package com.fonepaisa.portal.dto.common;

import java.io.Serializable;
import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquireResultDTO;



public class InquirePaymentRequest  implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 6983152032403246502L;
	private String name;
	private long ver;
	private String payment_reference;
	private String payment_date;
	private String invoice_id;
	private String store_id;
	private String operator_device_id;
	private String fmt_operator_id;
	private String cr_dr_ind;
	private Double invoice_amt;
	private Double total_amt;
	private String remarks;
	private String sub_status;
	private String related_reference;
	private String short_code;
	private ArrayList<InquirePaymentAuthDetail> payment_list;
	private String consumer_instn_id;
	private String consumer_id;
	private String fmt_consumer_id;
	private String consumer_first_name;
	private String consumer_last_name;
	private String mobile_no;
	private String email;
	private String orig_txn_type;
	private String index;
	private String pg_url_shortcode;
	private String invoice_date;
	private String addnl_info;
	private Double revd_amt;
	private Double rev_amt;
	private String event_id;
	private String merchant_id;
	private String merchant_name;
	private String error_desc;
	private String payout_flag;
	private String confirm_id;
	private String auth_id;
	private String sub_status_dw;
	private String addnl_info_dw;
	private String pay_type_dw;
	private String payer_dtl_dw;
	public InquirePaymentRequest() {
		name="";
		ver=0;
		payment_reference="";
		payment_date="";
		invoice_id="";
		store_id="";
		operator_device_id="";
		fmt_operator_id="";
		cr_dr_ind="";
		setInvoice_amt(0.0);
		setTotal_amt(0.0);
		remarks="";
		sub_status="";
		related_reference="";
		short_code="";
		consumer_instn_id="";
		consumer_id="";
		fmt_consumer_id="";
		consumer_first_name="";
		consumer_last_name="";
		mobile_no="";
		email="";
		orig_txn_type="";
		index="";
		pg_url_shortcode="";
		invoice_date="";
		addnl_info="";
		setRevd_amt(0.0);
		rev_amt=0.0;
		event_id="";
		setMerchant_id("");
		merchant_name = "";
		error_desc="";
		payment_list= new ArrayList<InquirePaymentAuthDetail>();
		setPayout_flag("");
		setConfirm_id("");
		setAuth_id("");
		setSub_status_dw("");
		setAddnl_info_dw("");
	}
	
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public long getVer() {
		return ver;
	}
	public void setVer(long ver) {
		this.ver = ver;
	}
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(String payment_date) {
		this.payment_date = payment_date;
	}
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	public String getOperator_device_id() {
		return operator_device_id;
	}
	public void setOperator_device_id(String operator_device_id) {
		this.operator_device_id = operator_device_id;
	}
	public String getFmt_operator_id() {
		return fmt_operator_id;
	}
	public void setFmt_operator_id(String fmt_operator_id) {
		this.fmt_operator_id = fmt_operator_id;
	}
	public String getCr_dr_ind() {
		return cr_dr_ind;
	}
	public void setCr_dr_ind(String cr_dr_ind) {
		this.cr_dr_ind = cr_dr_ind;
	}
	
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getSub_status() {
		return sub_status;
	}
	public void setSub_status(String sub_status) {
		this.sub_status = sub_status;
	}
	public String getRelated_reference() {
		return related_reference;
	}
	public void setRelated_reference(String related_reference) {
		this.related_reference = related_reference;
	}
	public String getShort_code() {
		return short_code;
	}
	public void setShort_code(String short_code) {
		this.short_code = short_code;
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
	public String getFmt_consumer_id() {
		return fmt_consumer_id;
	}
	public void setFmt_consumer_id(String fmt_consumer_id) {
		this.fmt_consumer_id = fmt_consumer_id;
	}
	public String getConsumer_first_name() {
		return consumer_first_name;
	}
	public void setConsumer_first_name(String consumer_first_name) {
		this.consumer_first_name = consumer_first_name;
	}
	public String getConsumer_last_name() {
		return consumer_last_name;
	}
	public void setConsumer_last_name(String consumer_last_name) {
		this.consumer_last_name = consumer_last_name;
	}
	public String getOrig_txn_type() {
		return orig_txn_type;
	}
	public void setOrig_txn_type(String orig_txn_type) {
		this.orig_txn_type = orig_txn_type;
	}
	
	
	public String getIndex() {
		return index;
	}
	public void setIndex(String index) {
		this.index = index;
	}
	
	public String getPg_url_shortcode() {
		return pg_url_shortcode;
	}
	public void setPg_url_shortcode(String pg_url_shortcode) {
		this.pg_url_shortcode = pg_url_shortcode;
	}
	
	public String getInvoice_date() {
		return invoice_date;
	}
	public void setInvoice_date(String invoice_date) {
		this.invoice_date = invoice_date;
	}
	public String getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	

	public Double getRev_amt() {
		return rev_amt;
	}
	public void setRev_amt(Double rev_amt) {
		this.rev_amt = rev_amt;
	}
	
	public String getError_desc() {
		return error_desc;
	}
	public void setError_desc(String error_desc) {
		this.error_desc = error_desc;
	}


	public Double getRevd_amt() {
		return revd_amt;
	}


	public void setRevd_amt(Double revd_amt) {
		this.revd_amt = revd_amt;
	}


	public Double getInvoice_amt() {
		return invoice_amt;
	}


	public void setInvoice_amt(Double invoice_amt) {
		this.invoice_amt = invoice_amt;
	}


	public Double getTotal_amt() {
		return total_amt;
	}


	public void setTotal_amt(Double total_amt) {
		this.total_amt = total_amt;
	}


	public ArrayList<InquirePaymentAuthDetail> getPayment_list() {
		return payment_list;
	}


	public void setPayer_list(ArrayList<InquirePaymentAuthDetail> payment_list) {
		this.payment_list = payment_list;
	}


	public String getMobile_no() {
		return mobile_no;
	}


	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}


	public String getEmail() {
		return email;
	}


	public void setEmail(String email) {
		this.email = email;
	}


	public String getPayout_flag() {
		return payout_flag;
	}


	public void setPayout_flag(String payout_flag) {
		this.payout_flag = payout_flag;
	}


	public String getMerchant_id() {
		return merchant_id;
	}


	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}


	public String getMerchant_name() {
		return merchant_name;
	}


	public void setMerchant_name(String merchant_name) {
		this.merchant_name = merchant_name;
	}


	public String getConfirm_id() {
		return confirm_id;
	}


	public void setConfirm_id(String confirm_id) {
		this.confirm_id = confirm_id;
	}


	public String getAuth_id() {
		return auth_id;
	}


	public void setAuth_id(String auth_id) {
		this.auth_id = auth_id;
	}


	public String getSub_status_dw() {
		return sub_status_dw;
	}


	public void setSub_status_dw(String sub_status_dw) {
		this.sub_status_dw = sub_status_dw;
	}


	public String getAddnl_info_dw() {
		return addnl_info_dw;
	}


	public void setAddnl_info_dw(String addnl_info_dw) {
		this.addnl_info_dw = addnl_info_dw;
	}


	public void setPayment_list(ArrayList<InquirePaymentAuthDetail> payment_list) {
		this.payment_list = payment_list;
	}


	public String getPay_type_dw() {
		return pay_type_dw;
	}


	public void setPay_type_dw(String pay_type_dw) {
		this.pay_type_dw = pay_type_dw;
	}


	public String getPayer_dtl_dw() {
		return payer_dtl_dw;
	}


	public void setPayer_dtl_dw(String payer_dtl_dw) {
		this.payer_dtl_dw = payer_dtl_dw;
	}


	@Override
	public String toString() {
		return "InquirePaymentRequest [name=" + name + ", ver=" + ver + ", payment_reference=" + payment_reference
				+ ", payment_date=" + payment_date + ", invoice_id=" + invoice_id + ", store_id=" + store_id
				+ ", operator_device_id=" + operator_device_id + ", fmt_operator_id=" + fmt_operator_id + ", cr_dr_ind="
				+ cr_dr_ind + ", invoice_amt=" + invoice_amt + ", total_amt=" + total_amt + ", remarks=" + remarks
				+ ", sub_status=" + sub_status + ", related_reference=" + related_reference + ", short_code="
				+ short_code + ", payment_list=" + payment_list + ", consumer_instn_id=" + consumer_instn_id
				+ ", consumer_id=" + consumer_id + ", fmt_consumer_id=" + fmt_consumer_id + ", consumer_first_name="
				+ consumer_first_name + ", consumer_last_name=" + consumer_last_name + ", mobile_no=" + mobile_no
				+ ", email=" + email + ", orig_txn_type=" + orig_txn_type + ", index=" + index + ", pg_url_shortcode="
				+ pg_url_shortcode + ", invoice_date=" + invoice_date + ", addnl_info=" + addnl_info + ", revd_amt="
				+ revd_amt + ", rev_amt=" + rev_amt + ", event_id=" + event_id + ", merchant_id=" + merchant_id
				+ ", merchant_name=" + merchant_name + ", error_desc=" + error_desc + ", payout_flag=" + payout_flag
				+ ", confirm_id=" + confirm_id + ", auth_id=" + auth_id + ", sub_status_dw=" + sub_status_dw
				+ ", addnl_info_dw=" + addnl_info_dw + ", pay_type_dw=" + pay_type_dw + ", payer_dtl_dw=" + payer_dtl_dw
				+ "]";
	}
	
}
