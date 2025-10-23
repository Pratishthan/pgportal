package com.fonepaisa.portal.framework;

import org.hibernate.SessionFactory;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.PortalSession;

public abstract class BaseAuthCheckHandler {
	
	
	@Autowired
	@Qualifier("sessionFactory")
	private SessionFactory coreSessionFactory;
	@Autowired
	@Qualifier("sessionFactory2")
	private SessionFactory leadsSessionFactory;
	@Autowired
	@Qualifier("sessionFactory3")
	private SessionFactory dwhSessionFactory;
	
	@SuppressWarnings("unchecked")
	protected PortalSession init(String httpSession,String msgName) {
		
		PortalSession portalSession = new PortalSession();
		portalSession.setAttributes(new JSONObject());
		
		if (httpSession !=null){
		portalSession.getAttributes().put(PortalSession.HTTP_SESSION,httpSession);
		}
		if (msgName != null){
			portalSession.getAttributes().put(PortalSession.MESSAGE_NAME,msgName);	
		}
		if (coreSessionFactory != null){
			portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);	
		}
		if (leadsSessionFactory != null){
		portalSession.getAttributes().put(FrameWorkConstants.LEADS_SESSION_FACTORY,leadsSessionFactory);
		}
		if (dwhSessionFactory != null){
			portalSession.getAttributes().put(FrameWorkConstants.DWH_SESSION_FACTORY,dwhSessionFactory);	
		}
		return portalSession;
		
	}
	
}
