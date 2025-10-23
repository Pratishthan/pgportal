package com.fonepaisa.fpportal.adaptor;

import org.json.simple.JSONArray;
import org.json.simple.parser.ParseException;

import com.fonepaisa.fpportal.vo.LoginMessageVO;
import com.fonepaisa.portal.exception.PortalException;

public interface LoginAdaptor {
	public JSONArray sendLoginRequest(LoginMessageVO loginMessageVO) throws ParseException, PortalException;
	public JSONArray sendLogoutRequest(LoginMessageVO loginMessageVO) throws ParseException, PortalException;
	
}