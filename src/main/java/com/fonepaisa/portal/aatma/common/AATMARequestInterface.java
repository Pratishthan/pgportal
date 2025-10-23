package com.fonepaisa.portal.aatma.common;

import org.json.simple.JSONArray;

import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.exception.PortalException;

public interface AATMARequestInterface {
		public JSONArray prepareMessage(PortalSession portalSession,Object inputObj) throws PortalException;
		public String prepareHashMessage(PortalSession portalSession,Object inputObj,JSONArray msgArray);
		public boolean isHashImplemented(PortalSession portalSession,Object msgObject);
		public JSONArray setHashToMessage(PortalSession portalSession,String signData, JSONArray msgArray);
		public String getType();

}
