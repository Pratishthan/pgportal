package com.fonepaisa.portal.db.core;

import org.apache.log4j.Logger;
import org.hibernate.SessionFactory;
import org.json.simple.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.PortalSession;
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"classpath:applicationContext-Hibernate.xml"})
@Transactional
public class PropertyFileTest {
	static Logger log = Logger.getLogger(PropertyFileTest.class);

	@Autowired
	@Qualifier("sessionFactory")
	private SessionFactory coreSessionFactory;


	@SuppressWarnings("unchecked")
	@Before
	public void init (){
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
	}
	
	@Test
	@Rollback(false)
	public void execute() throws Exception {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		PropertyImplUtil.testInsert1(portalSession);
		
		try {
			PropertyImplUtil.TestInsert(portalSession);
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		
	}
	
}
