package com.fonepaisa.fpportal.dto;

import java.io.Serializable;


public class GetBalanceGenEPGReqDTO implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 11212122;
	private String app_id;
	private String cust_id;
	private String acc_no;
	private String cur_code;
	private Double bal_amt;
	private String low_bal_alert;
	private String err_code;
	private String err_msg;
	
	public String getApp_id() {
		return app_id;
	}
	public void setApp_id(String app_id) {
		this.app_id = app_id;
	}
	public String getCust_id() {
		return cust_id;
	}
	public void setCust_id(String cust_id) {
		this.cust_id = cust_id;
	}
	public String getAcc_no() {
		return acc_no;
	}
	public void setAcc_no(String acc_no) {
		this.acc_no = acc_no;
	}
	public String getCur_code() {
		return cur_code;
	}
	public void setCur_code(String cur_code) {
		this.cur_code = cur_code;
	}
	public Double getBal_amt() {
		return bal_amt;
	}
	public void setBal_amt(Double bal_amt) {
		this.bal_amt = bal_amt;
	}
	public String getLow_bal_alert() {
		return low_bal_alert;
	}
	public void setLow_bal_alert(String low_bal_alert) {
		this.low_bal_alert = low_bal_alert;
	}
	public String getErr_code() {
		return err_code;
	}
	public void setErr_code(String err_code) {
		this.err_code = err_code;
	}
	public String getErr_msg() {
		return err_msg;
	}
	public void setErr_msg(String err_msg) {
		this.err_msg = err_msg;
	}
	@Override
	public String toString() {
		return "GetBalanceReqDTO [app_id=" + app_id + ", cust_id=" + cust_id
				+ ", acc_no=" + acc_no + ", cur_code=" + cur_code
				+ ", bal_amt=" + bal_amt + ", low_bal_alert=" + low_bal_alert
				+ ", err_code=" + err_code + ", err_msg=" + err_msg + "]";
	}
	
	
}
