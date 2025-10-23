package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("merchantInquirePayoutDTO")
public class Merchant_inquire_payout implements HeaderFilterInterface {
	private String name;
	private int ver;
	private String id;
	private String msg_ver;
	private String MTI;
	private String msg_hash;
	private String instn_id;
	private String sign;
	private String device_type;
	private String device_id;
	private String fmt_user_id;
	private String user_id;
	private String token;
	private String merchant_id;
	private double from_amt;
	private double to_amt;
	private String payout_done_from_date;
	private String payout_done_to_date;
	private String payout_start_date;
	private String payout_end_date;
	private String urn;
	private double opening_bal;
	private double closing_bal;
	private Character msg_mode;
	private long start_num;
	private long end_num;
	private ArrayList<PayoutTranList> tran_list;//for internal use
	private ArrayList<TransactionList> transaction_list;//for exposing outside world
	private ArrayList<String> merchant_id_list;
	private String more_exists;
	private long tot_num_rec;
	private String response_code;
	private String response_message;
	
	public ArrayList<TransactionList> getTransaction_list() {
		return transaction_list;
	}
	public void setTransaction_list(ArrayList<TransactionList> transaction_list) {
		this.transaction_list = transaction_list;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public int getVer() {
		return ver;
	}
	public void setVer(int ver) {
		this.ver = ver;
	}
	public String getMsg_ver() {
		return msg_ver;
	}
	public void setMsg_ver(String msg_ver) {
		this.msg_ver = msg_ver;
	}
	public String getMTI() {
		return MTI;
	}
	public void setMTI(String mTI) {
		MTI = mTI;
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
	public String getDevice_type() {
		return device_type;
	}
	public void setDevice_type(String device_type) {
		this.device_type = device_type;
	}
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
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
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public double getFrom_amt() {
		return from_amt;
	}
	public void setFrom_amt(double from_amt) {
		this.from_amt = from_amt;
	}
	public double getTo_amt() {
		return to_amt;
	}
	public void setTo_amt(double to_amt) {
		this.to_amt = to_amt;
	}
	public String getPayout_done_from_date() {
		return payout_done_from_date;
	}
	public void setPayout_done_from_date(String payout_done_from_date) {
		this.payout_done_from_date = payout_done_from_date;
	}
	public String getPayout_done_to_date() {
		return payout_done_to_date;
	}
	public void setPayout_done_to_date(String payout_done_to_date) {
		this.payout_done_to_date = payout_done_to_date;
	}	
	public String getUrn() {
		return urn;
	}
	public void setUrn(String urn) {
		this.urn = urn;
	}
	public double getOpening_bal() {
		return opening_bal;
	}
	public void setOpening_bal(double opening_bal) {
		this.opening_bal = opening_bal;
	}
	public double getClosing_bal() {
		return closing_bal;
	}
	public void setClosing_bal(double closing_bal) {
		this.closing_bal = closing_bal;
	}
	public Character getMsg_mode() {
		return msg_mode;
	}
	public void setMsg_mode(Character msg_mode) {
		this.msg_mode = msg_mode;
	}
	public long getStart_num() {
		return start_num;
	}
	public void setStart_num(long start_num) {
		this.start_num = start_num;
	}
	public long getEnd_num() {
		return end_num;
	}
	public void setEnd_num(long end_num) {
		this.end_num = end_num;
	}
	public ArrayList<PayoutTranList> getTran_list() {
		return tran_list;
	}
	public void setTran_list(ArrayList<PayoutTranList> tran_list) {
		this.tran_list = tran_list;
	}
	public String getMore_exists() {
		return more_exists;
	}
	public void setMore_exists(String more_exists) {
		this.more_exists = more_exists;
	}
	public ArrayList<String> getMerchant_id_list() {
		return merchant_id_list;
	}
	public void setMerchant_id_list(ArrayList<String> merchant_id_list) {
		this.merchant_id_list = merchant_id_list;
	}
	public long getTot_num_rec() {
		return tot_num_rec;
	}
	public void setTot_num_rec(long tot_num_rec) {
		this.tot_num_rec = tot_num_rec;
	}
	public String getResponse_code() {
		return response_code;
	}
	public void setResponse_code(String response_code) {
		this.response_code = response_code;
	}
	public String getResponse_message() {
		return response_message;
	}
	public void setResponse_message(String response_message) {
		this.response_message = response_message;
	}
	public String getSign() {
		return sign;
	}
	public void setSign(String sign) {
		this.sign = sign;
	}
	public String getPayout_start_date() {
		return payout_start_date;
	}
	public void setPayout_start_date(String payout_start_date) {
		this.payout_start_date = payout_start_date;
	}
	public String getPayout_end_date() {
		return payout_end_date;
	}
	public void setPayout_end_date(String payout_end_date) {
		this.payout_end_date = payout_end_date;
	}

	@Override
	public String toString() {
		return "Merchant_inquire_payout [name=" + name + ", ver=" + ver
				+ ", id=" + id + ", msg_ver=" + msg_ver + ", MTI=" + MTI
				+ ", msg_hash=" + msg_hash + ", instn_id=" + instn_id
				+ ", sign=" + sign + ", device_type=" + device_type
				+ ", device_id=" + device_id + ", fmt_user_id=" + fmt_user_id
				+ ", user_id=" + user_id + ", token=" + token
				+ ", merchant_id=" + merchant_id + ", from_amt=" + from_amt
				+ ", to_amt=" + to_amt + ", payout_done_from_date="
				+ payout_done_from_date + ", payout_done_to_date="
				+ payout_done_to_date + ", payout_start_date="
				+ payout_start_date + ", payout_end_date=" + payout_end_date
				+ ", urn=" + urn + ", opening_bal=" + opening_bal
				+ ", closing_bal=" + closing_bal + ", msg_mode=" + msg_mode
				+ ", start_num=" + start_num + ", end_num=" + end_num
				+ ", tran_list=" + tran_list + ", merchant_list="
				+ merchant_id_list + ", more_exists=" + more_exists
				+ ", tot_num_rec=" + tot_num_rec + ", response_code="
				+ response_code + ", response_message=" + response_message
				+ "]";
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
		Merchant_inquire_payout process = (Merchant_inquire_payout)dto;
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
