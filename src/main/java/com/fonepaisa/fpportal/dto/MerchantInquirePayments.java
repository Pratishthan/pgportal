package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.dto.common.InquirePayList;
import com.fonepaisa.portal.exception.PortalException;

@Service("merchantInquirePaymentDTO")
public class MerchantInquirePayments implements HeaderFilterInterface {
	private String name;
	private int ver;
	private String msg_ver;
	private String instn_id;
	private String device_id;
	private String user_id;
	private String fmt_user_id;
	private String token;
	private char status;
	private String sub_status;
	private String from_date;
	private String to_date;
	private ArrayList<InquirePayList> pay_list;
	private String operator_id;
	private String device_type;
	private String search;
	private String store_id;
	private String merchant_id;
	private String consumer_instn_id;
	private String consumer_id="";
	private String from_amt;
	private String to_amt;
	private String more_exists;
	private String resp_code;
	private String resp_msg;
	private Long start_num;
	private Long end_num;
	private String ign_status;
	private String txn_list_ref;
	private String payment_reference;
	
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public Long getStart_num() {
		return start_num;
	}
	public void setStart_num(Long start_num) {
		this.start_num = start_num;
	}
	public Long getEnd_num() {
		return end_num;
	}
	public void setEnd_num(Long end_num) {
		this.end_num = end_num;
	}
	
	public long getVer() {
		return ver;
	}
	public void setVer(int ver) {
		this.ver = ver;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getMsg_ver() {
		return msg_ver;
	}
	public void setMsg_Ver(String msg_ver) {
		this.msg_ver = msg_ver;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFm_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getResp_code() {
		return resp_code;
	}
	public void setResp_code(String resp_code) {
		this.resp_code = resp_code;
	}
	public String getResp_msg() {
		return resp_msg;
	}
	public void setResp_msg(String resp_msg) {
		this.resp_msg = resp_msg;
	}
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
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
	public void setFrom_amt(String from_amt){
		this.from_amt = from_amt;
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
	public char getStatus() {
		return status;
	}
	public void setStatus(char status) {
		this.status = status;
	}
	public String getSub_status() {
		return sub_status;
	}
	public void setSub_status(String sub_status) {
		this.sub_status = sub_status;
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
	public String getTo_amt(){
		return to_amt;
	}
	public void setTo_amt(String to_amt){
		this.to_amt = to_amt;
	}
	public String getFrom_amt(){
		return from_amt;
	}
	public String getTxn_list_ref() {
		return txn_list_ref;
	}
	public void setTxn_list_ref(String txn_list_ref) {
		this.txn_list_ref = txn_list_ref;
	}
	
	public String getIgn_status() {
		return ign_status;
	}
	public void setIgn_status(String ign_status) {
		this.ign_status = ign_status;
	}
	
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	@Override
	public String toString() {
		return "MerchantInquirePayments [name=" + name + ", ver=" + ver
				+ ", msg_ver=" + msg_ver + ", instn_id=" + instn_id
				+ ", device_id=" + device_id + ", user_id=" + user_id
				+ ", fmt_user_id=" + fmt_user_id + ", token=" + token
				+ ", status=" + status + ", sub_status=" + sub_status
				+ ", from_date=" + from_date + ", to_date=" + to_date
				+ ", pay_list=" + pay_list + ", operator_id=" + operator_id
				+ ", device_type=" + device_type + ", search=" + search
				+ ", store_id=" + store_id + ", merchant_id=" + merchant_id
				+ ", consumer_instn_id=" + consumer_instn_id + ", consumer_id="
				+ consumer_id + ", from_amt=" + from_amt + ", to_amt=" + to_amt
				+ ", more_exists=" + more_exists + ", resp_code=" + resp_code
				+ ", resp_msg=" + resp_msg + ", start_num=" + start_num
				+ ", end_num=" + end_num + ", ign_status=" + ign_status
				+ ", txn_list_ref=" + txn_list_ref + ", payment_reference="
				+ payment_reference + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		MerchantInquirePayments process = (MerchantInquirePayments)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.user_id = cookies[i].getValue();
				break;
			case "instn_id" :
				process.instn_id = cookies[i].getValue();
				break;
			case "token" :
				process.token = cookies[i].getValue();
				break;
			case "fmt_user_id" :
				process.fmt_user_id = cookies[i].getValue();
				break;
			default:
				;
			}
		}
		return process;
	}
	
	
}
