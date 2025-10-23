package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Component;

import com.fonepaisa.fpportal.dto.KycDTO;
import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Component("merchantDetailedInfoDTO")
public class MerchantDetailedInfoDTO implements HeaderFilterInterface {

	private String instnId;
	private String userId;
	private String fmtUserId;
	private String token;
	private String legalEntityId;
	private String legalEntityName;
	private String referredBy;
	
	private String merch_id;
	private String merchName;
	
	private String address1;
	private String address2;
	private String city;
	private String state;
	private String country;
	private String pincode;
	private String phone;
	private String email;
	private KycDTO kycInfo;
	private SettlementDTO settlementInfo;
	private BankDetailDTO bank;
	private String charges_object;
	private String respCode;
	private String respMsg;
	public String getAddress1() {
		return address1;
	}
	public void setAddress1(String address1) {
		this.address1 = address1;
	}
	public String getAddress2() {
		return address2;
	}
	public void setAddress2(String address2) {
		this.address2 = address2;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public String getPincode() {
		return pincode;
	}
	public void setPincode(String pincode) {
		this.pincode = pincode;
	}
	public String getLegalEntityId() {
		return legalEntityId;
	}
	public void setLegalEntityId(String legalEntityId) {
		this.legalEntityId = legalEntityId;
	}
	public String getLegalEntityName() {
		return legalEntityName;
	}
	public void setLegalEntityName(String legalEntityName) {
		this.legalEntityName = legalEntityName;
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
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public KycDTO getKycInfo() {
		return kycInfo;
	}
	public void setKycInfo(KycDTO kycInfo) {
		this.kycInfo = kycInfo;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}    
	@Override
	public String toString() {
		return "MerchantDetailedInfoDTO [instn_id=" + instnId 
				+", userId=" + userId 
				+", token=" + token  
				+", instnName=" + merchName
				+", legalEntityId=" + legalEntityId
				+", legalEntityName=" + legalEntityName  
				
				+ ", respCode=" + respCode + ", respMsg=" + respMsg + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return true;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		MerchantDetailedInfoDTO process = (MerchantDetailedInfoDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {

			switch(cookies[i].getName()) {
			case "user_id" :
				process.setUserId(cookies[i].getValue());
				break;
			case "instn_id" :
				process.instnId = cookies[i].getValue();
				break;
			case "token" :
				process.setToken(cookies[i].getValue());
				break;
			case "fmt_user_id" :
				break;
			default:
				;
			}
		}
		return process;
	}
	public String getFmtUserId() {
		return fmtUserId;
	}
	public void setFmtUserId(String fmtUserId) {
		this.fmtUserId = fmtUserId;
	}
	public SettlementDTO getSettlementInfo() {
		return settlementInfo;
	}
	public void setSettlementInfo(SettlementDTO settlementInfo) {
		this.settlementInfo = settlementInfo;
	}
/*	public ArrayList<ChargesDTO> getChargesInfo() {
		return chargesInfo;
	}
	public void setChargesInfo(ArrayList<ChargesDTO> chargesInfo) {
		this.chargesInfo = chargesInfo;
	} */
	
	public String getMerch_id() {
		return merch_id;
	}
	public void setMerch_id(String merch_id) {
		this.merch_id = merch_id;
	}
	public String getMerchName() {
		return merchName;
	}
	public void setMerchName(String merchName) {
		this.merchName = merchName;
	}
	public String getReferredBy() {
		return referredBy;
	}
	public void setReferredBy(String referredBy) {
		this.referredBy = referredBy;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public BankDetailDTO getBank() {
		return bank;
	}
	public void setBank(BankDetailDTO bank) {
		this.bank = bank;
	}
	public String getCharges_object() {
		return charges_object;
	}
	public void setCharges_object(String charges_object) {
		this.charges_object = charges_object;
	}


}