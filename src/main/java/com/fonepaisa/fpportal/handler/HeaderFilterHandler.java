package com.fonepaisa.fpportal.handler;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dao.DBHelperDAO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("headerFilterHandler")
public class HeaderFilterHandler {
	@Autowired
	private HeaderFilterFactory headerFilterFactory;
	
	@Autowired
	private UautDAO uautDAO;
	@Autowired 
	private DBHelperDAO dBHelperDAO;

	public Object process(String msgName,Object ioMessage, HttpServletRequest request) throws PortalException {
		System.out.println("____1  " + request.getCookies());
		HeaderFilterInterface headerFilterHandler = headerFilterFactory.getServiceHandler(msgName);
		if(headerFilterHandler == null) {
			System.out.println("____ null headerFilterHandler");
		}
		headerFilterHandler.validateHeader(request);
		return headerFilterHandler.extractAuthInfo(request, ioMessage);
	}

}
