package com.fonepaisa.fpportal.interfaces;

import javax.servlet.http.HttpServletRequest;

import com.fonepaisa.portal.exception.PortalException;

public interface HeaderFilterInterface {
	public boolean validateHeader(HttpServletRequest request) throws PortalException;
	public Object extractAuthInfo(HttpServletRequest request, Object dto) throws PortalException;
}