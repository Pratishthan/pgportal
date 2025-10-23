package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("forgotPasswordDTO")
public class ForgotPasswordDTO implements HeaderFilterInterface {
private String institutionID;
private String supervisorID;
private String supervisorPassword;
private String userID;
private String password;
private String responseCode;
private String responseMessage;
private String intSupervisorID;
public String getInstitutionID() {
	return institutionID;
}
public void setInstitutionID(String institutionID) {
	this.institutionID = institutionID;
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
public String getSupervisorID() {
	return supervisorID;
}
public void setSupervisorID(String supervisorID) {
	this.supervisorID = supervisorID;
}
public String getSupervisorPassword() {
	return supervisorPassword;
}
public void setSupervisorPassword(String supervisorPassword) {
	this.supervisorPassword = supervisorPassword;
}
public String getUserID() {
	return userID;
}
public void setUserID(String userID) {
	this.userID = userID;
}
public String getPassword() {
	return password;
}
public void setPassword(String password) {
	this.password = password;
}

public String getIntSupervisorID() {
	return intSupervisorID;
}
public void setIntSupervisorID(String intSupervisorID) {
	this.intSupervisorID = intSupervisorID;
}
@Override
public String toString() {
	return "ForgotPasswordDTO [institutionID=" + institutionID
			+ ", supervisorID=" + supervisorID + ", supervisorPassword="
			+ supervisorPassword + ", userID=" + userID + ", password="
			+ password + ", responseCode=" + responseCode
			+ ", responseMessage=" + responseMessage + "]";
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
	ForgotPasswordDTO process = (ForgotPasswordDTO)dto;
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
}