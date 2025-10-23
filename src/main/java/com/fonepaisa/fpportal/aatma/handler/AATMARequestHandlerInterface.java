package com.fonepaisa.fpportal.aatma.handler;

import org.json.simple.JSONArray;

import com.fonepaisa.portal.exception.PortalException;

public interface AATMARequestHandlerInterface {
	public JSONArray prepareMessage(Object inputObj) throws PortalException;
	public String prepareHashMessage(Object inputObj,JSONArray msgArray);
	public boolean isHashImplemented(Object msgObject);
	public JSONArray setHashToMessage(String signData, JSONArray msgArray);

}