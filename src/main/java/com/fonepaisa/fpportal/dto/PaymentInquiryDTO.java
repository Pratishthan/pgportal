package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.dto.common.AttemptData;
import com.fonepaisa.portal.exception.PortalException;

@Service("paymentInquiryDTO")
public class PaymentInquiryDTO implements HeaderFilterInterface {
	private String ver;
	private String userId;
	private String instnId;
	private String token;
	private String invoiceAmt;
	private String paymentReference;
	private String invoiceId;
	private double invoice_amt ;
	private double fee;
	private Double total;
	private char status;
	private String txnType;
	private String mobileNo;
	private String emailId;
	private String respCode;
	private String respMsg;
	private String addnlInfo;
	private String deviceId;
	private String deviceType;
	private String date;
	private String time;
	private String stan;
	private String RRN;
	private String ResendMessageData;
	private String bulk_payment_reference_csv;
	private ArrayList<AttemptData> attempts_data;
	public String getBulk_payment_reference_csv() {
		return bulk_payment_reference_csv;
	}
	public void setBulk_payment_reference_csv(String bulk_payment_reference_csv) {
		this.bulk_payment_reference_csv = bulk_payment_reference_csv;
	}
	public double getInvoice_amt() {
		return invoice_amt;
	}
	public void setInvoice_amt(double invoice_amt) {
		this.invoice_amt = invoice_amt;
	}
	public double getFee() {
		return fee;
	}
	public void setFee(double fee) {
		this.fee = fee;
	}
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	public String getResendMessageData() {
		return ResendMessageData;
	}
	public void setResendMessageData(String resendMessageData) {
		ResendMessageData = resendMessageData;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public String getTime() {
		return time;
	}
	public void setTime(String time) {
		this.time = time;
	}
	public String getStan() {
		return stan;
	}
	public void setStan(String stan) {
		this.stan = stan;
	}
	public String getRRN() {
		return RRN;
	}
	public void setRRN(String rRN) {
		RRN = rRN;
	}
	public String getDeviceId() {
		return deviceId;
	}
	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}
	public String getDeviceType() {
		return deviceType;
	}
	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
	}
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	
	public String getInvoiceAmt() {
		return invoiceAmt;
	}
	public void setInvoiceAmt(String invoiceAmt) {
		this.invoiceAmt = invoiceAmt;
	}
	public String getPaymentReference() {
		return paymentReference;
	}
	public void setPaymentReference(String paymentReference) {
		this.paymentReference = paymentReference;
	}
	
	public String getInvoiceId() {
		return invoiceId;
	}
	public void setInvoiceId(String invoiceId) {
		this.invoiceId = invoiceId;
	}
	
	public Double getTotal() {
		return total;
	}
	public void setTotal(Double total) {
		this.total = total;
	}
	public char getStatus() {
		return status;
	}
	public void setStatus(char status) {
		this.status = status;
	}
	public String getTxnType() {
		return txnType;
	}
	public void setTxnType(String txnType) {
		this.txnType = txnType;
	}
	public String getMobileNo() {
		return mobileNo;
	}
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}
	public String getRespCode() {
		return respCode;
	}
	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}
	public String getRespMsg() {
		return respMsg;
	}
	public void setRespMsg(String respMsg) {
		this.respMsg = respMsg;
	}
	public String getAddnlInfo() {
		return addnlInfo;
	}
	public void setAddnlInfo(String addnlInfo) {
		this.addnlInfo = addnlInfo;
	}
	public ArrayList<AttemptData> getAttempts_data() {
		return attempts_data;
	}
	public void setAttempts_data(ArrayList<AttemptData> attempts_data) {
		this.attempts_data = attempts_data;
	}
	
	@Override
	public String toString() {
		return "PaymentInquiryDTO [ver=" + ver + ", userId=" + userId
				+ ", instnId=" + instnId + ", token=" + token + ", invoiceAmt="
				+ invoiceAmt + ", paymentReference=" + paymentReference
				+ ", invoiceId=" + invoiceId + ", invoice_amt=" + invoice_amt
				+ ", fee=" + fee + ", total=" + total + ", status=" + status
				+ ", txnType=" + txnType + ", mobileNo=" + mobileNo
				+ ", emailId=" + emailId + ", respCode=" + respCode
				+ ", respMsg=" + respMsg + ", addnlInfo=" + addnlInfo
				+ ", deviceId=" + deviceId + ", deviceType=" + deviceType
				+ ", date=" + date + ", time=" + time + ", stan=" + stan
				+ ", RRN=" + RRN + ", ResendMessageData=" + ResendMessageData
				+ ", bulk_payment_reference_csv=" + bulk_payment_reference_csv
				+ ", attempts_data=" + attempts_data + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return false;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		PaymentInquiryDTO process = (PaymentInquiryDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.userId = cookies[i].getValue();
				break;
			case "instn_id" :
				process.instnId = cookies[i].getValue();
				break;
			case "token" :
				process.token = cookies[i].getValue();
				break;
			case "fmt_user_id" :
				break;
			default:
				;
			}
		}
		return process;
	}
	
}
