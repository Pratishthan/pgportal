package com.fonepaisa.portal.handler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.exception.PortalException;

@Component("DaemonHandler")
public class DaemonHandler {
	@Autowired
	private BaseDaemonHandler baseDaemonHandler;

	public void process (String msgName, Object ioMsg,HttpServletRequest request, HttpServletResponse response){
		try {
			baseDaemonHandler.process(msgName, ioMsg, request, response);
		}
		catch(PortalException e){
			//Don't do anything as appropriate error message is set in message
		}
		return;
	}

}
