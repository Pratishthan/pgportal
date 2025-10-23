package com.fonepaisa.portal.db.core;

import org.apache.log4j.Logger;
import org.hibernate.SessionFactory;
import org.json.simple.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.PortalSession;
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"classpath:applicationContext-Hibernate.xml"})
@Transactional
public class PG_IIT_SYNTest {
	Logger log = Logger.getLogger(PG_IIT_SYNTest.class);
	@Autowired
	@Qualifier("sessionFactory")
	private SessionFactory coreSessionFactory;
	
	@Test
	public void testSeamlessAllwd() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		PG_IIT_SYN pgInstnInterface = PG_IIT_SYN.getPg_InstitutionInterface(portalSession, "M0001");
		log.info("PG Institution Interface Seam less "+ pgInstnInterface.getSeamless_allwd());
	}

}
