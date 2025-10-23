package com.fonepaisa.fpportal.vo;


public class MerchantMapVO {
	private String img_src;
	private String orig_entity;
	private String merch_id;
	private String merch_name;
	private String invoice_no;
	private String succ_callback;
	private String fail_callback;
	private String addnl_info;
	private String form_elements;
	private String referer;
	private String respCode;
	public String getImg_src() {
		return img_src;
	}
	public void setImg_src(String img_src) {
		this.img_src = img_src;
	}
	public String getOrig_entity() {
		return orig_entity;
	}
	public void setOrig_entity(String orig_entity) {
		this.orig_entity = orig_entity;
	}
	public String getMerch_id() {
		return merch_id;
	}
	public void setMerch_id(String merch_id) {
		this.merch_id = merch_id;
	}
	public String getMerch_name() {
		return merch_name;
	}
	public void setMerch_name(String merch_name) {
		this.merch_name = merch_name;
	}
	public String getInvoice_no() {
		return invoice_no;
	}
	public void setInvoice_no(String invoice_no) {
		this.invoice_no = invoice_no;
	}
	public String getSucc_callback() {
		return succ_callback;
	}
	public void setSucc_callback(String succ_callback) {
		this.succ_callback = succ_callback;
	}
	public String getFail_callback() {
		return fail_callback;
	}
	public void setFail_callback(String fail_callback) {
		this.fail_callback = fail_callback;
	}
	public String getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}
	public String getForm_elements() {
		return form_elements;
	}
	public void setForm_elements(String form_elements) {
		this.form_elements = form_elements;
	}
	public String getReferer() {
		return referer;
	}
	public void setReferer(String referer) {
		this.referer = referer;
	}
	public String getRespCode() {
		return respCode;
	}
	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}
	@Override
	public String toString() {
		return "MerchantMapVO [img_src=" + img_src + ", orig_entity="
				+ orig_entity + ", merch_id=" + merch_id + ", merch_name="
				+ merch_name + ", invoice_no=" + invoice_no
				+ ", succ_callback=" + succ_callback + ", fail_callback="
				+ fail_callback + ", addnl_info=" + addnl_info
				+ ", form_elements=" + form_elements + ", referer=" + referer
				+ ", respCode=" + respCode + "]";
	}

}