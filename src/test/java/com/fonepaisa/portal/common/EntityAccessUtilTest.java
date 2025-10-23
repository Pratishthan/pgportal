package com.fonepaisa.portal.common;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Query;
import org.hibernate.SessionFactory;
import org.json.simple.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.invoice.PartyDetailsVO;
import com.fonepaisa.portal.exception.PortalException;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"classpath:applicationContext-Hibernate.xml"})
@Transactional
public class EntityAccessUtilTest {
	@Autowired
	@Qualifier("sessionFactory")
	private static SessionFactory coreSessionFactory;
	
	private static PortalSession getPortalSession() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY, coreSessionFactory);
		return portalSession;
	}
	
	@Test
	public static void testFetchValidatedUsers() throws PortalException {
		PortalSession portalSession = getPortalSession();
		System.out.println("In testFetchValidatedUsers");
		//System.out.println(EntityAccessUtil.fetchAuthorizedAgents(portalSession, "A684", "00020", "INV_RES", "ALL"));
		//System.out.println(EntityAccessUtil.fetchAuthorizedAgents(portalSession, "A709", "00045", "INV_RES", "ALL"));
	}
	
}
