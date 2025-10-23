package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("fetchConvFeeDTO")
public class FetchConvFeePolDTO implements HeaderFilterInterface{

	private String userId;
	private String instnId;
	private String token;
	private String fmtUserId;
	private String merchantId;
	private String applyConvFee;
	private String convFeePolicy;
	private String paymentTypes;
	private String respCode;
	private String respMsg;
	private String merchantName;
	private char searchType;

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

	public String getFmtUserId() {
		return fmtUserId;
	}

	public void setFmtUserId(String fmtUserId) {
		this.fmtUserId = fmtUserId;
	}

	public String getMerchantId() {
		return merchantId;
	}

	public void setMerchantId(String merchantId) {
		this.merchantId = merchantId;
	}


	public String getApplyConvFee() {
		return applyConvFee;
	}

	public void setApplyConvFee(String applyConvFee) {
		this.applyConvFee = applyConvFee;
	}

	public String getConvFeePolicy() {
		return convFeePolicy;
	}

	public void setConvFeePolicy(String convFeePolicy) {
		this.convFeePolicy = convFeePolicy;
	}

	public String getPaymentTypes() {
		return paymentTypes;
	}

	public void setPaymentTypes(String paymentTypes) {
		this.paymentTypes = paymentTypes;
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

	public String getMerchantName() {
		return merchantName;
	}

	public char getSearchType() {
		return searchType;
	}

	public void setSearchType(char searchType) {
		this.searchType = searchType;
	}

	public void setMerchantName(String merchantName) {
		this.merchantName = merchantName;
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
		FetchConvFeePolDTO process = (FetchConvFeePolDTO)dto;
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
				process.fmtUserId = cookies[i].getValue();
				break;
			default:
				;
			}
		}
		return process;
	}

}
