package com.fonepaisa.portal.dto.common;

import java.math.BigDecimal;

import com.fonepaisa.portal.common.CommonUtil;

public class AttemptData {
	private String state;
	private String pg_id;
	private String additional_data;
	private String attempt_date;
	private String instrument_detail;
	private String payment_type;
	private String instrument_type;
	private String session_id;
	private BigDecimal total;
	private String bank;
	private String brand;
	private String card_type;
	private Character international;
	private Character type;
	private String card_holder_name;
	private String ip_address;
	private BigDecimal revd_amt;
	private String epg_id;
	private String fp_err_msg_fp_err_code;
	
	public AttemptData() {
		state="";
		pg_id="";
		additional_data="";
		attempt_date="";
		instrument_detail="";
		payment_type="";
		instrument_type="";
		session_id="";
		total=CommonUtil.initAmount();
		bank="";
		brand="";
		card_type="";
		card_holder_name="";
		ip_address="";
		revd_amt=CommonUtil.initAmount();
		epg_id="";
		fp_err_msg_fp_err_code="";
	}
	public String getEpg_id() {
		return epg_id;
	}
	public void setEpg_id(String epg_id) {
		this.epg_id = epg_id;
	}
	public String getFp_err_msg_fp_err_code() {
		return fp_err_msg_fp_err_code;
	}
	public void setFp_err_msg_fp_err_code(String fp_err_msg_fp_err_code) {
		this.fp_err_msg_fp_err_code = fp_err_msg_fp_err_code;
	}
	public String getSession_id() {
		return session_id;
	}
	public void setSession_id(String session_id) {
		this.session_id = session_id;
	}
	public BigDecimal getTotal() {
		return total;
	}
	public void setTotal(BigDecimal total) {
		this.total = total;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public String getPg_id() {
		return pg_id;
	}
	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}
	public String getAdditional_data() {
		return additional_data;
	}
	public void setAdditional_data(String additional_data) {
		this.additional_data = additional_data;
	}
	public String getAttempt_date() {
		return attempt_date;
	}
	public void setAttempt_date(String attempt_date) {
		this.attempt_date = attempt_date;
	}
	public String getInstrument_detail() {
		return instrument_detail;
	}
	public void setInstrument_detail(String instrument_detail) {
		this.instrument_detail = instrument_detail;
	}
	public String getPayment_type() {
		return payment_type;
	}
	public void setPayment_type(String payment_type) {
		this.payment_type = payment_type;
	}
	public String getInstrument_type() {
		return instrument_type;
	}
	public void setInstrument_type(String instrument_type) {
		this.instrument_type = instrument_type;
	}
	public String getBank() {
		return bank;
	}
	public void setBank(String bank) {
		this.bank = bank;
	}
	public String getBrand() {
		return brand;
	}
	public void setBrand(String brand) {
		this.brand = brand;
	}
	public String getCard_type() {
		return card_type;
	}
	public void setCard_type(String card_type) {
		this.card_type = card_type;
	}
	public Character getInternational() {
		return international;
	}
	public void setInternational(Character international) {
		this.international = international;
	}
	public Character getType() {
		return type;
	}
	public void setType(Character type) {
		this.type = type;
	}
	
	public String getCard_holder_name() {
		return card_holder_name;
	}
	public void setCard_holder_name(String card_holder_name) {
		this.card_holder_name = card_holder_name;
	}
	
	public String getIp_address() {
		return ip_address;
	}
	public void setIp_address(String ip_address) {
		this.ip_address = ip_address;
	}
	public BigDecimal getRevd_amt() {
		return revd_amt;
	}
	public void setRevd_amt(BigDecimal revd_amt) {
		this.revd_amt = revd_amt;
	}
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "AttemptData [state=" + state + ", pg_id=" + pg_id
				+ ", additional_data=" + additional_data + ", attempt_date="
				+ attempt_date + ", instrument_detail=" + instrument_detail
				+ ", payment_type=" + payment_type + ", instrument_type="
				+ instrument_type + ", session_id=" + session_id + ", total="
				+ total + ", bank=" + bank + ", brand=" + brand
				+ ", card_type=" + card_type + ", international="
				+ international + ", type=" + type + ", card_holder_name="
				+ card_holder_name + ", ip_address=" + ip_address
				+ ", revd_amt=" + revd_amt + "]";
	}
	
}
