package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("generateHashDTO")
public class GenerateHashDTO implements HeaderFilterInterface {
	private String invoice_amt;
	private String amount;
	private String id;
	private String merchant_id;
	private String merchant_display;
	private String invoice;
	private String msgHash;
	private String respCode;
	private String respMsg;
	private String reference;
	public String getInvoice_amt() {
		return invoice_amt;
	}
	public void setInvoice_amt(String invoice_amt) {
		this.invoice_amt = invoice_amt;
	}
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getMerchant_display() {
		return merchant_display;
	}
	public void setMerchant_display(String merchant_display) {
		this.merchant_display = merchant_display;
	}
	public String getInvoice() {
		return invoice;
	}
	public void setInvoice(String invoice) {
		this.invoice = invoice;
	}
	public String getMsgHash() {
		return msgHash;
	}
	public void setMsgHash(String msgHash) {
		this.msgHash = msgHash;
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
	public String getReference() {
		return reference;
	}
	public void setReference(String reference) {
		this.reference = reference;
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
		GenerateHashDTO process = (GenerateHashDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				break;
			case "instn_id" :
				break;
			case "token" :
				break;
			case "fmt_user_id" :
				break;
			default:
				;
			}
		}
		return process;
	}
	@Override
	public String toString() {
		return "GenerateHashDTO [invoice_amt=" + invoice_amt + ", amount=" + amount + ", id=" + id + ", merchant_id="
				+ merchant_id + ", merchant_display=" + merchant_display + ", invoice=" + invoice + ", msgHash="
				+ msgHash + ", respCode=" + respCode + ", respMsg=" + respMsg + ", reference=" + reference + "]";
	}
	
}