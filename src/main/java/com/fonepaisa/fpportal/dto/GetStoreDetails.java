package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.logging.Log;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("getStoreDetailsDTO")
public class GetStoreDetails implements HeaderFilterInterface{
	private Double amount;
	private String shortURL;
	private String merchId;
	private String storeId;
	private String storeName;
	private String short_code;
	private String merchantName;
	private String store_addr_line_1;
	private String paymentReference;
	private String responseCode;
	private String responseMessage;
	public Double getAmount() {
		return amount;
	}
	public void setAmount(Double amount) {
		this.amount = amount;
	}
	public String getStoreAddrLine1() {
		return store_addr_line_1;
	}
	public void setStoreAddrLine1(String store_addr_line_1) {
		this.store_addr_line_1 = store_addr_line_1;
	}
	public String getShortURL() {
		return shortURL;
	}
	public void setShortURL(String shortURL) {
		this.shortURL = shortURL;
	}
	public String getMerchId() {
		return merchId;
	}
	public void setMerchId(String merchId) {
		this.merchId = merchId;
	}
	public String getStoreId() {
		return storeId;
	}
	public void setStoreId(String storeId) {
		this.storeId = storeId;
	}
	public String getStoreName() {
		return storeName;
	}
	public void setStoreName(String storeName) {
		this.storeName = storeName;
	}
	public String getShort_code() {
		return short_code;
	}
	public void setShort_code(String short_code) {
		this.short_code = short_code;
	}
	public String getMerchantName() {
		return merchantName;
	}
	public void setMerchantName(String merchantName) {
		this.merchantName = merchantName;
	}
	public String getPaymentReference() {
		return paymentReference;
	}
	public void setPaymentReference(String paymentReference) {
		this.paymentReference = paymentReference;
	}
	public String getResponseCode() {
		return responseCode;
	}
	public void setResponseCode(String responseCode) {
		this.responseCode = responseCode;
	}
	public String getResponseMessage() {
		return responseMessage;
	}
	public void setResponseMessage(String responseMessage) {
		this.responseMessage = responseMessage;
	}
	@Override
	public String toString() {
		return "PayUsingShortUrlDTO [amount=" + amount + 
				", shortURL="+ shortURL + 
				", merchId=" + merchId + 
				", storeId=" + storeId + 
				", store_addr_line_1=" + store_addr_line_1 + 
				", storeName=" + storeName + ", short_code=" + short_code
				+ ", merchantName=" + merchantName + ", paymentReference="
				+ paymentReference + ", responseCode=" + responseCode
				+ ", responseMessage=" + responseMessage + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return false;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		GetStoreDetails process = (GetStoreDetails)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				
				break;
			case "instn_id" :
				
				break;
			case "token" :
				
				break;
			default:
				;
			}
		}
		return process;
	}
}