package com.fonepaisa.portal.aatma.vo;

import java.math.BigDecimal;
import java.util.ArrayList;

public class GetTranInqVO {
	private String msg_hash;
	private String instn_id;
	private String bank_acct_id;
	private String fmt_user_id;
	private String user_id;
	private String acct_type;
	private String acct_fmt_id;
	private String acct_id;
	private String tran_date;
	private String tran_id;
	private int part_tran_id;
	private String start_date;
	private String end_date;
	private ArrayList<TranInfoVO> tran_list;
	private String more_exists;
	private int total_num_rec;
	private BigDecimal avail_bal;
	private String  dr_cr_ind;
	private String last_index;
	private int start_num;
	private int end_num;
	private String response_code;
	private String response_display_message;
	private String orig_tran_ref;
	
	public String getOrig_tran_ref() {
		return orig_tran_ref;
	}
	public void setOrig_tran_ref(String orig_tran_ref) {
		this.orig_tran_ref = orig_tran_ref;
	}
	public int getStart_num() {
		return start_num;
	}
	public void setStart_num(int start_num) {
		this.start_num = start_num;
	}
	public int getEnd_num() {
		return end_num;
	}
	public void setEnd_num(int end_num) {
		this.end_num = end_num;
	}
	public String getResponse_code() {
		return response_code;
	}
	public void setResponse_code(String response_code) {
		this.response_code = response_code;
	}
	public String getResponse_display_message() {
		return response_display_message;
	}
	public void setResponse_display_message(String response_display_message) {
		this.response_display_message = response_display_message;
	}
	public String getLast_index() {
		return last_index;
	}
	public void setLast_index(String last_index) {
		this.last_index = last_index;
	}
	public String getMsg_hash() {
		return msg_hash;
	}
	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getBank_acct_id() {
		return bank_acct_id;
	}
	public void setBank_acct_id(String bank_acct_id) {
		this.bank_acct_id = bank_acct_id;
	}
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getAcct_type() {
		return acct_type;
	}
	public void setAcct_type(String acct_type) {
		this.acct_type = acct_type;
	}
	public String getAcct_fmt_id() {
		return acct_fmt_id;
	}
	public void setAcct_fmt_id(String acct_fmt_id) {
		this.acct_fmt_id = acct_fmt_id;
	}
	public String getAcct_id() {
		return acct_id;
	}
	public void setAcct_id(String acct_id) {
		this.acct_id = acct_id;
	}
	public String getTran_date() {
		return tran_date;
	}
	public void setTran_date(String tran_date) {
		this.tran_date = tran_date;
	}
	public String getTran_id() {
		return tran_id;
	}
	public void setTran_id(String tran_id) {
		this.tran_id = tran_id;
	}
	public int getPart_tran_id() {
		return part_tran_id;
	}
	public void setPart_tran_id(int part_tran_id) {
		this.part_tran_id = part_tran_id;
	}
	
	public String getStart_date() {
		return start_date;
	}
	public void setStart_date(String start_date) {
		this.start_date = start_date;
	}
	public String getEnd_date() {
		return end_date;
	}
	public void setEnd_date(String end_date) {
		this.end_date = end_date;
	}
	public ArrayList<TranInfoVO> getTran_list() {
		return tran_list;
	}
	public void setTran_list(ArrayList<TranInfoVO> tran_list) {
		this.tran_list = tran_list;
	}
	public String getMore_exists() {
		return more_exists;
	}
	public void setMore_exists(String more_exists) {
		this.more_exists = more_exists;
	}
	public int getTotal_num_rec() {
		return total_num_rec;
	}
	public void setTotal_num_rec(int total_num_rec) {
		this.total_num_rec = total_num_rec;
	}
	public BigDecimal getAvail_bal() {
		return avail_bal;
	}
	public void setAvail_bal(BigDecimal avail_bal) {
		this.avail_bal = avail_bal;
	}
	public String getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(String dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	
}
